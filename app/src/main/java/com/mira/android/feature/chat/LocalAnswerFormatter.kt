package com.mira.android.feature.chat
import com.mira.android.domain.model.SearchHit
object LocalAnswerFormatter { fun answer(hit:SearchHit):String="${hit.snippet.trim()}\n\nแหล่งข้อมูล: ${hit.title}" }
