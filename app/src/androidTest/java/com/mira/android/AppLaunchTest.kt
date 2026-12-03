package com.mira.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class AppLaunchTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launches_chat_destination_with_mira_title() {
        composeRule.onNodeWithText("MIRA").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ข้อความ").assertIsDisplayed()
    }
}

