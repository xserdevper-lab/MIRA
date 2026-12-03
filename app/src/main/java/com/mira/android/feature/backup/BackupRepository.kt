package com.mira.android.feature.backup

import androidx.room.withTransaction
import com.mira.android.data.local.MiraDatabase
import com.mira.android.data.local.entity.*
import java.io.InputStream
import java.io.OutputStream

class BackupRepository(private val db: MiraDatabase) {
    suspend fun export(output: OutputStream): BackupSummary {
        val k = db.knowledgeDao(); val n = db.noteDao(); val c = db.chatMessageDao()
        val docs = k.allDocuments(); val notes = n.allOnce(); val chat = c.allOnce()
        val payload = BackupPayload(
            documents = docs.map { BackupDocument(it.id, it.displayName, it.fingerprint, it.importedAt) },
            chunks = k.allChunks().map { BackupChunk(it.id, it.documentId, it.ordinal, it.heading, it.displayText, it.normalizedText, it.pageNumber) },
            entries = k.allEntries().map { BackupEntry(it.id, it.title, it.body, it.normalizedText, it.updatedAt, it.category, it.code, it.meaning, it.program, it.tableName, it.location, it.notes, it.provenance, it.userEdited) },
            notes = notes.map { BackupNote(it.id, it.title, it.body, it.pinned, it.createdAt, it.updatedAt, it.category, it.tags, it.status, it.scheduledAt) },
            chat = chat.map { BackupChat(it.id, it.role, it.text, it.createdAt) },
        )
        output.writer().use { it.write(BackupCodec.encode(BackupEnvelope(exportedAt = System.currentTimeMillis(), payload = payload, checksum = ""))) }
        return BackupSummary(docs.size, notes.size, chat.size)
    }

    fun preview(input: InputStream): BackupPreview = BackupCodec.decode(input).payload.let {
        BackupPreview(it.documents.size, it.chunks.size, it.entries.size, it.notes.size, it.chat.size)
    }

    suspend fun restore(input: InputStream, mode: RestoreMode): RestoreSummary {
        val p = BackupCodec.decode(input).payload
        return db.withTransaction {
            val k = db.knowledgeDao(); val n = db.noteDao(); val c = db.chatMessageDao()
            fun entry(e: BackupEntry, id: Long = 0) = KnowledgeEntryEntity(id, e.title, e.body, e.normalizedText, e.updatedAt, category=e.category, code=e.code, meaning=e.meaning, program=e.program, tableName=e.tableName, location=e.location, notes=e.notes, provenance=e.provenance, userEdited=e.userEdited)
            fun note(x: BackupNote, id: Long = 0) = NoteEntity(id=id, title=x.title, body=x.body, pinned=x.pinned, createdAt=x.createdAt, updatedAt=x.updatedAt, category=x.category, tags=x.tags, status=x.status, scheduledAt=x.scheduledAt)
            if (mode == RestoreMode.REPLACE) {
                c.clear(); n.clear(); k.clearDocuments(); k.clearEntries()
                k.restoreDocuments(p.documents.map { KnowledgeDocumentEntity(it.id, it.displayName, it.fingerprint, it.importedAt) })
                k.restoreChunks(p.chunks.map { KnowledgeChunkEntity(it.id, it.documentId, it.ordinal, it.heading, it.displayText, it.normalizedText, it.pageNumber) })
                k.restoreEntries(p.entries.map { entry(it, it.id) })
                n.restore(p.notes.map { note(it, it.id) })
                c.restore(p.chat.map { ChatMessageEntity(it.id, it.role, it.text, it.createdAt) })
            } else {
                val idMap = mutableMapOf<Long, Long>(); val newlyCreated = mutableSetOf<Long>()
                p.documents.forEach { d ->
                    val existing = k.findByFingerprint(d.fingerprint)
                    val target = existing?.id ?: k.insertDocument(KnowledgeDocumentEntity(displayName=d.displayName, fingerprint=d.fingerprint, importedAt=d.importedAt)).also { newlyCreated += d.id }
                    idMap[d.id] = target
                }
                k.insertChunks(p.chunks.filter { it.documentId in newlyCreated }.map { KnowledgeChunkEntity(documentId=idMap.getValue(it.documentId), ordinal=it.ordinal, heading=it.heading, displayText=it.displayText, normalizedText=it.normalizedText, pageNumber=it.pageNumber) })
                p.entries.forEach { k.upsertEntry(entry(it)) }
                p.notes.forEach { n.insert(note(it)) }
                p.chat.forEach { c.insert(ChatMessageEntity(role=it.role, text=it.text, createdAt=it.createdAt)) }
            }
            RestoreSummary(p.documents.size + p.entries.size + p.notes.size + p.chat.size)
        }
    }
}
