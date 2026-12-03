package com.mira.android.feature.settings
import android.content.Context
class SettingsRepository(context:Context,val keyStore:ApiKeyStore){private val prefs=context.getSharedPreferences("mira_settings",Context.MODE_PRIVATE);fun aiEnabled()=prefs.getBoolean("ai_enabled",false);fun setAiEnabled(value:Boolean){prefs.edit().putBoolean("ai_enabled",value).apply()}}
