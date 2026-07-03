package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel(
    private val appDatabase: AppDatabase,
    private val chatId: String
) : ViewModel() {

    private val _chat = MutableStateFlow<Chat?>(null)
    val chat = _chat.asStateFlow()

    val messages: StateFlow<List<MessageEntity>> = appDatabase.messageDao().getMessagesForChat(chatId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _isDisappearingEnabled = MutableStateFlow(false)
    val isDisappearingEnabled = _isDisappearingEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            appDatabase.chatDao().getChatById(chatId).collect {
                _chat.value = it
            }
        }
    }

    fun sendMessage(text: String, type: String = "text") {
        viewModelScope.launch {
            val msg = MessageEntity(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                senderId = "me",
                text = text,
                type = type,
                timestamp = System.currentTimeMillis(),
                isOutgoing = true,
                status = "sent",
                isDisappearing = _isDisappearingEnabled.value,
                expiresAt = if (_isDisappearingEnabled.value) System.currentTimeMillis() + (60 * 1000) else null // 60s
            )
            appDatabase.messageDao().insertMessage(msg)
            
            // update chat last message
            _chat.value?.let { c ->
                val emojiText = if (type == "text") text else "[$type]"
                appDatabase.chatDao().updateChat(
                    c.copy(lastMessage = emojiText, lastMessageTime = System.currentTimeMillis())
                )
            }
            
            // Simulate receiving a reply if not a group chat
            if (_chat.value?.isGroup == false) {
                simulateReply(text)
            }
        }
    }
    
    private fun simulateReply(original: String) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(1000)
            val msg = MessageEntity(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                senderId = "them",
                text = "E2EE Reply to: $original",
                type = "text",
                timestamp = System.currentTimeMillis(),
                isOutgoing = false,
                status = "delivered",
                isDisappearing = _isDisappearingEnabled.value,
                expiresAt = if (_isDisappearingEnabled.value) System.currentTimeMillis() + (60 * 1000) else null // 60s
            )
            appDatabase.messageDao().insertMessage(msg)
        }
    }

    fun clearHistory() {
        // Just for demo - real app would have delete query
    }
    
    fun blockUser() {
        viewModelScope.launch {
            val msg = MessageEntity(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                senderId = "system",
                text = "You blocked this contact.",
                type = "system",
                timestamp = System.currentTimeMillis(),
                isOutgoing = true,
                status = "read"
            )
            appDatabase.messageDao().insertMessage(msg)
        }
    }
    
    fun reportUser() {
        viewModelScope.launch {
            val msg = MessageEntity(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                senderId = "system",
                text = "Contact reported to SecureChat.",
                type = "system",
                timestamp = System.currentTimeMillis(),
                isOutgoing = true,
                status = "read"
            )
            appDatabase.messageDao().insertMessage(msg)
        }
    }
    
    fun toggleDisappearingMessages() {
        _isDisappearingEnabled.value = !_isDisappearingEnabled.value
        viewModelScope.launch {
            val stateStr = if (_isDisappearingEnabled.value) "enabled" else "disabled"
            val msg = MessageEntity(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                senderId = "system",
                text = "Disappearing messages are $stateStr.",
                type = "system",
                timestamp = System.currentTimeMillis(),
                isOutgoing = true,
                status = "read"
            )
            appDatabase.messageDao().insertMessage(msg)
        }
    }
}
