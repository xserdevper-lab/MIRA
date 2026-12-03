package com.mira.android.domain.repository

import com.mira.android.domain.model.*
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(): Flow<List<Note>>
    suspend fun get(id: Long): Note?
    suspend fun create(draft: NoteDraft): Long
    suspend fun update(note: Note)
    suspend fun delete(id: Long)
    suspend fun setPinned(id: Long, pinned: Boolean)
}
interface KnowledgeRepository {
    fun observeDocuments(): Flow<List<KnowledgeDocument>>
    suspend fun findDocumentByFingerprint(fingerprint: String): KnowledgeDocument?
    suspend fun commitImport(draft: PdfImportDraft, duplicatePolicy: DuplicatePolicy): Long
    suspend fun deleteDocument(id: Long)
    suspend fun upsertEntry(entry: KnowledgeEntry): Long
}
interface ChatHistoryRepository {
    fun observeMessages(): Flow<List<ChatMessage>>
    suspend fun append(message: ChatMessage): Long
    suspend fun clear()
}
interface SearchRepository { suspend fun search(query: String, limit: Int = 10): List<SearchHit> }
