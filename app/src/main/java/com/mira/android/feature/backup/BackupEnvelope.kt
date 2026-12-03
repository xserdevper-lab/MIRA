package com.mira.android.feature.backup
import kotlinx.serialization.Serializable
@Serializable data class BackupEnvelope(val version:Int=1,val exportedAt:Long,val payload:BackupPayload,val checksum:String)
@Serializable data class BackupPayload(val documents:List<BackupDocument> = emptyList(),val chunks:List<BackupChunk> = emptyList(),val entries:List<BackupEntry> = emptyList(),val notes:List<BackupNote> = emptyList(),val chat:List<BackupChat> = emptyList())
@Serializable data class BackupDocument(val id:Long,val displayName:String,val fingerprint:String,val importedAt:Long)
@Serializable data class BackupChunk(val id:Long,val documentId:Long,val ordinal:Int,val heading:String?,val displayText:String,val normalizedText:String,val pageNumber:Int?)
@Serializable data class BackupEntry(val id:Long,val title:String,val body:String,val normalizedText:String,val updatedAt:Long)
@Serializable data class BackupNote(val id:Long,val title:String,val body:String,val pinned:Boolean,val createdAt:Long,val updatedAt:Long)
@Serializable data class BackupChat(val id:Long,val role:String,val text:String,val createdAt:Long)
class InvalidBackup(message:String):Exception(message)
enum class RestoreMode{MERGE,REPLACE}
data class BackupSummary(val documents:Int,val notes:Int,val messages:Int)
data class RestoreSummary(val restored:Int)
