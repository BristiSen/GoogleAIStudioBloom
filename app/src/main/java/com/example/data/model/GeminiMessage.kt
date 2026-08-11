package com.example.data.model

data class GeminiMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender = MessageSender.USER,
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

enum class MessageSender {
    USER, BLOOM_AI
}
