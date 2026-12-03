package com.mira.android.data.notes

import com.mira.android.data.local.dao.NoteDao
import com.mira.android.data.local.entity.NoteEntity
import com.mira.android.domain.model.*
import com.mira.android.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomNoteRepository(private val dao: NoteDao) : NoteRepository {
    override fun observeNotes(): Flow<List<Note>> = dao.observeAll().map { items -> items.map(NoteEntity::toDomain) }
    override suspend fun get(id: Long): Note? = dao.get(id)?.toDomain()
    override suspend fun create(draft: NoteDraft): Long {
        val now = System.currentTimeMillis()
        val title = draft.title.ifBlank { draft.content.lineSequence().first().take(48) }
        return dao.insert(NoteEntity(title = title, body = draft.content, pinned = draft.pinned, createdAt = now, updatedAt = now, category=draft.category, tags=draft.tags, status=draft.status, scheduledAt=draft.scheduledAt?.toEpochMilli()))
    }
    override suspend fun update(note: Note) = dao.update(note.toEntity())
    override suspend fun delete(id: Long) = dao.delete(id)
    override suspend fun setPinned(id: Long, pinned: Boolean) = dao.setPinned(id, pinned, System.currentTimeMillis())
}

private fun NoteEntity.toDomain() = Note(id, title, body, pinned, createdAt, updatedAt, category, tags, status, scheduledAt)
private fun Note.toEntity() = NoteEntity(id=id,title=title,body=body,pinned=pinned,createdAt=createdAt,updatedAt=updatedAt,category=category,tags=tags,status=status,scheduledAt=scheduledAt)
