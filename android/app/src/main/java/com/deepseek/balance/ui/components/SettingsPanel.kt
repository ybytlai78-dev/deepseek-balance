package com.deepseek.balance.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.deepseek.balance.data.model.AppSettings
import com.deepseek.balance.data.model.CurrencyPreference
import com.deepseek.balance.data.model.PollInterval
import com.deepseek.balance.data.model.ThemeMode
import com.deepseek.balance.data.model.WidgetRefreshInterval
import com.deepseek.balance.ui.theme.AnimationTokens
import com.deepseek.balance.ui.theme.Danger
import com.deepseek.balance.ui.theme.Success
import com.deepseek.balance.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 设置面板
 */
@Composable
fun SettingsPanel(
  hasApiKey: Boolean,
  apiKeyMasked: String,
  settings: AppSettings,
  loading: Boolean,
  lastUpdated: Long?,
  onSaveApiKey: (String) -> Unit,
  onClearKey: () -> Unit,
  onSettingsChange: (AppSettings.() -> AppSettings) -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var draftKey by remember(hasApiKey) { mutableStateOf("") }
  var showKey by remember { mutableStateOf(false) }
  var justSaved by remember { mutableStateOf(false) }

  AppCard(modifier = modifier) {
    // 保存成功绿色边框自动消退
    LaunchedEffect(justSaved) {
      if (justSaved) {
        delay(1500L)
        justSaved = false
      }
    }

    Text("偏好", style = MaterialTheme.typography.titleMedium)

    TabSection(
      label = "外观",
      items = ThemeMode.entries.toList(),
      selected = settings.themeMode,
      onSelect = { onSettingsChange { copy(themeMode = it) } },
      labelProvider = {
        when (it) {
          ThemeMode.SYSTEM -> "跟随系统"
          ThemeMode.LIGHT -> "浅色"
          ThemeMode.DARK -> "深色"
        }
      },
    )

    Column(modifier = Modifier.padding(top = 12.dp)) {
      Text("API Key", style = MaterialTheme.typography.labelMedium)
      if (hasApiKey && draftKey.isBlank()) {
        Text(
          "已保存：$apiKeyMasked",
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.padding(top = 4.dp),
        )
      }
      OutlinedTextField(
        value = draftKey,
        onValueChange = { draftKey = it },
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
        placeholder = { Text("sk-...") },
        visualTransformation = if (showKey) {
          VisualTransformation.None
        } else {
          PasswordVisualTransformation()
        },
        trailingIcon = {
          IconButton(onClick = { showKey = !showKey }) {
            Icon(
              if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
              contentDescription = if (showKey) "隐藏" else "显示",
            )
          }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
          unfocusedBorderColor = if (justSaved) Success else MaterialTheme.colorScheme.outline,
          focusedBorderColor = if (justSaved) Success else MaterialTheme.colorScheme.primary,
        ),
      )
      Text(
        "密钥仅保存在本机加密存储",
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        modifier = Modifier.padding(top = 4.dp),
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = {
            onSaveApiKey(draftKey)
            justSaved = true
          },
          modifier = Modifier.weight(1f),
        ) {
          Text("保存密钥")
        }
        OutlinedButton(
          onClick = {
            draftKey = ""
            onClearKey()
          },
          modifier = Modifier.weight(1f),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger),
        ) {
          Text("清除密钥")
        }
      }
    }

    NumberField(
      label = "余额预警阈值（元）",
      value = settings.balanceThreshold,
      onValueChange = { onSettingsChange { copy(balanceThreshold = it) } },
    )

    TabSection(
      label = "App 内自动刷新",
      items = PollInterval.entries.toList(),
      selected = settings.pollInterval,
      onSelect = { onSettingsChange { copy(pollInterval = it) } },
      labelProvider = {
        when (it) {
          PollInterval.OFF -> "关闭"
          PollInterval.SEC_30 -> "30 秒"
          PollInterval.MIN_5 -> "5 分钟"
        }
      },
    )

    TabSection(
      label = "小组件后台刷新",
      items = WidgetRefreshInterval.entries.toList(),
      selected = settings.widgetRefreshInterval,
      onSelect = { onSettingsChange { copy(widgetRefreshInterval = it) } },
      labelProvider = {
        when (it) {
          WidgetRefreshInterval.OFF -> "关闭"
          WidgetRefreshInterval.MIN_30 -> "30 分钟"
          WidgetRefreshInterval.HOURS_2 -> "2 小时"
        }
      },
    )

    TabSection(
      label = "货币显示",
      items = CurrencyPreference.entries.toList(),
      selected = settings.currency,
      onSelect = { onSettingsChange { copy(currency = it) } },
      labelProvider = {
        when (it) {
          CurrencyPreference.AUTO -> "自动"
          CurrencyPreference.CNY -> "CNY"
          CurrencyPreference.USD -> "USD"
        }
      },
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text("低余额通知", style = MaterialTheme.typography.bodyMedium)
        Text(
          "余额低于阈值时发送系统通知",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
      }
      Switch(
        checked = settings.lowBalanceNotificationEnabled,
        onCheckedChange = { enabled ->
          onSettingsChange { copy(lowBalanceNotificationEnabled = enabled) }
        },
      )
    }

    Button(
      onClick = onRefresh,
      enabled = !loading && hasApiKey,
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 12.dp),
    ) {
      Text(if (loading) "刷新中…" else "手动刷新余额")
    }

    lastUpdated?.let {
      val formatted = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(Date(it))
      Text(
        "上次更新：$formatted",
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
      )
    }
  }
}

