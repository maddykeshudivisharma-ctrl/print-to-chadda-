package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.ChatMessage
import com.example.data.ChatRole
import com.example.data.PlaceholderAiRepository
import com.example.model.ShopInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ChaddaAiUiState(
    val messages: List<ChatMessage> = listOf(welcomeMessage()),
    val inputText: String = "",
    val isSending: Boolean = false,
    val isPlaceholderMode: Boolean = true,
    val errorMessage: String? = null
) {
    companion object {
        fun welcomeMessage() = ChatMessage(
            id = "welcome",
            role = ChatRole.ASSISTANT,
            text = "Namaste! Main Chadda AI hoon — ${ShopInfo.BUSINESS_NAME} ka assistant.\n\nPhotostat, document printing, PVC ID cards, passport photos, photo frames, lamination ya binding ke rates aur details seedha poochiye!",
            isPlaceholder = true
        )
    }
}

class ChaddaAiViewModel(
    private val aiRepository: AiRepository = PlaceholderAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ChaddaAiUiState(isPlaceholderMode = aiRepository.isUsingPlaceholder)
    )
    val uiState: StateFlow<ChaddaAiUiState> = _uiState.asStateFlow()

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text, errorMessage = null) }
    }

    fun sendMessage(overrideText: String? = null) {
        val textToSend = (overrideText ?: _uiState.value.inputText).trim()
        if (textToSend.isEmpty() || _uiState.value.isSending) return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.USER,
            text = textToSend
        )
        val historySnapshot = _uiState.value.messages + userMsg

        _uiState.update {
            it.copy(
                messages = historySnapshot,
                inputText = if (overrideText == null) "" else it.inputText,
                isSending = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            runCatching {
                aiRepository.sendMessage(historySnapshot, textToSend)
            }.onSuccess { reply ->
                val aiMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = ChatRole.ASSISTANT,
                    text = reply.text,
                    isPlaceholder = reply.isPlaceholder
                )
                _uiState.update {
                    it.copy(
                        messages = it.messages + aiMsg,
                        isSending = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSending = false,
                        errorMessage = err.localizedMessage ?: "Unable to respond right now."
                    )
                }
            }
        }
    }

    fun clearChat() {
        _uiState.update {
            ChaddaAiUiState(isPlaceholderMode = aiRepository.isUsingPlaceholder)
        }
    }
}
