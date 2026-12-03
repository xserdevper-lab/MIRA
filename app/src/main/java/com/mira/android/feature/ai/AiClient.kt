package com.mira.android.feature.ai
import com.mira.android.domain.model.SearchHit
sealed interface AiResult{data class Success(val text:String):AiResult;data class Failure(val kind:String):AiResult}
interface AiClient{suspend fun answer(question:String,evidence:List<SearchHit>):AiResult}
