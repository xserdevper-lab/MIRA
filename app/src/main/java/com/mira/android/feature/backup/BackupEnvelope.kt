package com.mira.android.feature.backup
import kotlinx.serialization.Serializable
@Serializable data class BackupEnvelope(val version:Int=1,val exportedAt:Long,val payload:BackupPayload,val checksum:String)
@Serializable data class BackupPayload(val documents:List<BackupDocument> = emptyList(),val chunks:List<BackupChunk> = emptyList(),val entries:List<BackupEntry> = emptyList(),val notes:List<BackupNote> = emptyList(),val chat:List<BackupChat> = emptyList())
@Serializable data class BackupDocument(val id:Long,val displayName:String,val fingerprint:String,val importedAt:Long)
@Serializable data class BackupChunk(val id:Long,val documentId:Long,val ordinal:Int,val heading:String?,val displayText:String,val normalizedText:String,val pageNumber:Int?)
@Serializable data class BackupEntry(val id:Long,val title:String,val body:String,val normalizedText:String,val updatedAt:Long,val category:String="",val code:String="",val meaning:String="",val program:String="",val tableName:String="",val location:String="",val notes:String="",val provenance:String="MANUAL",val userEdited:Boolean=true)
@Serializable data class BackupNote(val id:Long,val title:String,val body:String,val pinned:Boolean,val createdAt:Long,val updatedAt:Long,val category:String="",val tags:String="",val status:String="",val scheduledAt:Long?=null)
@Serializable data class BackupChat(val id:Long,val role:String,val text:String,val createdAt:Long)
class InvalidBackup(message:String):Exception(message)
enum class RestoreMode{MERGE,REPLACE}
data class BackupSummary(val documents:Int,val notes:Int,val messages:Int)
data class RestoreSummary(val restored:Int)
