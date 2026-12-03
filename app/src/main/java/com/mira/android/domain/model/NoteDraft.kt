package com.mira.android.domain.model

import java.time.Instant

data class NoteDraft(
    val content: String,
    val title: String = "",
    val pinned: Boolean = false,
    val scheduledAt: Instant? = null,
    val category: String = "",
    val tags: String = "",
    val status: String = "",
)
