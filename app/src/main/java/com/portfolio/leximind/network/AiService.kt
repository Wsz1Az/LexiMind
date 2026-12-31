package com.portfolio.leximind.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AiService {
    @POST("chat/completions")
    suspend fun getWordAnalysis(
        @Header("Authorization") token: String,
        @Body request: AiRequest
    ): AiResponse

    companion object {
        private const val BASE_URL = "https://api.deepseek.com/"

        fun create(): AiService {
            val client = OkHttpClient.Builder().build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AiService::class.java)
        }
    }
}

data class AiRequest(
    val model: String = "deepseek-chat",
    val messages: List<AiMessage>,
    val response_format: AiResponseFormat? = null
)

data class AiResponseFormat(
    val type: String
)

data class AiMessage(
    val role: String,
    val content: String
)

data class AiResponse(
    val choices: List<AiChoice>
)

data class AiChoice(
    val message: AiMessage
)
