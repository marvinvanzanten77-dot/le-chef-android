package com.lechef.app.data.remote

import com.google.gson.annotations.SerializedName

data class OpenAIRequest(
    val model: String = "gpt-3.5-turbo",
    val messages: List<Message>,
    val temperature: Double = 0.8,
    @SerializedName("max_tokens")
    val maxTokens: Int = 2000
)

data class Message(
    val role: String,
    val content: String
)

data class OpenAIResponse(
    val id: String,
    val choices: List<Choice>
)

data class Choice(
    val message: Message,
    @SerializedName("finish_reason")
    val finishReason: String
)
