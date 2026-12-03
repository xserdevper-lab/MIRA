package com.mira.android.feature.ai
import com.mira.android.domain.model.SearchHit
object AiPromptBuilder{fun build(question:String,evidence:List<SearchHit>):String="""คุณคือ MIRA ตอบจากหลักฐานที่ให้เท่านั้น ห้ามอนุมานข้อมูลที่ไม่มี หากหลักฐานไม่พอให้ตอบว่า “ไม่พบข้อมูล”
คำถาม: $question
หลักฐาน:
${evidence.take(8).joinToString("\n---\n"){"${it.title}\n${it.snippet}"}}
""".trim()}
