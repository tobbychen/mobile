package com.company.enterprise.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.company.enterprise.ui.auth.LoginScreen
import com.company.enterprise.ui.contacts.ContactsScreen
import com.company.enterprise.ui.doc.DocCenterScreen
import com.company.enterprise.ui.home.HomeScreen
import com.company.enterprise.ui.im.ChatScreen
import com.company.enterprise.ui.im.MessageListScreen
import com.company.enterprise.ui.vpn.VPNScreen

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val VPN = "vpn"
    const val MESSAGE_LIST = "messages"
    const val CHAT = "chat/{roomId}"
    const val DOC_CENTER = "docs"
    const val CONTACTS = "contacts"

    fun chat(roomId: String) = "chat/$roomId"
}

@Composable
fun AppNavHost(
    oidcCallbackUri: Uri? = null,
    onCallbackConsumed: () -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                oidcCallbackUri = oidcCallbackUri,
                onCallbackConsumed = onCallbackConsumed,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToVpn = { navController.navigate(Routes.VPN) },
                onNavigateToMessages = { navController.navigate(Routes.MESSAGE_LIST) },
                onNavigateToDocs = { navController.navigate(Routes.DOC_CENTER) },
                onNavigateToContacts = { navController.navigate(Routes.CONTACTS) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.VPN) {
            VPNScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.MESSAGE_LIST) {
            MessageListScreen(
                onOpenChat = { roomId -> navController.navigate(Routes.chat(roomId)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.CHAT) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            ChatScreen(roomId = roomId, onBack = { navController.popBackStack() })
        }
        composable(Routes.DOC_CENTER) {
            DocCenterScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CONTACTS) {
            ContactsScreen(onBack = { navController.popBackStack() })
        }
    }
}
