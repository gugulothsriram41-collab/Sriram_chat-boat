package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.model.ChatMessage
import com.example.model.SampleMessages
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/** Immutable UI state for the single-screen Mini Chat experience. */
data class ChatUiState(
    val messages: List<ChatMessage> = SampleMessages.initial,
    val draftText: String = "",
    val isDarkTheme: Boolean = false,
    val scrollSignal: Int = 0,
) {
    val canSend: Boolean
        get() = draftText.isNotBlank()
}

/**
 * Holds in-memory chat state using only predefined offline sample data.
 * No database, network, or external API dependencies are used.
 */
class ChatViewModel(
    initialDarkTheme: Boolean = false,
) : ViewModel() {

    private val timeFormatter = SimpleDateFormat("hh:mm a", Locale.getDefault())

    private val _uiState = MutableStateFlow(
        ChatUiState(isDarkTheme = initialDarkTheme)
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onDraftChanged(newText: String) {
        _uiState.update { state ->
            state.copy(draftText = newText)
        }
    }

    /**
     * Appends a trimmed right-aligned message if the draft is non-empty and not only spaces.
     * Increments [ChatUiState.scrollSignal] so the UI smoothly scrolls to the newest message.
     */
    fun sendMessage() {
        val currentDraft = _uiState.value.draftText
        val trimmed = currentDraft.trim()
        if (trimmed.isEmpty()) return

        val newMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = "Me",
            englishText = trimmed,
            teluguText = null,
            isFromMe = true,
            timestamp = formatCurrentTime(),
            isTranslated = false,
        )

        _uiState.update { state ->
            state.copy(
                messages = state.messages + newMessage,
                draftText = "",
                scrollSignal = state.scrollSignal + 1,
            )
        }
    }

    /**
     * Toggles a message between its English text and its predefined Telugu translation.
     */
    fun toggleTranslation(messageId: String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { message ->
                    if (message.id == messageId && message.hasTranslation) {
                        message.copy(isTranslated = !message.isTranslated)
                    } else {
                        message
                    }
                }
            )
        }
    }

    fun toggleDarkTheme() {
        _uiState.update { state ->
            state.copy(isDarkTheme = !state.isDarkTheme)
        }
    }

    private fun formatCurrentTime(): String = timeFormatter.format(Date())
}
