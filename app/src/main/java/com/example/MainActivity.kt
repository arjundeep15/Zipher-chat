package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.ui.AuthViewModel
import com.example.ui.ChatViewModel
import com.example.ui.MainViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatListScreen
import com.example.ui.theme.SecureChatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val db = AppDatabase.getDatabase(this)
        val settings = SettingsRepository(this)
        
        val factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                    return MainViewModel(db, settings) as T
                }
                if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                    return AuthViewModel(db, settings) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
        
        setContent {
            val mainViewModel: MainViewModel = viewModel(factory = factory)
            val isDark by mainViewModel.isDarkMode.collectAsState()
            
            SecureChatTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SecureChatApp(mainViewModel, factory, db)
                }
            }
        }
    }
}

@Composable
fun SecureChatApp(
    mainViewModel: MainViewModel,
    authFactory: ViewModelProvider.Factory,
    db: AppDatabase
) {
    val navController = rememberNavController()
    val currentUser by mainViewModel.currentUser.collectAsState()
    
    // Simple navigation state based on auth
    if (currentUser == null) {
        val authViewModel: AuthViewModel = viewModel(factory = authFactory)
        AuthScreen(authViewModel)
    } else {
        NavHost(navController = navController, startDestination = "chat_list") {
            composable("chat_list") {
                ChatListScreen(
                    viewModel = mainViewModel,
                    onNavigateToChat = { chatId ->
                        navController.navigate("chat/$chatId")
                    }
                )
            }
            composable("chat/{chatId}") { backStackEntry ->
                val chatId = backStackEntry.arguments?.getString("chatId") ?: return@composable
                
                // Use a custom factory for ChatViewModel to pass the chatId
                val chatFactory = remember(chatId) {
                    object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return ChatViewModel(db, chatId) as T
                        }
                    }
                }
                
                val chatViewModel: ChatViewModel = viewModel(factory = chatFactory, key = chatId)
                ChatDetailScreen(
                    viewModel = chatViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
