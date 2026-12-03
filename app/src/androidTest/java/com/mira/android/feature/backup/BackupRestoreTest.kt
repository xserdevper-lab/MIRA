package com.mira.android.feature.backup
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
class BackupRestoreTest{@get:Rule val rule=createComposeRule();@Test fun explains_key_exclusion(){rule.setContent{BackupRestoreScreen(BackupUiState(),{},{},{})};rule.onNodeWithText("API key จะไม่ถูกใส่ในไฟล์สำรอง").assertExists();rule.onNodeWithText("สร้างไฟล์สำรอง").assertExists();rule.onNodeWithText("เลือกไฟล์เพื่อกู้คืน").assertExists()}}
