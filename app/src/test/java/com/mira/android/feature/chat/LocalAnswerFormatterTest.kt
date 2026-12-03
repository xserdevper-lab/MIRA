package com.mira.android.feature.chat
import com.mira.android.domain.model.*
import org.junit.Assert.*
import org.junit.Test
class LocalAnswerFormatterTest{@Test fun direct_answer_includes_code_without_page_number(){val text=LocalAnswerFormatter.answer(SearchHit(1,SourceType.PDF_CHUNK,"คู่มือ","unitprice คือราคาขาย",1.0,matchedText="unitprice",confidence=SearchConfidence.EXACT));assertTrue(text.contains("unitprice"));assertFalse(text.contains("หน้า "))}}
