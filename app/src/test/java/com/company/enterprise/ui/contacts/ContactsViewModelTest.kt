package com.company.enterprise.ui.contacts

import com.company.enterprise.data.model.Contact
import com.company.enterprise.manager.DirectoryManager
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
class ContactsViewModelTest {

    private lateinit var mockDirectoryManager: DirectoryManager

    private val mockContacts = listOf(
        Contact(userId = "@alice:matrix.local", displayName = "Alice", department = "Engineering", email = "alice@co.com"),
        Contact(userId = "@bob:matrix.local", displayName = "Bob", department = "Product", email = "bob@co.com"),
        Contact(userId = "@charlie:matrix.local", displayName = "Charlie", department = "Engineering", email = "charlie@co.com")
    )

    @Before
    fun setup() {
        mockDirectoryManager = mockk(relaxed = true)
    }

    @Test
    fun `initial state has empty lists`() = runTest {
        // Given
        coEvery { mockDirectoryManager.getAllContacts() } returns emptyList()
        coEvery { mockDirectoryManager.refreshDirectory() } returns Result.success(Unit)

        // When
        val vm = ContactsViewModel(mockDirectoryManager)

        // Then
        assertEquals(emptyList<Contact>(), vm.uiState.value.contacts)
        assertEquals(emptyList<Contact>(), vm.uiState.value.filteredContacts)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `loadContacts should populate contacts and departments`() = runTest {
        // Given
        coEvery { mockDirectoryManager.refreshDirectory() } returns Result.success(Unit)
        coEvery { mockDirectoryManager.getAllContacts() } returns mockContacts

        // When
        val vm = ContactsViewModel(mockDirectoryManager)

        // Then
        assertEquals(3, vm.uiState.value.contacts.size)
        assertEquals(3, vm.uiState.value.filteredContacts.size)
        assertEquals(listOf("Engineering", "Product"), vm.uiState.value.departments)
        assertEquals("Alice", vm.uiState.value.filteredContacts[0].displayName)
    }

    @Test
    fun `loadContacts exception should leave empty state`() = runTest {
        // Given
        coEvery { mockDirectoryManager.refreshDirectory() } throws RuntimeException("Network down")

        // When
        val vm = ContactsViewModel(mockDirectoryManager)

        // Then
        assertEquals(emptyList<Contact>(), vm.uiState.value.contacts)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `search should filter contacts by name`() = runTest {
        // Given
        coEvery { mockDirectoryManager.refreshDirectory() } returns Result.success(Unit)
        coEvery { mockDirectoryManager.getAllContacts() } returns mockContacts
        val vm = ContactsViewModel(mockDirectoryManager)

        // When
        vm.search("Bob")

        // Then
        assertEquals(1, vm.uiState.value.filteredContacts.size)
        assertEquals("Bob", vm.uiState.value.filteredContacts[0].displayName)
        assertEquals("Bob", vm.uiState.value.searchQuery)
    }

    @Test
    fun `filterByDepartment should filter contacts`() = runTest {
        // Given
        coEvery { mockDirectoryManager.refreshDirectory() } returns Result.success(Unit)
        coEvery { mockDirectoryManager.getAllContacts() } returns mockContacts
        val vm = ContactsViewModel(mockDirectoryManager)

        // When
        vm.filterByDepartment("Engineering")

        // Then
        assertEquals(2, vm.uiState.value.filteredContacts.size)
        assertEquals("Engineering", vm.uiState.value.selectedDepartment)
    }

    @Test
    fun `refresh should reload contacts`() = runTest {
        // Given
        coEvery { mockDirectoryManager.refreshDirectory() } returns Result.success(Unit)
        coEvery { mockDirectoryManager.getAllContacts() } returns mockContacts
        val vm = ContactsViewModel(mockDirectoryManager)
        assertEquals(3, vm.uiState.value.contacts.size)

        coEvery { mockDirectoryManager.getAllContacts() } returns listOf(mockContacts[0])

        // When
        vm.refresh()

        // Then
        assertEquals(1, vm.uiState.value.contacts.size)
    }
}
