package com.mira.android.feature.ai
import com.mira.android.domain.model.*
import org.junit.Assert.*
import org.junit.Test
class AiPromptBuilderTest{@Test fun prompt_contains_only_selected_evidence_and_no_history(){val hit=SearchHit(1,SourceType.PDF_CHUNK,"ฟิลด์","unitprice ราคาขาย",1.0,matchedText="unitprice",confidence=SearchConfidence.EXACT);val prompt=AiPromptBuilder.build("ราคาขายใช้ฟิลด์ไหน",listOf(hit));assertTrue(prompt.contains("unitprice"));assertTrue(prompt.contains("ไม่พบข้อมูล"));assertFalse(prompt.contains("previous chat"));assertFalse(prompt.contains("raw pdf bytes"))}
@Test fun suggestion_evidence_is_excluded_and_output_is_bounded(){val suggestion=SearchHit(2,SourceType.PDF_CHUNK,"guess","x".repeat(10000),.4,confidence=SearchConfidence.SUGGESTION);val prompt=AiPromptBuilder.build("q",listOf(suggestion));assertFalse(prompt.contains("guess"));assertTrue(prompt.length<5000)}
@Test fun parses_raw_responses_output_items(){val body="""{"output":[{"type":"message","content":[{"type":"output_text","text":"unitprice คือราคาขาย"}]}]}""";assertEquals("unitprice คือราคาขาย",OpenAiCompatibleClient.parseOutputText(body))}
}
