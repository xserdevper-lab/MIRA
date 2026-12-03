package com.mira.android.feature.notes

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.mira.android.domain.model.Note
import org.junit.Rule
import org.junit.Test

class NoteListScreenTest {
    @get:Rule val composeRule = createComposeRule()
    @Test fun renders_free_form_note_cards_without_database_field_layout() {
        val notes = listOf(
            Note(1, "ประชุมช่วงบ่าย", "วันนี้ตอนบ่ายมีประชุม", true, 1, 1),
            Note(2, "HR แจ้งคอมเสีย", "HR แจ้งคอมเสียเวลา 10.20 น.", false, 1, 1),
        )
        composeRule.setContent { NoteListScreen(notes, {}, {}, {}, { _, _ -> }) }
        composeRule.onNodeWithText("ประชุมช่วงบ่าย").assertIsDisplayed()
        composeRule.onNodeWithText("HR แจ้งคอมเสีย").assertIsDisplayed()
        composeRule.onNodeWithText("unitprice").assertDoesNotExist()
    }
}
