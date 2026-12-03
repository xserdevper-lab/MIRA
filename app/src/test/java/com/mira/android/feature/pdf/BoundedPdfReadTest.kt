package com.mira.android.feature.pdf
import org.junit.Assert.assertThrows
import org.junit.Test
class BoundedPdfReadTest{@Test fun rejects_input_over_limit(){assertThrows(PdfTooLarge::class.java){readPdfBytesBounded(ByteArray(11).inputStream(),10)}}}
