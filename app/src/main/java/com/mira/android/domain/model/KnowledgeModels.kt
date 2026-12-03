package com.mira.android.domain.model

enum class SourceType { PDF_CHUNK, KNOWLEDGE_ENTRY, NOTE }
data class KnowledgeDocument(val id: Long, val displayName: String, val fingerprint: String, val importedAt: Long)
data class KnowledgeChunk(val id: Long = 0, val documentId: Long = 0, val ordinal: Int, val heading: String? = null, val displayText: String, val normalizedText: String, val pageNumber: Int? = null)
data class KnowledgeEntry(val id: Long = 0, val title: String, val body: String, val normalizedText: String, val updatedAt: Long)
data class PdfImportDraft(val displayName: String, val fingerprint: String, val chunks: List<KnowledgeChunk>, val importedAt: Long)
enum class DuplicatePolicy { CANCEL, REPLACE_EXISTING, KEEP_BOTH }
