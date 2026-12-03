package com.mira.android.data.knowledge
import androidx.room.withTransaction
import com.mira.android.data.local.MiraDatabase
import com.mira.android.data.local.entity.*
import com.mira.android.domain.model.*
import com.mira.android.domain.repository.KnowledgeRepository
import kotlinx.coroutines.flow.map
class RoomKnowledgeRepository(private val db:MiraDatabase):KnowledgeRepository{
 private val dao=db.knowledgeDao()
 override fun observeDocuments()=dao.observeDocuments().map{list->list.map{KnowledgeDocument(it.id,it.displayName,it.fingerprint,it.importedAt)}}
 override suspend fun findDocumentByFingerprint(fingerprint:String)=dao.findByFingerprint(fingerprint)?.let{KnowledgeDocument(it.id,it.displayName,it.fingerprint,it.importedAt)}
 override suspend fun commitImport(draft:com.mira.android.domain.model.PdfImportDraft,duplicatePolicy:DuplicatePolicy)=db.withTransaction{
  val old=dao.findByFingerprint(draft.fingerprint);if(old!=null){when(duplicatePolicy){DuplicatePolicy.CANCEL->return@withTransaction old.id;DuplicatePolicy.REPLACE_EXISTING->dao.deleteDocument(old.id);DuplicatePolicy.KEEP_BOTH->Unit}}
  val fingerprint=if(old!=null&&duplicatePolicy==DuplicatePolicy.KEEP_BOTH)"${draft.fingerprint}:${draft.importedAt}" else draft.fingerprint
  val id=dao.insertDocument(KnowledgeDocumentEntity(displayName=draft.displayName,fingerprint=fingerprint,importedAt=draft.importedAt));dao.insertChunks(draft.chunks.map{KnowledgeChunkEntity(documentId=id,ordinal=it.ordinal,heading=it.heading,displayText=it.displayText,normalizedText=it.normalizedText,pageNumber=it.pageNumber)});id
 }
 override suspend fun deleteDocument(id:Long)=dao.deleteDocument(id)
 override suspend fun upsertEntry(entry:KnowledgeEntry)=dao.upsertEntry(KnowledgeEntryEntity(id=entry.id,title=entry.title,body=entry.body,normalizedText=entry.normalizedText,updatedAt=entry.updatedAt,category=entry.category,code=entry.code,meaning=entry.meaning,program=entry.program,tableName=entry.tableName,location=entry.location,notes=entry.notes,provenance=entry.provenance,userEdited=entry.userEdited))
}
