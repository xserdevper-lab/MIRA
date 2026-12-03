package com.mira.android.data.search
import com.mira.android.data.local.dao.SearchDao
import com.mira.android.domain.model.*
import com.mira.android.domain.repository.SearchRepository
import com.mira.android.feature.search.*
class RoomSearchRepository(private val dao:SearchDao):SearchRepository { override suspend fun search(query:String,limit:Int):List<SearchHit>{val q=SearchNormalizer.normalize(query);if(q.text.isBlank())return emptyList();val rows=(dao.likeCandidates("%${q.text.replace("%","")}%",100)+dao.boundedCandidates(200)).distinctBy{it.sourceType to it.id};val candidates=rows.map{SearchCandidate(it.id,SourceType.valueOf(it.sourceType),it.title,it.snippet,it.matchedText,it.documentId)};return SearchRanker.rank(q,candidates,limit)} }
