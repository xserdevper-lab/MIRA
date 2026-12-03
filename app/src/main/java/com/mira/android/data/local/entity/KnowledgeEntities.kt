package com.mira.android.data.local.entity

import androidx.room.*

@Entity(tableName = "knowledge_documents", indices = [Index(value = ["fingerprint"], unique = true)])
data class KnowledgeDocumentEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val displayName: String, val fingerprint: String, val importedAt: Long)

@Entity(tableName = "knowledge_chunks", foreignKeys = [ForeignKey(entity = KnowledgeDocumentEntity::class, parentColumns = ["id"], childColumns = ["documentId"], onDelete = ForeignKey.CASCADE)], indices = [Index("documentId")])
data class KnowledgeChunkEntity(@PrimaryKey(autoGenerate = true) @ColumnInfo(name = "rowid") val id: Long = 0, val documentId: Long, val ordinal: Int, val heading: String? = null, val displayText: String, val normalizedText: String, val pageNumber: Int? = null, val sourceType: String = "PDF_CHUNK")

@Fts4(contentEntity = KnowledgeChunkEntity::class)
@Entity(tableName = "knowledge_chunks_fts")
data class KnowledgeChunkFtsEntity(@PrimaryKey @ColumnInfo(name = "rowid") val rowId: Long, val displayText: String, val normalizedText: String)

@Entity(tableName = "knowledge_entries")
data class KnowledgeEntryEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val body: String, val normalizedText: String, val updatedAt: Long, val sourceType: String = "KNOWLEDGE_ENTRY", val category:String="", val code:String="", val meaning:String="", val program:String="", val tableName:String="", val location:String="", val notes:String="", val provenance:String="MANUAL", val userEdited:Boolean=true)
