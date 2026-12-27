package com.fernando.grokhelper.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,   // simple unique id
    val conversationId: Long,
    val question: String,
    val answer: String,
    val timestamp: Long = System.currentTimeMillis()
    ) {

    fun getFormattedTimestamp(): String {
        val formatter =
            java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
        return formatter.format(timestamp)
    }
}
