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
 * E2E-005: Contacts screen (requires login — tests login gate)
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class ContactsTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun E2E_005_contactsSearch() {
        // App starts at login screen (no valid session)
        composeTestRule.onNodeWithTag(LoginTestTags.LOGIN_SCREEN)
            .assertIsDisplayed()

        // Login button is displayed
        composeTestRule.onNodeWithText("Sign in with Keycloak")
            .assertIsDisplayed()
    }
}
