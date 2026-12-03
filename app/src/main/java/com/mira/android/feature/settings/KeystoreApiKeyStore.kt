package com.mira.android.feature.settings
import android.content.Context
import android.security.keystore.*
import android.util.Base64
import java.security.KeyStore
import javax.crypto.*
import javax.crypto.spec.GCMParameterSpec
class KeystoreApiKeyStore(context:Context):ApiKeyStore{private val prefs=context.getSharedPreferences("mira_secure_settings",Context.MODE_PRIVATE);private val alias="mira_api_key_v1";private fun key():javax.crypto.SecretKey{val ks=KeyStore.getInstance("AndroidKeyStore").apply{load(null)};(ks.getKey(alias,null) as? javax.crypto.SecretKey)?.let{return it};return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore").apply{init(KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())}.generateKey()}
 override suspend fun save(value:CharArray){val cipher=Cipher.getInstance("AES/GCM/NoPadding").apply{init(Cipher.ENCRYPT_MODE,key())};val bytes=String(value).toByteArray();val encrypted=cipher.doFinal(bytes);bytes.fill(0);prefs.edit().putString("key",Base64.encodeToString(encrypted,Base64.NO_WRAP)).putString("iv",Base64.encodeToString(cipher.iv,Base64.NO_WRAP)).apply()}
 override suspend fun read():CharArray?{val data=prefs.getString("key",null)?:return null;val iv=prefs.getString("iv",null)?:return null;val cipher=Cipher.getInstance("AES/GCM/NoPadding").apply{init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,Base64.decode(iv,Base64.NO_WRAP)))};return String(cipher.doFinal(Base64.decode(data,Base64.NO_WRAP))).toCharArray()}
 override suspend fun clear(){prefs.edit().remove("key").remove("iv").apply()}}
