package com.mira.android.feature.chat
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
class ChatScreenTest{@get:Rule val rule=createComposeRule();@Test fun chat_has_accessible_actions_and_placeholder(){rule.setContent{ChatScreen(ChatState(),{},{},{},{},{})};rule.onNodeWithContentDescription("องค์ความรู้").assertExists();rule.onNodeWithContentDescription("ตั้งค่า").assertExists();rule.onNodeWithContentDescription("ส่ง").assertExists();rule.onNodeWithText("ถาม หรือบอกให้ MIRA จำ...").assertExists()}}
