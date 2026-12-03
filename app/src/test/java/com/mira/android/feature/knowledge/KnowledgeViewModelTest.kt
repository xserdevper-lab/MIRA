package com.mira.android.feature.knowledge
import org.junit.Assert.*
import org.junit.Test
class KnowledgeViewModelTest{@Test fun missing_program_and_table_are_explicit(){val state=KnowledgeEntryEditorState(code="unitprice",meaning="ราคาขาย");assertEquals("ยังไม่ได้ระบุ",state.programDisplay);assertEquals("ยังไม่ได้ระบุ",state.tableDisplay)}}
