package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(
    private val appDatabase: AppDatabase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val chats: StateFlow<List<Chat>> = appDatabase.chatDao().getAllChats()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            settingsRepository.isDarkMode.collect { _isDarkMode.value = it }
        }
        viewModelScope.launch {
            settingsRepository.currentUserId.collect { id ->
                if (id != null) {
                    _currentUser.value = appDatabase.userDao().getUser(id)
                } else {
                    _currentUser.value = null
                }
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDarkMode(enabled)
        }
    }

    fun logout() {
        viewModelScope.launch {
            settingsRepository.setLoggedInUser(null)
        }
    }

    fun createDummyChat(name: String) {
        viewModelScope.launch {
            val chat = Chat(
                id = UUID.randomUUID().toString(),
                name = name,
                isGroup = false,
                lastMessageTime = System.currentTimeMillis()
            )
            appDatabase.chatDao().insertChat(chat)
        }
    }

    fun createDummyGroupChat(name: String) {
        viewModelScope.launch {
            val chat = Chat(
                id = UUID.randomUUID().toString(),
                name = name,
                isGroup = true,
                lastMessageTime = System.currentTimeMillis()
            )
            appDatabase.chatDao().insertChat(chat)
        }
    }
}
