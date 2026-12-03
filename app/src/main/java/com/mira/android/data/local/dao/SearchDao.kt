package com.mira.android.data.local.dao
import androidx.room.*
data class SearchCandidateRow(val id:Long,val sourceType:String,val title:String,val snippet:String,val matchedText:String,val documentId:Long?)
@Dao interface SearchDao {
 @Query("SELECT COUNT(*) FROM knowledge_chunks_fts f JOIN knowledge_chunks c ON c.rowid=f.rowid WHERE c.documentId=:documentId") suspend fun ftsCountForDocument(documentId:Long):Int
 @Query("""SELECT c.rowid AS id,'PDF_CHUNK' AS sourceType,d.displayName AS title,c.displayText AS snippet,c.normalizedText AS matchedText,c.documentId AS documentId FROM knowledge_chunks c JOIN knowledge_documents d ON d.id=c.documentId WHERE c.normalizedText=:query
 UNION ALL SELECT id,'KNOWLEDGE_ENTRY',title,body,code,NULL FROM knowledge_entries WHERE lower(code)=:query OR normalizedText=:query
 UNION ALL SELECT id,'NOTE',title,body,lower(title),NULL FROM notes WHERE lower(title)=:query LIMIT :limit""") suspend fun exactCandidates(query:String,limit:Int):List<SearchCandidateRow>
 @Query("SELECT c.rowid AS id,'PDF_CHUNK' AS sourceType,d.displayName AS title,c.displayText AS snippet,c.normalizedText AS matchedText,c.documentId AS documentId FROM knowledge_chunks_fts f JOIN knowledge_chunks c ON c.rowid=f.rowid JOIN knowledge_documents d ON d.id=c.documentId WHERE knowledge_chunks_fts MATCH :query ORDER BY c.rowid LIMIT :limit") suspend fun ftsCandidates(query:String,limit:Int):List<SearchCandidateRow>
 @Query("""SELECT c.rowid AS id,'PDF_CHUNK' AS sourceType,d.displayName AS title,c.displayText AS snippet,c.normalizedText AS matchedText,c.documentId AS documentId FROM knowledge_chunks c JOIN knowledge_documents d ON d.id=c.documentId WHERE c.normalizedText LIKE :pattern
 UNION ALL SELECT id,'KNOWLEDGE_ENTRY',title,body,normalizedText,NULL FROM knowledge_entries WHERE normalizedText LIKE :pattern
 UNION ALL SELECT id,'NOTE',title,body,lower(title||' '||body),NULL FROM notes WHERE lower(title||' '||body) LIKE :pattern LIMIT :limit""") suspend fun likeCandidates(pattern:String,limit:Int):List<SearchCandidateRow>
 @Query("""SELECT * FROM (SELECT c.rowid AS id,'PDF_CHUNK' AS sourceType,d.displayName AS title,c.displayText AS snippet,c.normalizedText AS matchedText,c.documentId AS documentId FROM knowledge_chunks c JOIN knowledge_documents d ON d.id=c.documentId
 UNION ALL SELECT id,'KNOWLEDGE_ENTRY',title,body,normalizedText,NULL FROM knowledge_entries
 UNION ALL SELECT id,'NOTE',title,body,lower(title||' '||body),NULL FROM notes) ORDER BY sourceType,id LIMIT :limit""") suspend fun boundedCandidates(limit:Int):List<SearchCandidateRow>
}
