package com.mira.android.feature.search
import com.mira.android.domain.model.*
data class SearchCandidate(val sourceId:Long,val sourceType:SourceType,val title:String,val snippet:String,val matchedText:String,val documentId:Long?=null)
object SearchRanker { fun rank(query:NormalizedQuery,candidates:List<SearchCandidate>,limit:Int):List<SearchHit>{if(query.text.isBlank())return emptyList();return candidates.mapNotNull{c->
 val matched=SearchNormalizer.normalize(c.matchedText).text;val snippet=SearchNormalizer.normalize(c.snippet).text;val identifiers=(matched+" "+snippet).split(Regex("\\s+")).map{it.trim('(',')',':',',',';')}.filter{it.length in 2..64}.distinct();val d=identifiers.minOfOrNull{Levenshtein.distance(query.text,it)}?:Int.MAX_VALUE
 val confidence=when{matched==query.text||identifiers.any{it==query.text}->SearchConfidence.EXACT;snippet.contains(query.text)||query.tokens.all(snippet::contains)->SearchConfidence.STRONG;d<=1->SearchConfidence.SUGGESTION;else->return@mapNotNull null}
 val score=when(confidence){SearchConfidence.EXACT->1.0;SearchConfidence.STRONG->.8;SearchConfidence.SUGGESTION->.4};SearchHit(c.sourceId,c.sourceType,c.title,c.snippet,score,c.documentId,c.matchedText,confidence)
 }.sortedByDescending{it.score}.take(limit)} }
