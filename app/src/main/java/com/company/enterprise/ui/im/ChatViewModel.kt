package com.company.enterprise.ui.im

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.enterprise.data.model.MessageContent
import com.company.enterprise.data.model.MessageEvent
import com.company.enterprise.data.model.MsgType
import com.company.enterprise.manager.IMManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val imManager: IMManager
) : ViewModel() {

    data class Message(
        val sender: String,
        val content: String
    )

    data class ChatUiState(
        val roomId: String = "",
        val messages: List<Message> = emptyList(),
        val inputText: String = "",
        val isLoading: Boolean = false,
        val isSending: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun loadRoom(roomId: String) {
        _uiState.update { it.copy(roomId = roomId, isLoading = true) }
        viewModelScope.launch {
            try {
                val result = imManager.getRoomMessages(roomId, null, 50)
                val messages = result.getOrNull()?.chunk?.map { event ->
                    Message(sender = event.sender, content = event.content?.body ?: "")
                } ?: emptyList()
                _uiState.update { it.copy(messages = messages, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(messages = emptyList(), isLoading = false) }
            }
        }
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        val roomId = _uiState.value.roomId
        if (text.isBlank() || roomId.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true) }
            val content = MessageContent(msgtype = MsgType.TEXT, body = text)
            val result = imManager.sendMessage(roomId, content)
            result.fold(
                onSuccess = {
                    // Add sent message to local list
                    val newMsg = Message(sender = "Me", content = text)
                    _uiState.update {
                        it.copy(
                            messages = it.messages + newMsg,
                            inputText = "",
                            isSending = false
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isSending = false, error = e.message ?: "Send failed")
                    }
                }
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
