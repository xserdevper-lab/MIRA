package com.mira.android.feature.ai
import com.mira.android.domain.model.SearchHit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import kotlinx.serialization.json.*
import java.util.concurrent.TimeUnit
class OpenAiCompatibleClient(private val apiKey:suspend ()->CharArray?,private val baseUrl:String="https://api.openai.com/v1",private val model:String="gpt-6.2"):AiClient{
 private val client=OkHttpClient.Builder().callTimeout(30,TimeUnit.SECONDS).build()
 init{require(baseUrl.startsWith("https://"))}
 override suspend fun answer(question:String,evidence:List<SearchHit>):AiResult=withContext(Dispatchers.IO){var key:CharArray?=null;try{key=apiKey()?:return@withContext AiResult.Failure("NOT_CONFIGURED");val json=JSONObject().put("model",model).put("input",AiPromptBuilder.build(question,evidence));val request=Request.Builder().url("${baseUrl.trimEnd('/')}/responses").header("Authorization","Bearer ${String(key)}").post(json.toString().toRequestBody("application/json".toMediaType())).build();client.newCall(request).execute().use{r->when{r.code==401->AiResult.Failure("UNAUTHORIZED");r.code==429->AiResult.Failure("RATE_LIMIT");!r.isSuccessful->AiResult.Failure("HTTP_${r.code}");else->{val text=parseOutputText(r.body.string());if(text.isBlank())AiResult.Failure("EMPTY_RESPONSE")else AiResult.Success(text)}}}}catch(_:Exception){AiResult.Failure("OFFLINE")}finally{key?.fill('\u0000')}}
 companion object { fun parseOutputText(body:String):String { val root=Json.parseToJsonElement(body).jsonObject;return root["output"]?.jsonArray?.asSequence()?.flatMap{it.jsonObject["content"]?.jsonArray?.asSequence()?:emptySequence()}?.mapNotNull{it.jsonObject["text"]?.jsonPrimitive?.contentOrNull}?.joinToString("\n")?.trim().orEmpty() } }
}
