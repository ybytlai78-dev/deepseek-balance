package com.deepseek.balance.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepseek.balance.data.model.ChatRole
import com.deepseek.balance.data.model.ChatUiMessage
import com.deepseek.balance.data.model.buildApiMessages
import com.deepseek.balance.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID
import javax.inject.Inject

/** 聊天 UI 状态 */
data class ChatUiState(
  val hasApiKey: Boolean = false,
  val messages: List<ChatUiMessage> = emptyList(),
  val inputText: String = "",
  val isSending: Boolean = false,
  val error: String? = null,
)

/**
 * 聊天 ViewModel
 */
@HiltViewModel
class ChatViewModel @Inject constructor(
  private val chatRepository: ChatRepository,
  @ApplicationContext private val context: Context,
) : ViewModel() {

  private val _uiState = MutableStateFlow(ChatUiState())
  val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

  init {
    _uiState.update { it.copy(hasApiKey = chatRepository.hasApiKey()) }
  }

  /**
   * 刷新 API Key 状态
   */
  fun refreshApiKeyState() {
    _uiState.update { it.copy(hasApiKey = chatRepository.hasApiKey()) }
  }

  /**
   * 更新输入文本
   * @param text 文本
   */
  fun updateInput(text: String) {
    _uiState.update { it.copy(inputText = text) }
  }

  /**
   * 填入空状态快捷示例到输入框
   * @param text 示例文案
   */
  fun applyExamplePrompt(text: String) {
    _uiState.update { it.copy(inputText = text) }
  }

  /**
   * 清除错误提示
   */
  fun clearError() {
    _uiState.update { it.copy(error = null) }
  }

  /**
   * 发送消息
   */
  fun sendMessage() {
    val state = _uiState.value
    if (state.isSending) return
    if (!state.hasApiKey) {
      _uiState.update { it.copy(error = "请先在设置页设置 API Key") }
      return
    }

    val text = state.inputText.trim()
    if (text.isBlank()) return

    val userMessage = ChatUiMessage(
      id = UUID.randomUUID().toString(),
      role = ChatRole.USER,
      text = text,
    )
    val loadingId = UUID.randomUUID().toString()
    val loadingMessage = ChatUiMessage(
      id = loadingId,
      role = ChatRole.ASSISTANT,
      text = "",
      isLoading = true,
    )

    val historyWithUser = state.messages + userMessage
    _uiState.update {
      it.copy(
        messages = historyWithUser + loadingMessage,
        inputText = "",
        isSending = true,
        error = null,
      )
    }

    viewModelScope.launch {
      try {
        val reply = withContext(Dispatchers.IO) {
          chatRepository.sendChat(buildApiMessages(historyWithUser))
        }
        _uiState.update { current ->
          current.copy(
            messages = current.messages
              .filterNot { it.id == loadingId }
              .plus(
                ChatUiMessage(
                  id = UUID.randomUUID().toString(),
                  role = ChatRole.ASSISTANT,
                  text = reply,
                ),
              ),
            isSending = false,
          )
        }
      } catch (e: IOException) {
        showSendError(loadingId, e.message ?: "网络错误，请检查连接")
      } catch (e: IllegalStateException) {
        showSendError(loadingId, e.message ?: "请先设置 API Key")
      } catch (e: Exception) {
        showSendError(loadingId, e.message ?: "发送失败")
      }
    }
  }

  /**
   * 清空对话
   */
  fun clearConversation() {
    _uiState.update {
      it.copy(
        messages = emptyList(),
        inputText = "",
        error = null,
      )
    }
  }

  private fun showSendError(loadingId: String, message: String) {
    _uiState.update { current ->
      current.copy(
        messages = current.messages.filterNot { it.id == loadingId },
        isSending = false,
        error = message,
      )
    }
  }
}
