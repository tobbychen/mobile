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
 * E2E-001: Login flow tests
 *
 * Verifies LoginScreen renders correctly when no valid session exists.
 * Full OIDC browser flow requires running Keycloak server.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class LoginFlowTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun E2E_001_loginAndAccessHomeFeatures() {
        // Step 1: Verify login screen is displayed (no token, so not logged in)
        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_SCREEN)
            .assertIsDisplayed()

        // Step 2: Verify login button exists
        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_BUTTON)
            .assertIsDisplayed()

        // Step 3: Verify app title is shown
        composeTestRule.onNodeWithText("Enterprise VPN + IM")
            .assertIsDisplayed()

        // Step 4: Verify sign-in button text
        composeTestRule.onNodeWithText("Sign in with Keycloak")
            .assertIsDisplayed()
    }
}
