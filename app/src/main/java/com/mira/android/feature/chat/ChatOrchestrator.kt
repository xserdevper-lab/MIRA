package com.mira.android.feature.chat
import com.mira.android.domain.model.*
import com.mira.android.domain.repository.*
import com.mira.android.feature.notes.*
import java.time.Instant
import com.mira.android.feature.ai.*
class ChatOrchestrator(private val search:SearchRepository,private val notes:NoteRepository,private val history:ChatHistoryRepository,private val aiClient:AiClient?=null,private val aiEnabled:()->Boolean={false}){
 suspend fun handle(message:String):ChatOutcome{
  val clean=message.trim();require(clean.isNotBlank())
  val parsed=RememberNoteParser.parse(clean,Instant.now())
  val outcome=if(parsed is RememberParseResult.Confirmation)ChatOutcome.NoteConfirmation(parsed.draft)else{
   val hits=search.search(clean).ifEmpty{clean.split(Regex("\\s+|(?<=ไหน)|(?=ใช้)")).filter{it.length>=3}.flatMap{search.search(it,5)}.distinctBy{it.sourceType to it.sourceId}}
   val trusted=hits.firstOrNull{it.confidence!=SearchConfidence.SUGGESTION}
   when{trusted!=null->{val local=LocalAnswerFormatter.answer(trusted);val text=if(aiEnabled()&&aiClient!=null)(aiClient.answer(clean,hits) as? AiResult.Success)?.text?:local else local;ChatOutcome.Answer(text,trusted)};hits.isNotEmpty()->ChatOutcome.Suggestions(hits);else->ChatOutcome.NotFound()}
  }
  val now=System.currentTimeMillis();history.append(ChatMessage(role=MessageRole.USER,text=clean,createdAt=now));history.append(ChatMessage(role=MessageRole.ASSISTANT,text=outcome.message(),createdAt=now+1));return outcome
 }
 suspend fun confirmNote(draft:NoteDraft)=notes.create(draft)
 private fun ChatOutcome.message()=when(this){is ChatOutcome.Answer->text;is ChatOutcome.NoteConfirmation->"บันทึกโน้ตนี้ไหม: ${draft.content}";is ChatOutcome.Suggestions->"พบข้อมูลใกล้เคียง: "+hits.joinToString{it.title};is ChatOutcome.NotFound->message}
}
