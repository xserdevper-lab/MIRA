package com.mira.android

import android.content.Context
import com.mira.android.data.local.MiraDatabase
import com.mira.android.data.notes.RoomNoteRepository
import com.mira.android.data.knowledge.RoomKnowledgeRepository
import com.mira.android.data.search.RoomSearchRepository
import com.mira.android.data.chat.RoomChatHistoryRepository
import com.mira.android.feature.chat.ChatOrchestrator
import com.mira.android.feature.settings.KeystoreApiKeyStore
import com.mira.android.feature.settings.SettingsRepository
import com.mira.android.feature.ai.OpenAiCompatibleClient
import com.mira.android.feature.backup.BackupRepository

class AppContainer(context: Context) {
    val applicationContext: Context = context.applicationContext
    val database: MiraDatabase by lazy { MiraDatabase.create(applicationContext) }
    val noteRepository by lazy { RoomNoteRepository(database.noteDao()) }
    val knowledgeRepository by lazy { RoomKnowledgeRepository(database) }
    val searchRepository by lazy { RoomSearchRepository(database.searchDao()) }
    val chatHistoryRepository by lazy { RoomChatHistoryRepository(database.chatMessageDao()) }
    val settingsRepository by lazy { SettingsRepository(applicationContext, KeystoreApiKeyStore(applicationContext)) }
    val aiClient by lazy { OpenAiCompatibleClient(apiKey = { settingsRepository.keyStore.read() }) }
    val chatOrchestrator by lazy { ChatOrchestrator(searchRepository, noteRepository, chatHistoryRepository, aiClient) { settingsRepository.aiEnabled() } }
    val backupRepository by lazy { BackupRepository(database) }
}

