package com.company.enterprise.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.company.enterprise.ui.navigation.AppNavHost
import com.company.enterprise.ui.theme.EnterpriseTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // OIDC callback URI received from browser redirect
    private var pendingOidcUri by mutableStateOf<android.net.Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Handle cold start from browser redirect
        intent?.data?.let { uri ->
            pendingOidcUri = uri
        }
        setContent {
            EnterpriseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost(
                        oidcCallbackUri = pendingOidcUri,
                        onCallbackConsumed = { pendingOidcUri = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Handle warm start redirect from browser
        intent.data?.let { uri ->
            pendingOidcUri = uri
        }
    }
}
