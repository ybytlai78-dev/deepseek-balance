package com.deepseek.balance.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deepseek.balance.R
import com.deepseek.balance.data.model.ChatRole
import com.deepseek.balance.data.model.ChatUiMessage
import com.deepseek.balance.data.model.DEFAULT_MAX_HISTORY_ROUNDS
import com.deepseek.balance.ui.theme.AppSpacing
import com.deepseek.balance.ui.theme.BrandGold
import com.deepseek.balance.ui.theme.TextSecondary
import com.deepseek.balance.ui.theme.inputSurfaceBrush
import com.deepseek.balance.ui.theme.pageBackgroundBrush
import com.deepseek.balance.ui.theme.whaleCardBrush
import com.deepseek.balance.viewmodel.ChatViewModel

/** 空状态快捷示例（参考稿文案） */
private val EXAMPLE_PROMPTS = listOf(
  "帮我写实训报告",
  "解析代码问题",
  "优化系统方案",
)

/**
 * AI 聊天界面（DeepSeek 氪金版 · 参考稿布局）
 */
@Composable
fun ChatScreen(
  viewModel: ChatViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val listState = rememberLazyListState()
  val isDark = isSystemInDarkTheme()
  val canSend = !uiState.isSending &&
    uiState.hasApiKey &&
    uiState.inputText.isNotBlank()

  LaunchedEffect(uiState.messages.size) {
    if (uiState.messages.isNotEmpty()) {
      listState.animateScrollToItem(uiState.messages.lastIndex)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.refreshApiKeyState()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(pageBackgroundBrush(isDark)),
  ) {
    Scaffold(
      topBar = {
        Surface(
          modifier = Modifier.fillMaxWidth().height(48.dp),
          color = Color.Transparent,
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            BrandTopBarTitle()
            Spacer(modifier = Modifier.weight(1f))
            if (uiState.messages.isNotEmpty()) {
              ScaleIconButton(
                onClick = viewModel::clearConversation,
                enabled = !uiState.isSending,
              ) {
                Icon(
                  Icons.Default.DeleteOutline,
                  contentDescription = "清空对话",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      },
      containerColor = Color.Transparent,
    ) { padding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding)
          .imePadding(),
      ) {
        if (!uiState.hasApiKey) {
          MinimalBanner(
            text = "请先在「设置」页配置 API Key",
            isError = true,
          )
        }

        uiState.error?.let { error ->
          MinimalBanner(text = error, isError = true)
        }

        LazyColumn(
          state = listState,
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (uiState.messages.isEmpty()) {
            item {
              ChatEmptyState(onExampleClick = viewModel::applyExamplePrompt)
            }
          }

          if (uiState.messages.size > DEFAULT_MAX_HISTORY_ROUNDS * 2) {
            item {
              MinimalBanner(
                text = "较长对话已自动截断上传内容以节省 Token",
                isError = false,
              )
            }
          }

          items(uiState.messages, key = { it.id }) { message ->
            ChatBubble(message = message)
          }

          item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        ChatInputBar(
          inputText = uiState.inputText,
          isSending = uiState.isSending,
          canSend = canSend,
          onInputChange = viewModel::updateInput,
          onSendClick = viewModel::sendMessage,
        )
      }
    }
  }
}

/**
 * 顶部品牌栏：小 Logo + 金色应用名
 */
@Composable
private fun BrandTopBarTitle() {
  Row(
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Image(
      painter = painterResource(R.drawable.ic_launcher_whale),
      contentDescription = null,
      modifier = Modifier.size(18.dp),
      contentScale = ContentScale.Fit,
    )
    Spacer(modifier = Modifier.size(6.dp))
    Text(
      stringResource(R.string.app_name),
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
      ),
      color = MaterialTheme.colorScheme.primary,
    )
  }
}

/**
 * 空状态：渐变鲸鱼卡片 + 居中标题 + 横向示例 Chip
 * @param onExampleClick 点击示例回调
 */
@Composable
private fun ChatEmptyState(
  onExampleClick: (String) -> Unit,
) {
  val isDark = isSystemInDarkTheme()

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 24.dp, bottom = AppSpacing.screenVertical),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(200.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(whaleCardBrush(isDark)),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        painter = painterResource(R.drawable.ic_launcher_whale),
        contentDescription = null,
        modifier = Modifier
          .size(160.dp)
          .alpha(if (isDark) 0.14f else 0.12f),
        contentScale = ContentScale.Fit,
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp),
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(AppSpacing.titleToSubtitle))

      Text(
        "探索未至之境",
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
        color = TextSecondary,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(AppSpacing.subtitleToGuide))

      Text(
        "输入问题，开始对话",
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
        color = TextSecondary,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(AppSpacing.guideToExamples))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
      ) {
        EXAMPLE_PROMPTS.forEach { prompt ->
          ExampleChip(
            text = prompt,
            onClick = { onExampleClick(prompt) },
          )
        }
      }
    }
  }
}

