package com.mira.android.feature.pdf
import org.junit.Assert.*
import org.junit.Test
class PdfSectionSegmenterTest {
 @Test fun headings_split_chunks_but_table_rows_stay_together(){
  val pages=listOf(PdfPageText(1,"หัวข้อระบบ\n\nunitprice ราคาขาย\nincome รหัสหมวด\n\nการแก้ปัญหา\n\nตรวจสอบโปรแกรมก่อน"))
  val chunks=PdfSectionSegmenter.segment(pages)
  assertTrue(chunks.size>=2)
  assertTrue(chunks.any{it.displayText.contains("unitprice ราคาขาย\nincome รหัสหมวด")})
 }
}
