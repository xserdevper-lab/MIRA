package com.mira.android.domain.model

enum class SearchConfidence { EXACT, STRONG, SUGGESTION }
data class SearchHit(val sourceId: Long, val sourceType: SourceType, val title: String, val snippet: String, val score: Double, val documentId: Long? = null, val matchedText: String = "", val confidence: SearchConfidence = SearchConfidence.SUGGESTION)
