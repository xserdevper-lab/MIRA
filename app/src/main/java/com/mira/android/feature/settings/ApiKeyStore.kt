package com.mira.android.feature.settings
interface ApiKeyStore{suspend fun save(value:CharArray);suspend fun read():CharArray?;suspend fun clear()}
