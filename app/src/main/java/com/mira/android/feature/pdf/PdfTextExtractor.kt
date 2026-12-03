package com.mira.android.feature.pdf
import java.io.InputStream
interface PdfTextExtractor { suspend fun extract(input:InputStream,displayName:String):PdfExtractionResult }
