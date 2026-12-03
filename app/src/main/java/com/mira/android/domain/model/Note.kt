package com.mira.android.domain.model

data class Note(val id: Long = 0, val title: String, val body: String, val pinned: Boolean = false, val createdAt: Long, val updatedAt: Long)
data class NoteDraft(val title: String, val body: String, val pinned: Boolean = false)
