package com.mira.android.feature.chat
import com.mira.android.domain.model.*
sealed interface ChatOutcome{
 data class Answer(val text:String,val hit:SearchHit):ChatOutcome
 data class NoteConfirmation(val draft:NoteDraft):ChatOutcome
 data class Suggestions(val hits:List<SearchHit>):ChatOutcome
 data class NotFound(val message:String="ไม่พบข้อมูล"):ChatOutcome
}
