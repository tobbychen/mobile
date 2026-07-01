package com.company.enterprise.manager

import com.company.enterprise.data.api.MatrixApi
import com.company.enterprise.data.model.EventId
import com.company.enterprise.data.model.LoginRequest
import com.company.enterprise.data.model.LoginResponse
import com.company.enterprise.data.model.MessageContent
import com.company.enterprise.data.model.MessageList
import com.company.enterprise.data.model.MsgType
import com.company.enterprise.data.model.RoomInfo
import com.company.enterprise.data.model.SyncResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * TDD: 单元测试 - IMManager (Matrix SDK)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class IMManagerTest {

    private lateinit var mockMatrixApi: MatrixApi
    private lateinit var mockTokenStorage: TokenStorage
    private lateinit var imManager: IMManager

    @Before
    fun setup() {
        mockMatrixApi = mockk()
        mockTokenStorage = mockk(relaxed = true)
        imManager = IMManager(
            matrixApi = mockMatrixApi,
            tokenStorage = mockTokenStorage
        )
    }

    @Test
    fun `login should authenticate and establish session`() = runTest {
        // Given
        val loginRequest = LoginRequest(
            type = "m.login.password",
            identifier = "testuser",
            password = "Test123!"
        )
        val expectedResponse = LoginResponse(
            userId = "@testuser:matrix.company.internal",
            accessToken = "matrix-access-token",
            deviceId = "DEVICE123"
        )
        coEvery { mockMatrixApi.login(loginRequest) } returns Result.success(expectedResponse)

        // When
        val result = imManager.login("testuser", "Test123!")

        // Then
        assertTrue(result.isSuccess)
        val response = result.getOrNull()
        assertNotNull(response)
        assertEquals("@testuser:matrix.company.internal", response?.userId)
    }

    @Test
    fun `login should fail when no access token`() = runTest {
        // Given
        val loginRequest = LoginRequest(
            type = "m.login.password",
            identifier = "testuser",
            password = "wrong"
        )
        coEvery { mockMatrixApi.login(loginRequest) } returns Result.failure(
            RuntimeException("M_FORBIDDEN")
        )

        // When
        val result = imManager.login("testuser", "wrong")

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `sendMessage should deliver message to room`() = runTest {
        // Given
        val roomId = "!room:matrix.company.internal"
        val content = MessageContent(MsgType.TEXT, "Hello World")
        val expectedEventId = EventId("\$event123")
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"
        coEvery { mockMatrixApi.sendMessage("valid-token", roomId, content) } returns Result.success(expectedEventId)

        // When
        val result = imManager.sendMessage(roomId, content)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(expectedEventId, result.getOrNull())
    }

    @Test
    fun `sendMessage should fail when not logged in`() = runTest {
        // Given
        coEvery { mockTokenStorage.getAccessToken() } returns null

        // When
        val result = imManager.sendMessage(
            "!room:matrix.company.internal",
            MessageContent(MsgType.TEXT, "Hello")
        )

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `syncMessages should return new messages since last sync`() = runTest {
        // Given
        val since = "token123"
        val expectedSync = SyncResponse(
            nextBatch = "newToken456",
            rooms = emptyList()
        )
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"
        coEvery { mockMatrixApi.sync("valid-token", since) } returns Result.success(expectedSync)

        // When
        val result = imManager.syncMessages(since)

        // Then
        assertTrue(result.isSuccess)
        assertEquals("newToken456", result.getOrNull()?.nextBatch)
    }

    @Test
    fun `getRoomMessages should return paginated messages`() = runTest {
        // Given
        val roomId = "!room:matrix.company.internal"
        val expectedMessages = MessageList(
            chunk = emptyList(),
            start = "token1",
            end = "token100"
        )
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"
        coEvery { mockMatrixApi.getRoomMessages("valid-token", roomId, "token1", 50) } returns Result.success(expectedMessages)

        // When
        val result = imManager.getRoomMessages(roomId, "token1", 50)

        // Then
        assertTrue(result.isSuccess)
    }

    @Test
    fun `searchRoom should find room by alias`() = runTest {
        // Given
        val alias = "#general:matrix.company.internal"
        val expectedRoom = RoomInfo(
            roomId = "!general:matrix.company.internal",
            canonicalAlias = alias,
            name = "General"
        )
        coEvery { mockMatrixApi.getRoomByAlias(alias) } returns Result.success(expectedRoom)

        // When
        val room = imManager.searchRoom(alias)

        // Then
        assertNotNull(room)
        assertEquals("!general:matrix.company.internal", room?.roomId)
    }

    @Test
    fun `searchRoom should return null when room not found`() = runTest {
        // Given
        val alias = "#nonexistent:matrix.company.internal"
        coEvery { mockMatrixApi.getRoomByAlias(alias) } returns Result.success(null)

        // When
        val room = imManager.searchRoom(alias)

        // Then
        assertNull(room)
    }

    @Test
    fun `setEnabled should connect or disconnect based on value`() = runTest {
        // Given
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"

        // When
        imManager.setEnabled(true)

        // Then
        // Should start sync loop
    }

    @Test
    fun `logout should clear session and tokens`() = runTest {
        // Given
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"
        coEvery { mockMatrixApi.logout("valid-token") } returns Result.success(Unit)
        coEvery { mockTokenStorage.clear() } returns Unit

        // When
        imManager.logout()

        // Then
        coVerify { mockTokenStorage.clear() }
    }

    @Test
    fun `getContacts should return synchronized directory`() = runTest {
        // Given
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"
        coEvery { mockMatrixApi.getUserDirectory("valid-token") } returns Result.success(emptyList())

        // When
        val contacts = imManager.getContacts()

        // Then
        assertNotNull(contacts)
    }

    @Test
    fun `sendMessage should retry on transient failure`() = runTest {
        // Given
        val roomId = "!room:matrix.company.internal"
        val content = MessageContent(MsgType.TEXT, "Hello")
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"
        coEvery { mockMatrixApi.sendMessage(any(), any(), any()) } returnsMany listOf(
            Result.failure(RuntimeException("Network error")),
            Result.success(EventId("\$event123"))
        )

        // When
        val result = imManager.sendMessage(roomId, content)

        // Then
        assertTrue(result.isSuccess)
        coVerify(exactly = 2) { mockMatrixApi.sendMessage(any(), any(), any()) }
    }
}
