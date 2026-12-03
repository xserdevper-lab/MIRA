package com.mira.android.feature.notes
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
class NoteEditorScreenTest {
    @get:Rule val composeRule = createComposeRule()
    @Test fun blank_content_cannot_be_saved() {
        composeRule.setContent { NoteEditorScreen(onBack = {}, onSave = { _, _ -> }) }
        composeRule.onNodeWithText("บันทึก").assertIsNotEnabled()
    }
}
