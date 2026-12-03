package com.mira.android.feature.pdf
import android.content.ContentResolver
import android.net.Uri
import java.io.ByteArrayInputStream
class PdfImportCoordinator(private val resolver:ContentResolver,private val extractor:PdfTextExtractor){suspend fun prepare(uri:Uri):PdfImportDraft{
 val bytes=resolver.openInputStream(uri)?.use{it.readBytes()}?:error("เปิดไฟล์ไม่ได้");val name=uri.lastPathSegment?.substringAfterLast('/')?:"document.pdf";val extracted=extractor.extract(ByteArrayInputStream(bytes),name);val chunks=PdfSectionSegmenter.segment(extracted.pages);val warnings=extracted.warnings+(if(chunks.isEmpty()&&extracted.pages.any{it.text.isNotBlank()})listOf(PdfWarning.RAW_TEXT_FALLBACK)else emptyList());return PdfImportDraft(name,PdfFingerprint.sha256(ByteArrayInputStream(bytes)),chunks,warnings,System.currentTimeMillis())
}}
