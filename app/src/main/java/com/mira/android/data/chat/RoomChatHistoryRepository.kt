package com.mira.android.data.chat
import com.mira.android.data.local.dao.ChatMessageDao
import com.mira.android.data.local.entity.ChatMessageEntity
import com.mira.android.domain.model.*
import com.mira.android.domain.repository.ChatHistoryRepository
import kotlinx.coroutines.flow.map
class RoomChatHistoryRepository(private val dao:ChatMessageDao):ChatHistoryRepository{
 override fun observeMessages()=dao.observeAll().map{list->list.map{ChatMessage(it.id,MessageRole.valueOf(it.role),it.text,it.createdAt)}}
 override suspend fun append(message:ChatMessage)=dao.insert(ChatMessageEntity(message.id,message.role.name,message.text,message.createdAt))
 override suspend fun clear()=dao.clear()
}
