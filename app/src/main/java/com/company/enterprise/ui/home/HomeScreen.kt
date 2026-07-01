package com.company.enterprise.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

object HomeTestTags {
    const val VPN_STATUS_CARD = "vpn_status_card"
    const val IM_ENTRY = "im_entry"
    const val DOC_ENTRY = "doc_entry"
    const val CONTACTS_ENTRY = "contacts_entry"
    const val USER_NAME = "user_name"
    const val MANAGE_VPN_BUTTON = "manage_vpn_button"
}

@Composable
fun HomeScreen(
    onNavigateToVpn: () -> Unit,
    onNavigateToMessages: () -> Unit,
    onNavigateToDocs: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onLogout: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        UserProfileHeader(userName = uiState.userName, onLogout = {
            viewModel.logout()
            onLogout()
        })
        Spacer(modifier = Modifier.height(8.dp))
        VpnStatusCard(
            isConnected = uiState.isVpnConnected,
            onClick = onNavigateToVpn
        )
        QuickActions(
            onMessagesClick = onNavigateToMessages,
            onDocsClick = onNavigateToDocs,
            onContactsClick = onNavigateToContacts
        )
        RecentConversations()
    }
}

@Composable
fun UserProfileHeader(userName: String, onLogout: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = userName,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .weight(1f)
                .testTag(HomeTestTags.USER_NAME)
        )
        TextButton(onClick = onLogout) {
            Text("Logout")
        }
    }
}

@Composable
fun VpnStatusCard(isConnected: Boolean, onClick: () -> Unit) {
    val statusText = if (isConnected) "Connected" else "Disconnected"
    val statusColor = if (isConnected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.error

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(HomeTestTags.VPN_STATUS_CARD),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "VPN Status",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                color = statusColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onClick,
                modifier = Modifier.testTag(HomeTestTags.MANAGE_VPN_BUTTON)
            ) {
                Text("Manage VPN")
            }
        }
    }
}

@Composable
fun QuickActions(
    onMessagesClick: () -> Unit,
    onDocsClick: () -> Unit,
    onContactsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ActionButton(
            label = "Messages",
            onClick = onMessagesClick,
            modifier = Modifier
                .weight(1f)
                .testTag(HomeTestTags.IM_ENTRY)
        )
        ActionButton(
            label = "Docs",
            onClick = onDocsClick,
            modifier = Modifier
                .weight(1f)
                .testTag(HomeTestTags.DOC_ENTRY)
        )
        ActionButton(
            label = "Contacts",
            onClick = onContactsClick,
            modifier = Modifier
                .weight(1f)
                .testTag(HomeTestTags.CONTACTS_ENTRY)
        )
    }
}

@Composable
private fun ActionButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun RecentConversations() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Recent Conversations",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No recent conversations",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
