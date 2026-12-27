package com.fernando.grokhelper.repository

import com.fernando.grokhelper.data.local.GrokDatabase
import com.fernando.grokhelper.model.ChatMessage
import com.fernando.grokhelper.network.GrokClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

object GrokRepository {

    // 1) DAO from our Room database
    private val chatDao = GrokDatabase.getInstance().chatMessageDao()

    suspend fun loadHistoryFromDb() {
        val messages = withContext(Dispatchers.IO) {
            chatDao.getAllMessages()
        }
        _history.value = messages
    }

    // In-memory history (Phase 1)
    private val _history = MutableStateFlow<List<ChatMessage>>(emptyList())
    val history: StateFlow<List<ChatMessage>> = _history

    /**
     * Asks Grok and also appends the result to the history list.
     */
    suspend fun askGrok(question: String): String {
        val answer = GrokClient.ask(question)

        val newEntry = ChatMessage(
            question = question,
            answer = answer,
            timestamp = System.currentTimeMillis(),
            conversationId = 0L  // single conversation for now
        )

        // 1) insert into DB
        withContext(Dispatchers.IO) {
            chatDao.insert(newEntry)
        }

        // 2) reload history from DB so StateFlow is up-to-date
        loadHistoryFromDb()

        return answer
    }

    suspend fun deleteMessage(message: ChatMessage) {
        withContext(Dispatchers.IO) {
            chatDao.delete(message)
        }
        loadHistoryFromDb()
    }
    /**
     * Optional helper: clear all history everywhere.
     */
    suspend fun clearHistory() {
        withContext(Dispatchers.IO) {
            chatDao.clearAll()
        }
        _history.value = emptyList()
    }
}