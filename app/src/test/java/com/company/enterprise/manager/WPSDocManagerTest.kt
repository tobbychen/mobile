package com.company.enterprise.manager

import com.company.enterprise.data.api.DocApi
import com.company.enterprise.data.model.WPSDocument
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
 * TDD: 单元测试 - WPSDocManager
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class WPSDocManagerTest {

    private lateinit var mockDocApi: DocApi
    private lateinit var mockDocCache: DocumentCache
    private lateinit var mockVpnManager: VPNManager
    private lateinit var wpsManager: WPSDocManager

    @Before
    fun setup() {
        mockDocApi = mockk()
        mockDocCache = mockk(relaxed = true)
        mockVpnManager = mockk(relaxed = true)
        wpsManager = WPSDocManager(
            docApi = mockDocApi,
            docCache = mockDocCache,
            vpnManager = mockVpnManager
        )
    }

    @Test
    fun `initWPS should configure WPS client`() = runTest {
        // When
        val result = wpsManager.initWPS()

        // Then
        assertTrue(result.isSuccess)
    }

    @Test
    fun `loadDocuments should return document list`() = runTest {
        // Given
        val expectedDocs = listOf(
            WPSDocument(
                id = "doc1",
                name = "Project Plan.docx",
                path = "/docs/project/plan.docx",
                size = 102400,
                lastModified = System.currentTimeMillis(),
                mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            ),
            WPSDocument(
                id = "doc2",
                name = "Budget.xlsx",
                path = "/docs/finance/budget.xlsx",
                size = 204800,
                lastModified = System.currentTimeMillis(),
                mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            )
        )
        coEvery { mockDocApi.listDocuments() } returns Result.success(expectedDocs)
        coEvery { mockDocCache.saveAll(any()) } returns Unit

        // When
        val result = wpsManager.loadDocuments()

        // Then
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
    }

    @Test
    fun `openDocument should return intent for WPS`() = runTest {
        // Given
        val doc = WPSDocument(
            id = "doc1",
            name = "Project Plan.docx",
            path = "/docs/project/plan.docx",
            size = 102400,
            lastModified = System.currentTimeMillis(),
            mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        )
        coEvery { mockVpnManager.isLoggedIn() } returns true

        // When
        val intent = wpsManager.openDocument(doc)

        // Then
        assertNotNull(intent)
    }

    @Test
    fun `openDocument should return null when VPN disconnected`() = runTest {
        // Given
        val doc = WPSDocument(
            id = "doc1",
            name = "Project Plan.docx",
            path = "/docs/project/plan.docx",
            size = 102400,
            lastModified = System.currentTimeMillis(),
            mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        )
        coEvery { mockVpnManager.isLoggedIn() } returns false

        // When
        val intent = wpsManager.openDocument(doc)

        // Then
        assertNull(intent)
    }

    @Test
    fun `saveDocument should upload to server`() = runTest {
        // Given
        val doc = WPSDocument(
            id = "doc1",
            name = "Project Plan.docx",
            path = "/docs/project/plan.docx",
            size = 102400,
            lastModified = System.currentTimeMillis(),
            mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        )
        coEvery { mockDocApi.uploadDocument(doc) } returns Result.success(Unit)

        // When
        val result = wpsManager.saveDocument(doc)

        // Then
        assertTrue(result.isSuccess)
        coVerify { mockDocApi.uploadDocument(doc) }
    }

    @Test
    fun `getRecentDocuments should return last accessed`() = runTest {
        // Given
        val recentDocs = listOf(
            WPSDocument(
                id = "doc1",
                name = "Recently Opened.docx",
                path = "/docs/recent.docx",
                size = 1024,
                lastModified = System.currentTimeMillis(),
                mimeType = "application/msword"
            )
        )
        coEvery { mockDocCache.getRecent() } returns recentDocs

        // When
        val docs = wpsManager.getRecentDocuments()

        // Then
        assertEquals(1, docs.size)
        assertEquals("Recently Opened.docx", docs[0].name)
    }

    @Test
    fun `addToFavorites should persist favorite status`() = runTest {
        // Given
        val doc = WPSDocument(
            id = "doc1",
            name = "Project Plan.docx",
            path = "/docs/project/plan.docx",
            size = 102400,
            lastModified = System.currentTimeMillis(),
            mimeType = "application/msword"
        )
        coEvery { mockDocCache.addFavorite(doc.id) } returns Unit

        // When
        val result = wpsManager.addToFavorites(doc)

        // Then
        assertTrue(result.isSuccess)
        coVerify { mockDocCache.addFavorite(doc.id) }
    }
}
