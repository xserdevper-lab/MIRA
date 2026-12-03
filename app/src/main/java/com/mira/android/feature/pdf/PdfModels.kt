package com.mira.android.feature.pdf
data class PdfPageText(val pageNumber:Int,val text:String)
enum class PdfWarning { NO_TEXT_LAYER, MALFORMED_OR_PROTECTED, RAW_TEXT_FALLBACK }
data class PdfExtractionResult(val pages:List<PdfPageText>,val warnings:List<PdfWarning>)
data class KnowledgeChunkDraft(val ordinal:Int,val heading:String?,val displayText:String,val normalizedText:String,val pageNumber:Int?)
data class PdfImportDraft(val displayName:String,val fingerprint:String,val chunks:List<KnowledgeChunkDraft>,val warnings:List<PdfWarning>,val importedAt:Long)
