package com.deepseek.balance.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.deepseek.balance.data.model.AppSettings
import com.deepseek.balance.data.model.CurrencyPreference
import com.deepseek.balance.data.model.PollInterval
import com.deepseek.balance.data.model.ThemeMode
import com.deepseek.balance.data.model.WidgetRefreshInterval
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "deepseek_settings",
)

/**
 * 应用设置 DataStore 存储
 */
@Singleton
class SettingsStorage @Inject constructor(
  @ApplicationContext private val context: Context,
) {
  private val dataStore = context.settingsDataStore

  val settingsFlow: Flow<AppSettings> = dataStore.data.map { prefs ->
    AppSettings(
      balanceThreshold = prefs[KEY_THRESHOLD] ?: 5.0,
      pollInterval = prefs[KEY_POLL]?.let { runCatching { PollInterval.valueOf(it) }.getOrNull() }
        ?: PollInterval.OFF,
      widgetRefreshInterval = prefs[KEY_WIDGET_POLL]?.let {
        runCatching { WidgetRefreshInterval.valueOf(it) }.getOrNull()
      } ?: WidgetRefreshInterval.MIN_30,
      currency = prefs[KEY_CURRENCY]?.let { runCatching { CurrencyPreference.valueOf(it) }.getOrNull() }
        ?: CurrencyPreference.AUTO,
      lowBalanceNotificationEnabled = prefs[KEY_LOW_BALANCE_NOTIFY] ?: true,
      themeMode = prefs[KEY_THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
        ?: ThemeMode.SYSTEM,
    )
  }

  /**
   * 读取当前设置（挂起）
   */
  suspend fun getSettings(): AppSettings = settingsFlow.first()

  /**
   * 更新设置
   * @param transform 设置变换函数
   */
  suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
    val current = getSettings()
    val next = transform(current)
    dataStore.edit { prefs ->
      prefs[KEY_THRESHOLD] = next.balanceThreshold
      prefs[KEY_POLL] = next.pollInterval.name
      prefs[KEY_WIDGET_POLL] = next.widgetRefreshInterval.name
      prefs[KEY_CURRENCY] = next.currency.name
      prefs[KEY_LOW_BALANCE_NOTIFY] = next.lowBalanceNotificationEnabled
      prefs[KEY_THEME] = next.themeMode.name
    }
  }

  /**
   * 局部更新设置
   * @param patch 设置补丁
   */
  suspend fun patchSettings(patch: AppSettings.() -> AppSettings) {
    updateSettings(patch)
  }

  private companion object {
    val KEY_THRESHOLD = doublePreferencesKey("balance_threshold")
    val KEY_POLL = stringPreferencesKey("poll_interval")
    val KEY_WIDGET_POLL = stringPreferencesKey("widget_refresh_interval")
    val KEY_CURRENCY = stringPreferencesKey("currency")
    val KEY_LOW_BALANCE_NOTIFY = booleanPreferencesKey("low_balance_notify")
    val KEY_THEME = stringPreferencesKey("theme_mode")
  }
}
