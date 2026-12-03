package com.mira.android.feature.chat
import com.mira.android.domain.model.*
import com.mira.android.domain.repository.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
class ChatOrchestratorTest {
 @Test fun exact_fact_answers_and_unknown_never_guesses()=runTest{val search=FakeSearch(listOf(SearchHit(1,SourceType.PDF_CHUNK,"ฟิลด์ราคาขาย","unitprice ราคาขาย",1.0,matchedText="unitprice",confidence=SearchConfidence.EXACT)));val o=ChatOrchestrator(search,FakeNotes(),FakeHistory());assertTrue((o.handle("ราคาขายใช้ฟิลด์ไหน") as ChatOutcome.Answer).text.contains("unitprice"));search.hits=emptyList();assertEquals(ChatOutcome.NotFound("ไม่พบข้อมูล"),o.handle("ตารางที่ไม่มีอยู่ชื่ออะไร"))}
 @Test fun remember_command_confirms_without_searching()=runTest{val search=FakeSearch(emptyList());val result=ChatOrchestrator(search,FakeNotes(),FakeHistory()).handle("จำไว้ว่า วันนี้ตอนบ่ายมีประชุม");assertTrue(result is ChatOutcome.NoteConfirmation);assertEquals(0,search.calls)}
}
private class FakeSearch(var hits:List<SearchHit>):SearchRepository{var calls=0;override suspend fun search(query:String,limit:Int):List<SearchHit>{calls++;return hits}}
private class FakeNotes:NoteRepository{override fun observeNotes()=flowOf(emptyList<Note>());override suspend fun get(id:Long)=null;override suspend fun create(draft:NoteDraft)=1L;override suspend fun update(note:Note){};override suspend fun delete(id:Long){};override suspend fun setPinned(id:Long,pinned:Boolean){}}
private class FakeHistory:ChatHistoryRepository{override fun observeMessages()=flowOf(emptyList<ChatMessage>());override suspend fun append(message:ChatMessage)=1L;override suspend fun clear(){}}
