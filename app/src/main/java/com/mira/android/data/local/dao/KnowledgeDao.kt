package com.mira.android.data.local.dao
import androidx.room.*
import com.mira.android.data.local.entity.*
import kotlinx.coroutines.flow.Flow
@Dao interface KnowledgeDao {
    @Query("SELECT * FROM knowledge_documents ORDER BY importedAt DESC") fun observeDocuments(): Flow<List<KnowledgeDocumentEntity>>
    @Insert suspend fun insertDocument(document: KnowledgeDocumentEntity): Long
    @Insert suspend fun insertChunks(chunks: List<KnowledgeChunkEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertEntry(entry: KnowledgeEntryEntity): Long
    @Query("SELECT * FROM knowledge_documents WHERE fingerprint = :fingerprint LIMIT 1") suspend fun findByFingerprint(fingerprint: String): KnowledgeDocumentEntity?
    @Query("DELETE FROM knowledge_documents WHERE id = :id") suspend fun deleteDocument(id: Long)
    @Query("SELECT COUNT(*) FROM knowledge_chunks WHERE documentId = :documentId") suspend fun chunkCount(documentId: Long): Int
    @Query("SELECT * FROM knowledge_documents") suspend fun allDocuments(): List<KnowledgeDocumentEntity>
    @Query("SELECT * FROM knowledge_chunks") suspend fun allChunks(): List<KnowledgeChunkEntity>
    @Query("SELECT * FROM knowledge_entries") suspend fun allEntries(): List<KnowledgeEntryEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun restoreDocuments(items: List<KnowledgeDocumentEntity>): List<Long>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun restoreChunks(items: List<KnowledgeChunkEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restoreEntries(items: List<KnowledgeEntryEntity>)
    @Query("DELETE FROM knowledge_documents") suspend fun clearDocuments()
    @Query("DELETE FROM knowledge_entries") suspend fun clearEntries()
}
