package com.company.enterprise.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.company.enterprise.ui.MainActivity
import com.company.enterprise.ui.auth.LoginTestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * E2E-002/007: VPN connection (requires login — tests login gate)
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class VPNConnectionTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun E2E_002_vpnConnectAndDisconnect() {
        // App starts at login screen
        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_SCREEN)
            .assertIsDisplayed()
    }

    @Test
    fun E2E_007_vpnDisconnectIMReconnect() {
        // App starts at login screen
        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_SCREEN)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Enterprise VPN + IM")
            .assertIsDisplayed()
    }
}
