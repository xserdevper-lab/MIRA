package com.mira.android

import android.content.Context
import com.mira.android.data.local.MiraDatabase
import com.mira.android.data.notes.RoomNoteRepository
import com.mira.android.data.knowledge.RoomKnowledgeRepository
import com.mira.android.data.search.RoomSearchRepository
import com.mira.android.data.chat.RoomChatHistoryRepository
import com.mira.android.feature.chat.ChatOrchestrator

class AppContainer(context: Context) {
    val applicationContext: Context = context.applicationContext
    val database: MiraDatabase by lazy { MiraDatabase.create(applicationContext) }
    val noteRepository by lazy { RoomNoteRepository(database.noteDao()) }
    val knowledgeRepository by lazy { RoomKnowledgeRepository(database) }
    val searchRepository by lazy { RoomSearchRepository(database.searchDao()) }
    val chatHistoryRepository by lazy { RoomChatHistoryRepository(database.chatMessageDao()) }
    val chatOrchestrator by lazy { ChatOrchestrator(searchRepository, noteRepository, chatHistoryRepository) }
}

