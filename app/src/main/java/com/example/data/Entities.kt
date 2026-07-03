package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val username: String,
    val email: String,
    val passwordHash: String // Storing plain/hashed password locally for prototype
)

@Entity(tableName = "chats")
data class Chat(
    @PrimaryKey val id: String,
    val name: String,
    val isGroup: Boolean,
    val avatarUrl: String? = null,
    val lastMessage: String? = null,
    val lastMessageTime: Long = 0,
    val unreadCount: Int = 0
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val text: String,
    val type: String, // "text", "image", "location", "document", "poll", "voice"
    val timestamp: Long,
    val isOutgoing: Boolean,
    val status: String, // "sending", "sent", "delivered", "read"
    val isDisappearing: Boolean = false,
    val expiresAt: Long? = null,
    val mediaUri: String? = null
)
