package com.mira.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.mira.android.data.local.entity.KnowledgeChunkEntity
import com.mira.android.data.local.entity.KnowledgeDocumentEntity
import com.mira.android.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MiraDatabaseTest {
    private lateinit var database: MiraDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MiraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() = database.close()

    @Test
    fun deleting_document_cascades_to_chunks_and_fts() = runTest {
        val documentId = database.knowledgeDao().insertDocument(
            KnowledgeDocumentEntity(displayName = "guide.pdf", fingerprint = "sha256", importedAt = 1),
        )
        database.knowledgeDao().insertChunks(
            listOf(
                KnowledgeChunkEntity(documentId = documentId, ordinal = 0, displayText = "alpha", normalizedText = "alpha"),
                KnowledgeChunkEntity(documentId = documentId, ordinal = 1, displayText = "beta", normalizedText = "beta"),
            ),
        )

        database.knowledgeDao().deleteDocument(documentId)

        assertEquals(0, database.knowledgeDao().chunkCount(documentId))
        assertEquals(0, database.searchDao().ftsCountForDocument(documentId))
    }

    @Test
    fun notes_are_pinned_first_and_keep_source_type() = runTest {
        database.noteDao().insert(NoteEntity(title = "later", body = "body", pinned = false, updatedAt = 2))
        database.noteDao().insert(NoteEntity(title = "important", body = "body", pinned = true, updatedAt = 1))

        val notes = database.noteDao().observeAll().first()

        assertEquals("important", notes.first().title)
        assertEquals("NOTE", notes.first().sourceType)
    }
}
