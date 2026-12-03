package com.mira.android.feature.backup
import java.io.InputStream
import java.security.MessageDigest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
object BackupCodec{private val json=Json{ignoreUnknownKeys=true;encodeDefaults=true};fun encode(envelope:BackupEnvelope):String{val payload=json.encodeToString(envelope.payload);val checksum=sha(payload);return json.encodeToString(envelope.copy(checksum=checksum))};fun decode(input:InputStream):BackupEnvelope{val value=try{json.decodeFromString<BackupEnvelope>(input.bufferedReader().use{it.readText()})}catch(e:Exception){throw InvalidBackup("ไฟล์สำรองไม่ถูกต้อง")};if(value.version!=1)throw InvalidBackup("ไม่รองรับไฟล์สำรองรุ่น ${value.version}");if(value.checksum!=sha(json.encodeToString(value.payload)))throw InvalidBackup("checksum ไม่ตรง");return value};private fun sha(text:String)=MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString(""){"%02x".format(it)}}
