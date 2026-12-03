package com.mira.android.feature.search
import com.mira.android.domain.model.*
import org.junit.Assert.*
import org.junit.Test
class SearchRankerTest { @Test fun exact_code_ranks_before_fuzzy_and_fuzzy_is_suggestion(){val q=SearchNormalizer.normalize("unitprice");val hits=SearchRanker.rank(q,listOf(SearchCandidate(1,SourceType.KNOWLEDGE_ENTRY,"ราคา","unitpric ราคาขาย","unitpric"),SearchCandidate(2,SourceType.PDF_CHUNK,"ฟิลด์","unitprice ราคาขาย","unitprice")),10);assertEquals("unitprice",hits.first().matchedText);assertEquals(SearchConfidence.EXACT,hits.first().confidence);assertEquals(SearchConfidence.SUGGESTION,hits.last().confidence)} }
