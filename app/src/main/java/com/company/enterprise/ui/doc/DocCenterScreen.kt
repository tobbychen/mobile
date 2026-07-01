package com.company.enterprise.ui.doc

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.company.enterprise.data.model.WPSDocument

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocCenterScreen(
    onBack: () -> Unit,
    viewModel: DocCenterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Documents") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = uiState.selectedTab.ordinal) {
                Tab(
                    selected = uiState.selectedTab == DocCenterViewModel.Tab.ALL,
                    onClick = { viewModel.selectTab(DocCenterViewModel.Tab.ALL) },
                    text = { Text("All") }
                )
                Tab(
                    selected = uiState.selectedTab == DocCenterViewModel.Tab.FAVORITES,
                    onClick = { viewModel.selectTab(DocCenterViewModel.Tab.FAVORITES) },
                    text = { Text("Favorites") }
                )
                Tab(
                    selected = uiState.selectedTab == DocCenterViewModel.Tab.RECENT,
                    onClick = { viewModel.selectTab(DocCenterViewModel.Tab.RECENT) },
                    text = { Text("Recent") }
                )
            }
            if (uiState.isLoading) {
                Text("Loading...", modifier = Modifier.padding(16.dp))
            }
            when (uiState.selectedTab) {
                DocCenterViewModel.Tab.ALL ->
                    DocumentList(documents = uiState.documents, onItemClick = {})
                DocCenterViewModel.Tab.FAVORITES ->
                    DocumentList(documents = uiState.favorites, onItemClick = {})
                DocCenterViewModel.Tab.RECENT ->
                    DocumentList(documents = uiState.recent, onItemClick = {})
            }
        }
    }
}

@Composable
fun DocumentList(
    documents: List<WPSDocument>,
    onItemClick: (WPSDocument) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(documents) { doc ->
            DocumentItem(doc = doc, onClick = { onItemClick(doc) })
        }
    }
}

@Composable
fun DocumentItem(doc: WPSDocument, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(doc.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${formatSize(doc.size)} · ${formatDate(doc.lastModified)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun FavoriteTab(
    favorites: List<WPSDocument>,
    onItemClick: (WPSDocument) -> Unit
) {
    DocumentList(documents = favorites, onItemClick = onItemClick)
}

@Composable
fun RecentTab(
    recent: List<WPSDocument>,
    onItemClick: (WPSDocument) -> Unit
) {
    DocumentList(documents = recent, onItemClick = onItemClick)
}

private fun formatSize(size: Long): String {
    return when {
        size < 1024 -> "$size B"
        size < 1024 * 1024 -> "${size / 1024} KB"
        else -> "${size / (1024 * 1024)} MB"
    }
}

private fun formatDate(date: Long): String {
    return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        .format(java.util.Date(date))
}
