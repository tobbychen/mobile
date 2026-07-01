package com.company.enterprise.manager

import com.company.enterprise.data.api.MatrixApi
import com.company.enterprise.data.model.Contact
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
 * TDD: 单元测试 - DirectoryManager
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DirectoryManagerTest {

    private lateinit var mockMatrixApi: MatrixApi
    private lateinit var mockTokenStorage: TokenStorage
    private lateinit var mockContactCache: ContactCache
    private lateinit var directoryManager: DirectoryManager

    @Before
    fun setup() {
        mockMatrixApi = mockk()
        mockTokenStorage = mockk(relaxed = true)
        mockContactCache = mockk(relaxed = true)
        directoryManager = DirectoryManager(
            matrixApi = mockMatrixApi,
            tokenStorage = mockTokenStorage,
            contactCache = mockContactCache
        )
    }

    @Test
    fun `searchContacts should return matching contacts`() = runTest {
        // Given
        val query = "张"
        val cachedContacts = listOf(
            Contact(userId = "@zhangsan:matrix.company.internal", displayName = "张三", department = "工程部"),
            Contact(userId = "@lisi:matrix.company.internal", displayName = "李四", department = "产品部")
        )
        coEvery { mockContactCache.getAll() } returns cachedContacts

        // When
        val results = directoryManager.searchContacts(query)

        // Then
        assertEquals(1, results.size)
        assertEquals("张三", results[0].displayName)
    }

    @Test
    fun `searchContacts should return empty for no matches`() = runTest {
        // Given
        val query = "不存在"
        val cachedContacts = listOf(
            Contact(userId = "@zhangsan:matrix.company.internal", displayName = "张三", department = "工程部")
        )
        coEvery { mockContactCache.getAll() } returns cachedContacts

        // When
        val results = directoryManager.searchContacts(query)

        // Then
        assertTrue(results.isEmpty())
    }

    @Test
    fun `getAllContacts should return all contacts`() = runTest {
        // Given
        val expectedContacts = listOf(
            Contact(userId = "@user1:matrix.company.internal", displayName = "User 1", department = "工程部"),
            Contact(userId = "@user2:matrix.company.internal", displayName = "User 2", department = "产品部")
        )
        coEvery { mockContactCache.getAll() } returns expectedContacts

        // When
        val contacts = directoryManager.getAllContacts()

        // Then
        assertEquals(2, contacts.size)
    }

    @Test
    fun `getContactById should return contact when exists`() = runTest {
        // Given
        val userId = "@zhangsan:matrix.company.internal"
        val expectedContact = Contact(
            userId = userId,
            displayName = "张三",
            department = "工程部",
            email = "zhangsan@company.com"
        )
        coEvery { mockContactCache.getById(userId) } returns expectedContact

        // When
        val contact = directoryManager.getContactById(userId)

        // Then
        assertNotNull(contact)
        assertEquals("张三", contact?.displayName)
    }

    @Test
    fun `getContactById should return null when not exists`() = runTest {
        // Given
        val userId = "@nonexistent:matrix.company.internal"
        coEvery { mockContactCache.getById(userId) } returns null

        // When
        val contact = directoryManager.getContactById(userId)

        // Then
        assertNull(contact)
    }

    @Test
    fun `getContactsByDepartment should filter by department`() = runTest {
        // Given
        val department = "工程部"
        val cachedContacts = listOf(
            Contact(userId = "@zhangsan:matrix.company.internal", displayName = "张三", department = "工程部"),
            Contact(userId = "@lisi:matrix.company.internal", displayName = "李四", department = "产品部")
        )
        coEvery { mockContactCache.getAll() } returns cachedContacts

        // When
        val results = directoryManager.getContactsByDepartment(department)

        // Then
        assertEquals(1, results.size)
        assertEquals("工程部", results[0].department)
    }

    @Test
    fun `refreshDirectory should sync from keycloak`() = runTest {
        // Given
        coEvery { mockTokenStorage.getAccessToken() } returns "valid-token"
        coEvery { mockMatrixApi.getUserDirectory("valid-token") } returns Result.success(emptyList())
        coEvery { mockContactCache.saveAll(any()) } returns Unit

        // When
        val result = directoryManager.refreshDirectory()

        // Then
        assertTrue(result.isSuccess)
        coVerify { mockContactCache.saveAll(any()) }
    }
}
