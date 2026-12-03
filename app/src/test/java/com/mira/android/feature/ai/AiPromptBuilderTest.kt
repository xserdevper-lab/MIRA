package com.mira.android.feature.ai
import com.mira.android.domain.model.*
import org.junit.Assert.*
import org.junit.Test
class AiPromptBuilderTest{@Test fun prompt_contains_only_selected_evidence_and_no_history(){val hit=SearchHit(1,SourceType.PDF_CHUNK,"ฟิลด์","unitprice ราคาขาย",1.0,matchedText="unitprice",confidence=SearchConfidence.EXACT);val prompt=AiPromptBuilder.build("ราคาขายใช้ฟิลด์ไหน",listOf(hit));assertTrue(prompt.contains("unitprice"));assertTrue(prompt.contains("ไม่พบข้อมูล"));assertFalse(prompt.contains("previous chat"));assertFalse(prompt.contains("raw pdf bytes"))}}
