package com.fernando.grokhelper.ui.chat

data class ChatBubble(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long
)
