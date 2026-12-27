package com.fernando.grokhelper.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernando.grokhelper.model.ChatMessage
import com.fernando.grokhelper.repository.GrokRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    val conversation: StateFlow<List<ChatMessage>> = GrokRepository.history

    private val repository = GrokRepository

    private val _response = MutableStateFlow("Ask something...")
    val response: StateFlow<String> = _response

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    val history = repository.history

    init {
        // Load previous conversations from DB (if any)
        viewModelScope.launch {
            repository.loadHistoryFromDb()
        }
    }

    fun askGrok(question: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // NOW uses repository (which also saves to history)
                val answer = repository.askGrok(question)
                _response.value = answer
            } catch (e: Exception) {
                _response.value = "Error: ${e.message ?: "unknown error"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteMessage(message: ChatMessage) {
        viewModelScope.launch {
            repository.deleteMessage(message)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
