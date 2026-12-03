package com.mira.android.domain.model

enum class MessageRole { USER, ASSISTANT }
data class ChatMessage(val id: Long = 0, val role: MessageRole, val text: String, val createdAt: Long)
