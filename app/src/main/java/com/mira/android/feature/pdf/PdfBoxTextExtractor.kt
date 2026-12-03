package com.mira.android.feature.pdf
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
class PdfBoxTextExtractor:PdfTextExtractor { override suspend fun extract(input:InputStream,displayName:String)=withContext(Dispatchers.IO){
 try{input.use{stream->PDDocument.load(stream).use{doc->val stripper=PDFTextStripper();val pages=(1..doc.numberOfPages).map{p->stripper.startPage=p;stripper.endPage=p;PdfPageText(p,stripper.getText(doc).trim())};val warnings=if(pages.all{it.text.isBlank()})listOf(PdfWarning.NO_TEXT_LAYER)else emptyList();PdfExtractionResult(pages,warnings)}}}catch(_:Exception){PdfExtractionResult(emptyList(),listOf(PdfWarning.MALFORMED_OR_PROTECTED))}
 } }
