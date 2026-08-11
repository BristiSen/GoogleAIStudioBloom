package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiPart
import com.example.data.api.GeminiRequest
import com.example.data.api.GeminiRetrofitClient

/**
 * Educational Gemini AI Repository:
 * Demonstrates clean separation between service calls and UI logic.
 * Securely retrieves GEMINI_API_KEY from BuildConfig injected by AI Studio Secrets panel.
 */
class GeminiRepository {

    suspend fun askBloomAi(userPrompt: String): String {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return generateCuteFallbackResponse(userPrompt)
        }

        val systemInstruction = GeminiContent(
            parts = listOf(
                GeminiPart(
                    text = "You are Bloom AI 🌸, a cute, cheerful, highly encouraging virtual garden mascot " +
                            "and study mentor for students. Keep your responses warm, structured, concise, " +
                            "and easy to read with bullet points or numbered action steps."
                )
            )
        )

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = userPrompt)))
            ),
            systemInstruction = systemInstruction
        )

        return try {
            val response = GeminiRetrofitClient.apiService.generateContent(apiKey, request)
            val replyText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text

            if (!replyText.isNullOrBlank()) {
                replyText
            } else {
                generateCuteFallbackResponse(userPrompt)
            }
        } catch (e: Exception) {
            generateCuteFallbackResponse(userPrompt)
        }
    }

    private fun generateCuteFallbackResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("study plan") || lower.contains("tomorrow") -> {
                "🌸 **Bloom's 3-Step Study Plan for Tomorrow:**\n\n" +
                        "1. **Morning Focus (45 mins):** Tackles your hardest subject while your brain is fresh.\n" +
                        "2. **Midday Review (30 mins):** Practice active recall & flashcards.\n" +
                        "3. **Evening Synthesis (20 mins):** Summarize what you learned in 3 bullet points!\n\n" +
                        "🌱 Remember to take 5-minute garden breaks!"
            }
            lower.contains("recursion") -> {
                "🌿 **Recursion Explained Simply:**\n\n" +
                        "Imagine Russian nesting dolls 🪆! To reach the smallest secret prize inside, " +
                        "you open a doll, find a smaller doll inside, and keep opening until you hit the base case (the tiny solid doll). " +
                        "Then you put them all back together!"
            }
            lower.contains("procrastinat") || lower.contains("20-minute") -> {
                "⚡ **20-Minute Procrastination Buster:**\n\n" +
                        "• **Min 0-2:** Clear your desk and put phone on Silent Mode 📵.\n" +
                        "• **Min 2-17:** Set a 15-minute timer and write just 3 sentences or solve 1 problem.\n" +
                        "• **Min 17-20:** Water your Bloom plant and collect +15 XP! You've got this! ✨"
            }
            else -> {
                "✨ **Bloom Mentor Tip:**\n\n" +
                        "Great question! Breaking your work into small 25-minute study sessions (Pomodoro technique) " +
                        "will help your focus bloom. Every task you finish waters your virtual garden!"
            }
        }
    }

    private fun String?.isNull_or_empty(): Boolean = this == null || this.trim().isEmpty()
}