/**
 * 快捷示例 Chip
 * @param text 示例文案
 * @param onClick 点击回调
 */
@Composable
private fun ExampleChip(
  text: String,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.96f else 1f,
    animationSpec = tween(100),
    label = "chipScale",
  )

  Surface(
    onClick = onClick,
    interactionSource = interactionSource,
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
    modifier = Modifier.scale(scale),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
      color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
    )
  }
}

/**
 * 底部输入栏：输入框与发送按钮在同一水平线
 */
@Composable
private fun ChatInputBar(
  inputText: String,
  isSending: Boolean,
  canSend: Boolean,
  onInputChange: (String) -> Unit,
  onSendClick: () -> Unit,
) {
  val isDark = isSystemInDarkTheme()

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(
        horizontal = AppSpacing.screenHorizontal - 4.dp,
        vertical = AppSpacing.inputBottom,
      )
      .shadow(
        elevation = 8.dp,
        shape = RoundedCornerShape(24.dp),
        ambientColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
        spotColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
      ),
    shape = RoundedCornerShape(24.dp),
    color = Color.Transparent,
  ) {
    Row(
      modifier = Modifier
        .background(inputSurfaceBrush(isDark))
        .padding(horizontal = 14.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .padding(vertical = 8.dp),
      ) {
        if (inputText.isEmpty()) {
          Text(
            stringResource(R.string.chat_input_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.align(Alignment.CenterStart),
          )
        }
        BasicTextField(
          value = inputText,
          onValueChange = onInputChange,
          enabled = !isSending,
          textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
          ),
          cursorBrush = SolidColor(BrandGold),
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.CenterStart),
        )
      }

      ScaleIconButton(
        onClick = onSendClick,
        enabled = canSend,
      ) {
        Icon(
          Icons.AutoMirrored.Filled.Send,
          contentDescription = "发送",
          tint = if (canSend) {
            BrandGold
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
          },
        )
      }
    }
  }
}

/**
 * 带按压缩放动效的图标按钮
 */
@Composable
private fun ScaleIconButton(
  onClick: () -> Unit,
  enabled: Boolean = true,
  content: @Composable () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.92f else 1f,
    animationSpec = tween(durationMillis = 120),
    label = "iconScale",
  )

  IconButton(
    onClick = onClick,
    enabled = enabled,
    interactionSource = interactionSource,
    modifier = Modifier
      .scale(scale)
      .size(44.dp),
  ) {
    content()
  }
}

@Composable
private fun MinimalBanner(
  text: String,
  isError: Boolean,
) {
  Surface(
    color = if (isError) {
      MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
    } else {
      MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    },
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = AppSpacing.screenHorizontal, vertical = 6.dp),
  ) {
    Text(
      text,
      color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
      style = MaterialTheme.typography.labelMedium,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
    )
  }
}

@Composable
private fun ChatBubble(message: ChatUiMessage) {
  val isUser = message.role == ChatRole.USER
  val alignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
  val bubbleColor = if (isUser) {
    MaterialTheme.colorScheme.primaryContainer
  } else {
    MaterialTheme.colorScheme.surfaceVariant
  }
  val textColor = if (isUser) {
    MaterialTheme.colorScheme.onPrimaryContainer
  } else {
    MaterialTheme.colorScheme.onSurface
  }

  Box(
    modifier = Modifier.fillMaxWidth(),
    contentAlignment = alignment,
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 300.dp),
      shape = MaterialTheme.shapes.large,
      color = bubbleColor,
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        when {
          message.isLoading -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = BrandGold,
              )
              Spacer(modifier = Modifier.size(8.dp))
              Text("思考中…", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
          }
          message.text.isNotBlank() -> {
            Text(message.text, style = MaterialTheme.typography.bodyMedium, color = textColor)
          }
        }
      }
    }
  }
}
