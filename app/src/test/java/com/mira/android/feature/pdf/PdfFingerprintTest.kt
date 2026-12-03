package com.mira.android.feature.pdf
import org.junit.Assert.*
import org.junit.Test
class PdfFingerprintTest {
 @Test fun sha256_depends_on_bytes_not_filename(){
  assertEquals(PdfFingerprint.sha256("same".byteInputStream()),PdfFingerprint.sha256("same".byteInputStream()))
  assertNotEquals(PdfFingerprint.sha256("same".byteInputStream()),PdfFingerprint.sha256("different".byteInputStream()))
 }
}
