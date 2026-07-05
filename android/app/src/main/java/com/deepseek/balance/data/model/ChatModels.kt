package com.deepseek.balance.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

/** 聊天消息角色 */
enum class ChatRole {
  USER,
  ASSISTANT,
}

/**
 * UI 层聊天消息
 * @param id 唯一标识
 * @param role 角色
 * @param text 文本内容
 * @param isLoading 是否正在等待回复
 */
data class ChatUiMessage(
  val id: String,
  val role: ChatRole,
  val text: String,
  val isLoading: Boolean = false,
)

/** 聊天 API 请求体 */
@Serializable
data class ChatCompletionRequest(
  val model: String = CHAT_MODEL,
  val messages: List<ChatApiMessage>,
  val stream: Boolean = false,
)

/** 聊天 API 消息 */
@Serializable
data class ChatApiMessage(
  val role: String,
  val content: String,
)

/** 聊天 API 响应 */
@Serializable
data class ChatCompletionResponse(
  val choices: List<ChatChoice> = emptyList(),
  val error: ChatApiError? = null,
)

/** 聊天选项 */
@Serializable
data class ChatChoice(
  val message: ChatResponseMessage? = null,
)

/** 回复消息 */
@Serializable
data class ChatResponseMessage(
  val role: String? = null,
  val content: String? = null,
)

/** API 错误信息 */
@Serializable
data class ChatApiError(
  val message: String? = null,
  @SerialName("type") val type: String? = null,
)

/** DeepSeek 付费聊天模型 */
const val CHAT_MODEL = "deepseek-chat"

/** 默认向 API 发送的最大历史轮数（1 轮 = 1 user + 1 assistant） */
const val DEFAULT_MAX_HISTORY_ROUNDS = 6

/**
 * 裁剪 API 请求用的对话历史
 * @param history UI 消息历史
 * @param maxRounds 最大轮数，默认 [DEFAULT_MAX_HISTORY_ROUNDS]
 */
fun trimHistoryForApi(
  history: List<ChatUiMessage>,
  maxRounds: Int = DEFAULT_MAX_HISTORY_ROUNDS,
): List<ChatUiMessage> {
  val filtered = history.filter { !it.isLoading }
  val maxMessages = maxRounds * 2
  return if (filtered.size <= maxMessages) filtered else filtered.takeLast(maxMessages)
}

/**
 * 构建 API 消息列表（自动裁剪历史）
 * @param history UI 消息历史（不含 loading 占位）
 * @param maxRounds 最大历史轮数
 */
fun buildApiMessages(
  history: List<ChatUiMessage>,
  maxRounds: Int = DEFAULT_MAX_HISTORY_ROUNDS,
): List<ChatApiMessage> {
  val trimmed = trimHistoryForApi(history, maxRounds)

  return trimmed.map { msg ->
    ChatApiMessage(
      role = when (msg.role) {
        ChatRole.USER -> "user"
        ChatRole.ASSISTANT -> "assistant"
      },
      content = msg.text,
    )
  }
}
