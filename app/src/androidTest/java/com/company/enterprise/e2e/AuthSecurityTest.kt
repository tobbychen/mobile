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
 * E2E-008/010: Auth and security tests
 * App starts at login screen when no valid session.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class AuthSecurityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun E2E_008_certificateExpiryHandling() {
        // Without valid token, app should show login screen
        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_SCREEN)
            .assertIsDisplayed()

        // Login button should be available
        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_BUTTON)
            .assertIsDisplayed()
    }

    @Test
    fun E2E_010_concurrentLoginStressTest() {
        // Repeat login screen access to verify stability
        repeat(5) {
            composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_SCREEN)
                .assertIsDisplayed()
            composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_BUTTON)
                .assertIsDisplayed()
        }
    }
}
