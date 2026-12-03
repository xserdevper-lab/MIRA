package com.mira.android
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
class MiraEndToEndTest{@get:Rule val rule=createAndroidComposeRule<MainActivity>();@Test fun core_navigation_exposes_local_workflows_without_notification_prompt(){rule.onNodeWithText("MIRA").assertExists();rule.onNodeWithContentDescription("องค์ความรู้").performClick();rule.onNodeWithText("เพิ่มไฟล์ PDF",substring=true).assertExists();rule.onNodeWithText("โน้ตที่บันทึกไว้",substring=true).assertExists();rule.onNodeWithText("สำรองและกู้คืน",substring=true).assertExists();rule.onNodeWithText("อนุญาตการแจ้งเตือน",substring=true).assertDoesNotExist()}}
