package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AuthViewModel(
    private val appDatabase: AppDatabase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun login(username: String, pass: String) {
        viewModelScope.launch {
            val user = appDatabase.userDao().login(username, pass)
            if (user != null) {
                settingsRepository.setLoggedInUser(user.id)
                _error.value = null
            } else {
                _error.value = "Invalid credentials. Try registering."
            }
        }
    }

    fun register(username: String, pass: String) {
        viewModelScope.launch {
            try {
                val user = User(id = UUID.randomUUID().toString(), username = username, email = "$username@example.com", passwordHash = pass)
                appDatabase.userDao().register(user)
                settingsRepository.setLoggedInUser(user.id)
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Username taken or error"
            }
        }
    }
}
