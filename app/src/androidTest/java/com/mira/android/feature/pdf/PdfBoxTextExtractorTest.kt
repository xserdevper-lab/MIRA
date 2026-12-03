package com.mira.android.feature.pdf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
class PdfBoxTextExtractorTest {
 @Test fun malformed_pdf_returns_warning_instead_of_crashing()=runTest{
  val result=PdfBoxTextExtractor().extract("not a pdf".byteInputStream(),"broken.pdf")
  assertTrue(result.warnings.contains(PdfWarning.MALFORMED_OR_PROTECTED))
 }
}
