package com.company.enterprise.ui.im

import com.company.enterprise.data.model.MessageContent
import com.company.enterprise.data.model.MessageEvent
import com.company.enterprise.data.model.MsgType
import com.company.enterprise.data.model.RoomUpdate
import com.company.enterprise.data.model.SyncResponse
import com.company.enterprise.manager.IMManager
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class MessageListViewModelTest {

    private lateinit var mockImManager: IMManager

    private val mockSyncResponse = SyncResponse(
        nextBatch = "batch_123",
        rooms = listOf(
            RoomUpdate(
                roomId = "!room1:matrix.local",
                timeline = listOf(
                    MessageEvent("ev1", "@alice", MessageContent(MsgType.TEXT, "Hello!"), 1000L)
                )
            ),
            RoomUpdate(
                roomId = "!room2:matrix.local",
                timeline = listOf(
                    MessageEvent("ev2", "@bob", MessageContent(MsgType.TEXT, "PR ready"), 2000L)
                )
            )
        )
    )

    @Before
    fun setup() {
        mockImManager = mockk()
    }

    @Test
    fun `initial state has empty conversations`() = runTest {
        // Given
        coEvery { mockImManager.syncMessages(null) } returns Result.success(SyncResponse("batch", emptyList()))

        // When
        val vm = MessageListViewModel(mockImManager)

        // Then
        assertEquals(emptyList<MessageListViewModel.Conversation>(), vm.uiState.value.conversations)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `sync success should populate conversations`() = runTest {
        // Given
        coEvery { mockImManager.syncMessages(null) } returns Result.success(mockSyncResponse)

        // When
        val vm = MessageListViewModel(mockImManager)

        // Then
        assertEquals(2, vm.uiState.value.conversations.size)
        assertEquals("!room1:matrix.local", vm.uiState.value.conversations[0].id)
        assertEquals("Hello!", vm.uiState.value.conversations[0].lastMessage)
        assertEquals("!room2:matrix.local", vm.uiState.value.conversations[1].id)
    }

    @Test
    fun `sync failure should show empty state gracefully`() = runTest {
        // Given
        coEvery { mockImManager.syncMessages(null) } returns Result.failure(RuntimeException("Network error"))

        // When
        val vm = MessageListViewModel(mockImManager)

        // Then
        assertTrue(vm.uiState.value.conversations.isEmpty())
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `refresh should reload conversations`() = runTest {
        // Given
        coEvery { mockImManager.syncMessages(null) } returns Result.success(SyncResponse("b1", emptyList()))
        val vm = MessageListViewModel(mockImManager)
        assertTrue(vm.uiState.value.conversations.isEmpty())

        coEvery { mockImManager.syncMessages(null) } returns Result.success(mockSyncResponse)

        // When
        vm.refresh()

        // Then
        assertEquals(2, vm.uiState.value.conversations.size)
    }
}
