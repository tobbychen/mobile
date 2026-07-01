package com.company.enterprise.ui.im

import com.company.enterprise.data.model.EventId
import com.company.enterprise.data.model.MessageContent
import com.company.enterprise.data.model.MessageEvent
import com.company.enterprise.data.model.MessageList
import com.company.enterprise.data.model.MsgType
import com.company.enterprise.manager.IMManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ChatViewModelTest {

    private lateinit var mockImManager: IMManager

    private val mockMessages = MessageList(
        chunk = listOf(
            MessageEvent("ev1", "@alice", MessageContent(MsgType.TEXT, "Hello"), 1000L),
            MessageEvent("ev2", "@bob", MessageContent(MsgType.TEXT, "Hi there"), 2000L)
        ),
        start = "s1",
        end = "s2"
    )

    @Before
    fun setup() {
        mockImManager = mockk()
    }

    @Test
    fun `initial state has default values`() = runTest {
        // When
        val vm = ChatViewModel(mockImManager)

        // Then
        assertEquals("", vm.uiState.value.roomId)
        assertEquals("", vm.uiState.value.inputText)
        assertTrue(vm.uiState.value.messages.isEmpty())
        assertFalse(vm.uiState.value.isLoading)
        assertFalse(vm.uiState.value.isSending)
    }

    @Test
    fun `loadRoom should load messages`() = runTest {
        // Given
        coEvery { mockImManager.getRoomMessages("room1", null, 50) } returns Result.success(mockMessages)

        // When
        val vm = ChatViewModel(mockImManager)
        vm.loadRoom("room1")

        // Then
        assertEquals("room1", vm.uiState.value.roomId)
        assertEquals(2, vm.uiState.value.messages.size)
        assertEquals("Hello", vm.uiState.value.messages[0].content)
        assertEquals("@alice", vm.uiState.value.messages[0].sender)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `loadRoom exception should show empty messages`() = runTest {
        // Given
        coEvery { mockImManager.getRoomMessages("room1", null, 50) } throws RuntimeException("Not logged in")

        // When
        val vm = ChatViewModel(mockImManager)
        vm.loadRoom("room1")

        // Then
        assertTrue(vm.uiState.value.messages.isEmpty())
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `sendMessage should append message and clear input`() = runTest {
        // Given
        coEvery { mockImManager.getRoomMessages("room1", null, 50) } returns Result.success(mockMessages)
        coEvery { mockImManager.sendMessage("room1", any()) } returns Result.success(EventId("new_ev"))
        val vm = ChatViewModel(mockImManager)
        vm.loadRoom("room1")
        assertEquals(2, vm.uiState.value.messages.size)
        vm.updateInput("Test message")

        // When
        vm.sendMessage()

        // Then
        assertEquals(3, vm.uiState.value.messages.size)
        assertEquals("Test message", vm.uiState.value.messages[2].content)
        assertEquals("Me", vm.uiState.value.messages[2].sender)
        assertEquals("", vm.uiState.value.inputText)
        assertFalse(vm.uiState.value.isSending)
    }

    @Test
    fun `sendMessage with blank input should not call manager`() = runTest {
        // Given
        coEvery { mockImManager.getRoomMessages("room1", null, 50) } returns Result.success(mockMessages)
        val vm = ChatViewModel(mockImManager)
        vm.loadRoom("room1")
        vm.updateInput("   ")

        // When
        vm.sendMessage()

        // Then - input unchanged, no message sent
        assertEquals("   ", vm.uiState.value.inputText)
        assertEquals(2, vm.uiState.value.messages.size)
    }

    @Test
    fun `sendMessage failure should set error`() = runTest {
        // Given
        coEvery { mockImManager.getRoomMessages("room1", null, 50) } returns Result.success(mockMessages)
        coEvery { mockImManager.sendMessage("room1", any()) } returns Result.failure(RuntimeException("Send failed"))
        val vm = ChatViewModel(mockImManager)
        vm.loadRoom("room1")
        vm.updateInput("msg")

        // When
        vm.sendMessage()

        // Then
        assertEquals("Send failed", vm.uiState.value.error)
        assertEquals("msg", vm.uiState.value.inputText) // input preserved on failure
    }

    @Test
    fun `clearError should reset error to null`() = runTest {
        // Given
        coEvery { mockImManager.getRoomMessages("room1", null, 50) } returns Result.success(mockMessages)
        coEvery { mockImManager.sendMessage("room1", any()) } returns Result.failure(RuntimeException("err"))
        val vm = ChatViewModel(mockImManager)
        vm.loadRoom("room1")
        vm.updateInput("x")
        vm.sendMessage()
        assertEquals("err", vm.uiState.value.error)

        // When
        vm.clearError()

        // Then
        assertNull(vm.uiState.value.error)
    }
}
