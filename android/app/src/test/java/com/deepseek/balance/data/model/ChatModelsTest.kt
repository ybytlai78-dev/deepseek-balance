package com.deepseek.balance.data.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * 聊天省费逻辑单元测试
 */
class ChatModelsTest {

  /**
   * 写入调试验证日志
   */
  private fun logVerify(test: String, passed: Boolean, data: Map<String, Any> = emptyMap()) {
    // #region agent log
    val logFile = File(System.getProperty("user.dir"))
      .resolve("../../debug-b33c3f.log")
      .canonicalFile
    val payload = buildString {
      append("{\"sessionId\":\"b33c3f\",\"hypothesisId\":\"verify\",\"location\":\"ChatModelsTest\",")
      append("\"message\":\"")
      append(test)
      append("\",\"data\":{")
      append("\"passed\":")
      append(passed)
      data.forEach { (k, v) ->
        append(",\"")
        append(k)
        append("\":")
        append(if (v is String) "\"$v\"" else v)
      }
      append("},\"timestamp\":")
      append(System.currentTimeMillis())
      append("}")
    }
    logFile.appendText("$payload\n")
    // #endregion
  }

  @Test
  fun trimHistoryForApi_keepsLast12Messages() {
    val history = (1..20).flatMap { round ->
      listOf(
        ChatUiMessage("u$round", ChatRole.USER, "user-$round"),
        ChatUiMessage("a$round", ChatRole.ASSISTANT, "assistant-$round"),
      )
    }
    val trimmed = trimHistoryForApi(history)
    assertEquals(12, trimmed.size)
    assertEquals("user-15", trimmed.first().text)
    assertEquals("assistant-20", trimmed.last().text)
    logVerify("trimHistoryForApi_keepsLast12", true, mapOf("size" to trimmed.size))
  }

  @Test
  fun trimHistoryForApi_filtersLoadingMessages() {
    val history = listOf(
      ChatUiMessage("1", ChatRole.USER, "hi"),
      ChatUiMessage("2", ChatRole.ASSISTANT, "", isLoading = true),
    )
    val trimmed = trimHistoryForApi(history)
    assertEquals(1, trimmed.size)
    logVerify("trimHistoryForApi_filtersLoading", true, mapOf("size" to trimmed.size))
  }

  @Test
  fun buildApiMessages_truncatesLongHistory() {
    val history = (1..10).flatMap { round ->
      listOf(
        ChatUiMessage("u$round", ChatRole.USER, "q$round"),
        ChatUiMessage("a$round", ChatRole.ASSISTANT, "a$round"),
      )
    } + ChatUiMessage("new", ChatRole.USER, "latest")
    val apiMessages = buildApiMessages(history)
    assertEquals(12, apiMessages.size)
    assertEquals("a5", apiMessages.first().content)
    assertEquals("latest", apiMessages.last().content)
    logVerify("buildApiMessages_truncates", true, mapOf("apiCount" to apiMessages.size))
  }
}
