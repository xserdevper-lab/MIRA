package com.mira.android.data.local.dao
import androidx.room.*
data class ChunkSearchRow(val id: Long, val documentId: Long, val title: String, val snippet: String)
@Dao interface SearchDao {
    @Query("SELECT COUNT(*) FROM knowledge_chunks_fts f JOIN knowledge_chunks c ON c.rowid = f.rowid WHERE c.documentId = :documentId") suspend fun ftsCountForDocument(documentId: Long): Int
    @Query("SELECT c.rowid AS id, c.documentId, d.displayName AS title, c.displayText AS snippet FROM knowledge_chunks_fts f JOIN knowledge_chunks c ON c.rowid = f.rowid JOIN knowledge_documents d ON d.id = c.documentId WHERE knowledge_chunks_fts MATCH :query LIMIT :limit")
    suspend fun searchChunks(query: String, limit: Int): List<ChunkSearchRow>
}
