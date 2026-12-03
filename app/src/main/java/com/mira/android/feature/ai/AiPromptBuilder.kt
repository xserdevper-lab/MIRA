package com.mira.android.feature.ai
import com.mira.android.domain.model.SearchHit
import com.mira.android.domain.model.SearchConfidence
object AiPromptBuilder{fun build(question:String,evidence:List<SearchHit>):String="""คุณคือ MIRA ตอบจากหลักฐานที่ให้เท่านั้น ห้ามอนุมานข้อมูลที่ไม่มี หากหลักฐานไม่พอให้ตอบว่า “ไม่พบข้อมูล”
คำถาม: $question
หลักฐาน:
${evidence.filter{it.confidence==SearchConfidence.EXACT||it.confidence==SearchConfidence.STRONG}.take(6).joinToString("\n---\n"){"${it.title.take(120)}\n${it.snippet.take(1200)}"}.take(4500)}
""".trim()}
