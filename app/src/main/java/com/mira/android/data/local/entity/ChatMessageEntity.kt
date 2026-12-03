package com.mira.android.data.local.entity
import androidx.room.*
@Entity(tableName = "chat_messages")
data class ChatMessageEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val role: String, val text: String, val createdAt: Long)
