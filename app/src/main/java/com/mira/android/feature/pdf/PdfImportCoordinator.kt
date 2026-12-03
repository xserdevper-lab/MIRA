package com.mira.android.feature.pdf
import android.content.ContentResolver
import android.net.Uri
import java.io.ByteArrayInputStream
import java.io.InputStream
import android.provider.OpenableColumns
class PdfTooLarge:Exception("ไฟล์ PDF ใหญ่เกิน 25 MB")
fun readPdfBytesBounded(input:InputStream,maxBytes:Int=25*1024*1024):ByteArray{val out=java.io.ByteArrayOutputStream();val buffer=ByteArray(8192);var total=0;input.use{while(true){val n=it.read(buffer);if(n<0)break;total+=n;if(total>maxBytes)throw PdfTooLarge();out.write(buffer,0,n)}};return out.toByteArray()}
class PdfImportCoordinator(private val resolver:ContentResolver,private val extractor:PdfTextExtractor){suspend fun prepare(uri:Uri):PdfImportDraft{
 val metadata=resolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE),null,null,null)?.use{c->if(c.moveToFirst())Pair(c.getString(0),if(c.isNull(1))null else c.getLong(1))else null};if((metadata?.second?:0)>25L*1024*1024)throw PdfTooLarge();val bytes=resolver.openInputStream(uri)?.let{readPdfBytesBounded(it)}?:error("เปิดไฟล์ไม่ได้");val name=metadata?.first?:"document.pdf";val extracted=extractor.extract(ByteArrayInputStream(bytes),name);val chunks=PdfSectionSegmenter.segment(extracted.pages);val warnings=extracted.warnings+(if(chunks.isEmpty()&&extracted.pages.any{it.text.isNotBlank()})listOf(PdfWarning.RAW_TEXT_FALLBACK)else emptyList());return PdfImportDraft(name,PdfFingerprint.sha256(ByteArrayInputStream(bytes)),chunks,warnings,System.currentTimeMillis())
}}
