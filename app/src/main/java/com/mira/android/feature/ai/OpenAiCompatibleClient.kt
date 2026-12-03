package com.mira.android.feature.ai
import com.mira.android.domain.model.SearchHit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
class OpenAiCompatibleClient(private val apiKey:suspend ()->CharArray?,private val baseUrl:String="https://api.openai.com/v1",private val model:String="gpt-6.2-mini"):AiClient{
 private val client=OkHttpClient.Builder().callTimeout(30,TimeUnit.SECONDS).build()
 init{require(baseUrl.startsWith("https://"))}
 override suspend fun answer(question:String,evidence:List<SearchHit>):AiResult=withContext(Dispatchers.IO){val key=apiKey()?:return@withContext AiResult.Failure("NOT_CONFIGURED");try{val json=JSONObject().put("model",model).put("input",AiPromptBuilder.build(question,evidence));val request=Request.Builder().url("${baseUrl.trimEnd('/')}/responses").header("Authorization","Bearer ${String(key)}").post(json.toString().toRequestBody("application/json".toMediaType())).build();client.newCall(request).execute().use{r->when{r.code==401->AiResult.Failure("UNAUTHORIZED");r.code==429->AiResult.Failure("RATE_LIMIT");!r.isSuccessful->AiResult.Failure("HTTP_${r.code}");else->{val body=JSONObject(r.body?.string().orEmpty());AiResult.Success(body.optString("output_text","ไม่พบข้อมูล"))}}}}catch(_:Exception){AiResult.Failure("OFFLINE")}finally{key.fill('\u0000')}}
}
