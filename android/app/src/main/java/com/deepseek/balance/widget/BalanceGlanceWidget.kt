package com.deepseek.balance.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.deepseek.balance.MainActivity
import com.deepseek.balance.R

/** 小组件 DataStore 键 */
object WidgetStateKeys {
  val DISPLAY_TEXT = stringPreferencesKey("display_text")
  val IS_LOW_BALANCE = booleanPreferencesKey("is_low_balance")
  val IS_AVAILABLE = booleanPreferencesKey("is_available")
  val HAS_ERROR = booleanPreferencesKey("has_error")
}

/**
 * DeepSeek 余额 Glance 小组件
 */
class BalanceGlanceWidget : GlanceAppWidget() {
  override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    provideContent {
      BalanceWidgetContent()
    }
  }
}

/**
 * 小组件 UI 内容
 */
@Composable
private fun BalanceWidgetContent() {
  val prefs = currentState<Preferences>()
  val displayText = prefs[WidgetStateKeys.DISPLAY_TEXT] ?: "--"
  val isLowBalance = prefs[WidgetStateKeys.IS_LOW_BALANCE] ?: false
  val isAvailable = prefs[WidgetStateKeys.IS_AVAILABLE] ?: true
  val hasError = prefs[WidgetStateKeys.HAS_ERROR] ?: false

  val size = LocalSize.current
  val isCompact = size.width < 120.dp
  val context = LocalContext.current

  val amountColor = when {
    hasError -> Color(0xFF9CA3AF)
    !isAvailable -> Color(0xFFF87171)
    isLowBalance -> Color(0xFFFB923C)
    else -> Color(0xFFC9A227)
  }

  GlanceTheme {
    Box(
      modifier = GlanceModifier
        .fillMaxSize()
        .background(Color(0xFF0F1117))
        .clickable(
          actionStartActivity(
            Intent(context, MainActivity::class.java),
          ),
        )
        .padding(12.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        if (!isCompact) {
          Text(
            text = context.getString(R.string.app_name),
            style = TextStyle(
              color = ColorProvider(Color(0xFF9CA3AF)),
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium,
            ),
          )
        }
        Text(
          text = displayText,
          style = TextStyle(
            color = ColorProvider(amountColor),
            fontSize = if (isCompact) 20.sp else 24.sp,
            fontWeight = FontWeight.Bold,
          ),
        )
      }
    }
  }
}

/**
 * 小组件广播接收器
 */
class BalanceWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = BalanceGlanceWidget()
}
