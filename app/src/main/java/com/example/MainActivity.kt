package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ChatViewModel
import com.example.ui.components.ChatScreen
import com.example.ui.theme.MiniChatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val systemDark = isSystemInDarkTheme()
            val chatViewModel: ChatViewModel = viewModel {
                ChatViewModel(initialDarkTheme = systemDark)
            }
            // Sync status bar and navigation bar icon contrast whenever theme toggles
            val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isDarkTheme) {
                val barStyle = if (uiState.isDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }

            MiniChatTheme(darkTheme = uiState.isDarkTheme) {
                ChatScreen(
                    uiState = uiState,
                    onDraftChanged = chatViewModel::onDraftChanged,
                    onSendMessage = chatViewModel::sendMessage,
                    onToggleTranslation = chatViewModel::toggleTranslation,
                    onToggleTheme = chatViewModel::toggleDarkTheme,
                )
            }
        }
    }
}
