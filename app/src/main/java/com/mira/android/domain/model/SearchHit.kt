package com.mira.android.domain.model

data class SearchHit(val sourceId: Long, val sourceType: SourceType, val title: String, val snippet: String, val score: Double, val documentId: Long? = null)
