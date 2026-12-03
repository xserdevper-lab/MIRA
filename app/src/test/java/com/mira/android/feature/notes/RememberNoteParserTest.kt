package com.mira.android.feature.notes

import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class RememberNoteParserTest {
    private val now = Instant.parse("2026-12-03T03:20:00Z")

    @Test fun explicit_commands_return_confirmation_and_preserve_time_text() {
        val result = RememberNoteParser.parse("จำไว้ว่า วันนี้ตอนบ่ายมีประชุม", now)
        assertEquals("วันนี้ตอนบ่ายมีประชุม", (result as RememberParseResult.Confirmation).draft.content)
        assertEquals(null, result.draft.scheduledAt)
        val hr = RememberNoteParser.parse("จำว่า HR แจ้งคอมเสียเวลา 10.20 น.", now)
        assertEquals("HR แจ้งคอมเสียเวลา 10.20 น.", (hr as RememberParseResult.Confirmation).draft.content)
    }

    @Test fun questions_and_blank_commands_are_not_notes() {
        assertEquals(RememberParseResult.NotANote, RememberNoteParser.parse("ตารางราคาชื่ออะไร", now))
        assertEquals(RememberParseResult.NotANote, RememberNoteParser.parse("โน้ตว่า   ", now))
    }
}
