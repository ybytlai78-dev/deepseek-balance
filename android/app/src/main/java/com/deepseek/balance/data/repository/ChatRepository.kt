package com.deepseek.balance.data.repository

import com.deepseek.balance.data.local.SecureStorage
import com.deepseek.balance.data.model.ChatApiMessage
import com.deepseek.balance.data.model.ChatCompletionRequest
import com.deepseek.balance.data.model.ChatCompletionResponse
import com.deepseek.balance.data.model.CHAT_MODEL
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * DeepSeek 聊天 API 仓库
 */
@Singleton
class ChatRepository @Inject constructor(
  private val secureStorage: SecureStorage,
  @Named("chat") private val chatClient: OkHttpClient,
  private val json: Json,
) {
  /**
   * 是否已配置 API Key
   */
  fun hasApiKey(): Boolean = secureStorage.hasApiKey()

  /**
   * 发送聊天请求
   * @param messages 完整对话历史
   * @return 助手回复文本
   */
  suspend fun sendChat(messages: List<ChatApiMessage>): String {
    val apiKey = secureStorage.loadApiKey()
    if (apiKey.isBlank()) {
      throw IllegalStateException("请先在设置页设置 API Key")
    }

    val requestBody = ChatCompletionRequest(
      model = CHAT_MODEL,
      messages = messages,
    )
    val bodyJson = json.encodeToString(ChatCompletionRequest.serializer(), requestBody)
    val httpBody = bodyJson.toRequestBody(JSON_MEDIA_TYPE)

    val request = Request.Builder()
      .url(CHAT_COMPLETIONS_URL)
      .addHeader("Authorization", "Bearer $apiKey")
      .addHeader("Content-Type", "application/json")
      .post(httpBody)
      .build()

    chatClient.newCall(request).execute().use { response ->
      val responseText = response.body?.string().orEmpty()
      if (!response.isSuccessful) {
        val apiError = runCatching {
          json.decodeFromString(ChatCompletionResponse.serializer(), responseText).error?.message
        }.getOrNull()
        throw IOException(apiError ?: "API 错误：HTTP ${response.code}")
      }

      val parsed = json.decodeFromString(ChatCompletionResponse.serializer(), responseText)
      return parsed.choices.firstOrNull()?.message?.content?.trim()
        ?: throw IOException("模型未返回有效内容")
    }
  }

  private companion object {
    const val CHAT_COMPLETIONS_URL = "https://api.deepseek.com/chat/completions"
    val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
  }
}
