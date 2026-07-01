package com.company.enterprise.ui.im

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.enterprise.data.model.RoomInfo
import com.company.enterprise.manager.IMManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageListViewModel @Inject constructor(
    private val imManager: IMManager
) : ViewModel() {

    data class Conversation(
        val id: String,
        val name: String,
        val lastMessage: String
    )

    data class MessageListUiState(
        val conversations: List<Conversation> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(MessageListUiState())
    val uiState: StateFlow<MessageListUiState> = _uiState.asStateFlow()

    init {
        loadConversations()
    }

    fun loadConversations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Sync messages to get room list, then build conversations
                val syncResult = imManager.syncMessages(null)
                val convos = syncResult.getOrNull()?.rooms?.join?.map { (roomId, joinedRoom) ->
                    val events = joinedRoom.timeline?.events ?: emptyList()
                    // Filter to only m.room.message events
                    val messageEvents = events.filter { it.type == "m.room.message" }
                    val lastEvent = messageEvents.lastOrNull()
                    // Extract room name from state events (from timeline or state block)
                    val roomName = joinedRoom.state?.events
                        ?.find { it.type == "m.room.name" }
                        ?.content?.name
                        ?: roomId.take(12)
                    val lastBody = lastEvent?.content?.body ?: ""
                    Conversation(id = roomId, name = roomName, lastMessage = lastBody)
                } ?: emptyList()

                _uiState.update {
                    it.copy(conversations = convos, isLoading = false)
                }
            } catch (e: Exception) {
                // Server unavailable — show empty state
                _uiState.update {
                    it.copy(conversations = emptyList(), isLoading = false, error = null)
                }
            }
        }
    }

    fun refresh() {
        loadConversations()
    }
}