@Composable
private fun NumberField(
  label: String,
  value: Double,
  onValueChange: (Double) -> Unit,
) {
  Column(modifier = Modifier.padding(top = 12.dp)) {
    Text(label, style = MaterialTheme.typography.labelMedium)
    OutlinedTextField(
      value = if (value == 0.0) "" else value.toString(),
      onValueChange = { onValueChange(it.toDoubleOrNull() ?: 0.0) },
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 8.dp),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
      singleLine = true,
      shape = MaterialTheme.shapes.medium,
      colors = OutlinedTextFieldDefaults.colors(
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
      ),
    )
  }
}

/**
 * 通用 Tab 选择行
 */
@Composable
fun <T> TabRow(
  items: List<T>,
  selected: T,
  onSelect: (T) -> Unit,
  label: (T) -> String,
  modifier: Modifier = Modifier,
) {
  TabSection(
    label = "",
    items = items,
    selected = selected,
    onSelect = onSelect,
    labelProvider = label,
    modifier = modifier,
    showLabel = false,
  )
}

@Composable
private fun <T> TabSection(
  label: String,
  items: List<T>,
  selected: T,
  onSelect: (T) -> Unit,
  labelProvider: (T) -> String,
  modifier: Modifier = Modifier,
  showLabel: Boolean = true,
) {
  Column(modifier = modifier.padding(top = if (showLabel) 12.dp else 0.dp)) {
    if (showLabel) {
      Text(label, style = MaterialTheme.typography.labelMedium)
    }
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items.forEach { item ->
        val isSelected = item == selected
        val liftDp by animateDpAsState(
          targetValue = if (isSelected) (-2).dp else 0.dp,
          animationSpec = tween(AnimationTokens.fast),
          label = "tabLift",
        )
        if (isSelected) {
          Button(
            onClick = { onSelect(item) },
            modifier = Modifier
              .weight(1f)
              .offset(y = liftDp),
          ) {
            Text(labelProvider(item), maxLines = 1)
          }
        } else {
          OutlinedButton(
            onClick = { onSelect(item) },
            modifier = Modifier.weight(1f),
          ) {
            Text(labelProvider(item), maxLines = 1)
          }
        }
      }
    }
  }
}
