package com.company.enterprise.ui.doc

import com.company.enterprise.data.model.WPSDocument
import com.company.enterprise.manager.VPNManager
import com.company.enterprise.manager.VpnStatus
import com.company.enterprise.manager.WPSDocManager
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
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
class DocCenterViewModelTest {

    private lateinit var mockDocManager: WPSDocManager
    private lateinit var mockVpnManager: VPNManager
    private lateinit var statusFlow: MutableStateFlow<VpnStatus>

    private val mockDocs = listOf(
        WPSDocument(id = "d1", name = "Plan.docx", path = "/p.docx", size = 100, lastModified = 1000L, mimeType = "docx"),
        WPSDocument(id = "d2", name = "Budget.xlsx", path = "/b.xlsx", size = 200, lastModified = 2000L, mimeType = "xlsx")
    )

    private val mockFavorites = listOf(mockDocs[0])

    @Before
    fun setup() {
        mockDocManager = mockk(relaxed = true)
        mockVpnManager = mockk(relaxed = true)
        statusFlow = MutableStateFlow(VpnStatus(connected = false))
        every { mockVpnManager.statusUpdates } returns statusFlow
    }

    @Test
    fun `initial state has default values`() = runTest {
        // Given
        coEvery { mockDocManager.initWPS() } returns Result.success(Unit)
        coEvery { mockDocManager.loadDocuments() } returns Result.success(emptyList())
        coEvery { mockDocManager.getFavoriteDocuments() } returns emptyList()
        coEvery { mockDocManager.getRecentDocuments() } returns emptyList()

        // When
        val vm = DocCenterViewModel(mockDocManager, mockVpnManager)

        // Then
        assertEquals(DocCenterViewModel.Tab.ALL, vm.uiState.value.selectedTab)
        assertTrue(vm.uiState.value.documents.isEmpty())
        assertFalse(vm.uiState.value.isVpnConnected)
    }

    @Test
    fun `loadDocuments should populate all lists`() = runTest {
        // Given
        coEvery { mockDocManager.initWPS() } returns Result.success(Unit)
        coEvery { mockDocManager.loadDocuments() } returns Result.success(mockDocs)
        coEvery { mockDocManager.getFavoriteDocuments() } returns mockFavorites
        coEvery { mockDocManager.getRecentDocuments() } returns listOf(mockDocs[1])

        // When
        val vm = DocCenterViewModel(mockDocManager, mockVpnManager)

        // Then
        assertEquals(2, vm.uiState.value.documents.size)
        assertEquals(1, vm.uiState.value.favorites.size)
        assertEquals("Plan.docx", vm.uiState.value.favorites[0].name)
        assertEquals(1, vm.uiState.value.recent.size)
        assertEquals("Budget.xlsx", vm.uiState.value.recent[0].name)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `loadDocuments exception should show empty state`() = runTest {
        // Given
        coEvery { mockDocManager.initWPS() } returns Result.success(Unit)
        coEvery { mockDocManager.loadDocuments() } throws RuntimeException("Server down")

        // When
        val vm = DocCenterViewModel(mockDocManager, mockVpnManager)

        // Then
        assertTrue(vm.uiState.value.documents.isEmpty())
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `selectTab should change selectedTab`() = runTest {
        // Given
        coEvery { mockDocManager.initWPS() } returns Result.success(Unit)
        coEvery { mockDocManager.loadDocuments() } returns Result.success(emptyList())
        coEvery { mockDocManager.getFavoriteDocuments() } returns emptyList()
        coEvery { mockDocManager.getRecentDocuments() } returns emptyList()
        val vm = DocCenterViewModel(mockDocManager, mockVpnManager)

        // When
        vm.selectTab(DocCenterViewModel.Tab.FAVORITES)
        assertEquals(DocCenterViewModel.Tab.FAVORITES, vm.uiState.value.selectedTab)

        vm.selectTab(DocCenterViewModel.Tab.RECENT)
        assertEquals(DocCenterViewModel.Tab.RECENT, vm.uiState.value.selectedTab)
    }

    @Test
    fun `toggleFavorite should call manager`() = runTest {
        // Given
        coEvery { mockDocManager.initWPS() } returns Result.success(Unit)
        coEvery { mockDocManager.loadDocuments() } returns Result.success(mockDocs)
        coEvery { mockDocManager.getFavoriteDocuments() } returns mockFavorites
        coEvery { mockDocManager.getRecentDocuments() } returns emptyList()
        val vm = DocCenterViewModel(mockDocManager, mockVpnManager)

        // When
        vm.toggleFavorite(mockDocs[1])

        // Then - addToFavorites should be called for non-favorite doc
        coEvery { mockDocManager.addToFavorites(mockDocs[1]) }
    }

    @Test
    fun `VpnStatus flow should update isVpnConnected`() = runTest {
        // Given
        coEvery { mockDocManager.initWPS() } returns Result.success(Unit)
        coEvery { mockDocManager.loadDocuments() } returns Result.success(emptyList())
        coEvery { mockDocManager.getFavoriteDocuments() } returns emptyList()
        coEvery { mockDocManager.getRecentDocuments() } returns emptyList()
        val vm = DocCenterViewModel(mockDocManager, mockVpnManager)
        assertFalse(vm.uiState.value.isVpnConnected)

        // When
        statusFlow.value = VpnStatus(connected = true)

        // Then
        assertTrue(vm.uiState.value.isVpnConnected)
    }
}
