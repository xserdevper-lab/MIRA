package com.mira.android.feature.pdf
object PdfSectionSegmenter {
 fun segment(pages:List<PdfPageText>):List<KnowledgeChunkDraft>{val out=mutableListOf<KnowledgeChunkDraft>();var ordinal=0
  pages.forEach{page->val blocks=page.text.replace("\r","").split(Regex("\n\\s*\n+")).map{it.trim()}.filter{it.isNotBlank()};blocks.chunked(3).forEach{group->val text=group.joinToString("\n\n");val first=text.lineSequence().firstOrNull();val heading=first?.takeIf{it.length in 3..80&&!it.contains(Regex("[.!?]$"))};out+=KnowledgeChunkDraft(ordinal++,heading,text,normalize(text),page.pageNumber)}}
  return out
 }
 private fun normalize(s:String)=s.lowercase().replace(Regex("\\s+")," ").trim()
}
