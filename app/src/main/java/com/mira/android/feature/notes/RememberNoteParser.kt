package com.mira.android.feature.notes

import com.mira.android.domain.model.NoteDraft
import java.time.Instant

sealed interface RememberParseResult {
    data object NotANote : RememberParseResult
    data class Confirmation(val draft: NoteDraft) : RememberParseResult
}

object RememberNoteParser {
    private val prefixes = listOf("จำไว้ว่า", "จำว่า", "โน้ตว่า")
    fun parse(message: String, now: Instant): RememberParseResult {
        val text = message.trim()
        val prefix = prefixes.firstOrNull(text::startsWith) ?: return RememberParseResult.NotANote
        val content = text.removePrefix(prefix).trim()
        if (content.isBlank()) return RememberParseResult.NotANote
        @Suppress("UNUSED_VARIABLE") val parsedAt = now
        return RememberParseResult.Confirmation(NoteDraft(content = content))
    }
}
