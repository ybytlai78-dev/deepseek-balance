package com.deepseek.balance.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.deepseek.balance.data.model.DailyUsageRecord
import com.deepseek.balance.data.model.DeepSeekModel
import com.deepseek.balance.data.model.ModelUsage
import com.deepseek.balance.data.model.WidgetBalanceState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "deepseek_app_data",
)

@Serializable
private data class StoredModelUsage(
  val promptTokens: Int = 0,
  val completionTokens: Int = 0,
)

@Serializable
private data class StoredDailyUsageRecord(
  val date: String,
  val models: Map<String, StoredModelUsage> = emptyMap(),
)

@Serializable
private data class StoredWidgetState(
  val displayText: String = "--",
  val isLowBalance: Boolean = false,
  val isAvailable: Boolean = true,
  val hasError: Boolean = false,
  val lastUpdatedMillis: Long = 0L,
)

/**
 * 用量记录与小组件缓存 DataStore
 */
@Singleton
class AppDataStorage @Inject constructor(
  @ApplicationContext private val context: Context,
) {
  private val dataStore = context.appDataStore
  private val json = Json { ignoreUnknownKeys = true }

  val usageRecordsFlow: Flow<List<DailyUsageRecord>> = dataStore.data.map { prefs ->
    decodeUsageRecords(prefs[KEY_USAGE].orEmpty())
  }

  val widgetStateFlow: Flow<WidgetBalanceState> = dataStore.data.map { prefs ->
    decodeWidgetState(prefs[KEY_WIDGET_STATE].orEmpty())
  }

  /**
   * 读取用量记录
   */
  suspend fun getUsageRecords(): List<DailyUsageRecord> = usageRecordsFlow.first()

  /**
   * 保存用量记录
   * @param records 用量记录列表
   */
  suspend fun saveUsageRecords(records: List<DailyUsageRecord>) {
    dataStore.edit { prefs ->
      prefs[KEY_USAGE] = encodeUsageRecords(records)
    }
  }

  /**
   * 保存小组件缓存状态
   * @param state 小组件状态
   */
  suspend fun saveWidgetState(state: WidgetBalanceState) {
    dataStore.edit { prefs ->
      prefs[KEY_WIDGET_STATE] = json.encodeToString(
        StoredWidgetState(
          displayText = state.displayText,
          isLowBalance = state.isLowBalance,
          isAvailable = state.isAvailable,
          hasError = state.hasError,
          lastUpdatedMillis = state.lastUpdatedMillis,
        ),
      )
    }
  }

  /**
   * 读取小组件缓存状态
   */
  suspend fun getWidgetState(): WidgetBalanceState = widgetStateFlow.first()

  /**
   * 记录上次低余额通知时间，避免重复通知
   */
  suspend fun getLastLowBalanceNotifyMillis(): Long {
    return dataStore.data.first()[KEY_LAST_LOW_NOTIFY] ?: 0L
  }

  /**
   * 更新上次低余额通知时间
   */
  suspend fun setLastLowBalanceNotifyMillis(millis: Long) {
    dataStore.edit { prefs ->
      prefs[KEY_LAST_LOW_NOTIFY] = millis
    }
  }

  private fun encodeUsageRecords(records: List<DailyUsageRecord>): String {
    val stored = records.map { record ->
      StoredDailyUsageRecord(
        date = record.date,
        models = record.models.mapKeys { (model, _) -> model.name }.mapValues { (_, usage) ->
          StoredModelUsage(usage.promptTokens, usage.completionTokens)
        },
      )
    }
    return json.encodeToString(stored)
  }

  private fun decodeUsageRecords(raw: String): List<DailyUsageRecord> {
    if (raw.isBlank()) return emptyList()
    return runCatching {
      json.decodeFromString<List<StoredDailyUsageRecord>>(raw).map { stored ->
        DailyUsageRecord(
          date = stored.date,
          models = stored.models.mapNotNull { (key, usage) ->
            runCatching { DeepSeekModel.valueOf(key) }.getOrNull()?.let { model ->
              model to ModelUsage(usage.promptTokens, usage.completionTokens)
            }
          }.toMap(),
        )
      }
    }.getOrDefault(emptyList())
  }

  private fun decodeWidgetState(raw: String): WidgetBalanceState {
    if (raw.isBlank()) return WidgetBalanceState()
    return runCatching {
      val stored = json.decodeFromString<StoredWidgetState>(raw)
      WidgetBalanceState(
        displayText = stored.displayText,
        isLowBalance = stored.isLowBalance,
        isAvailable = stored.isAvailable,
        hasError = stored.hasError,
        lastUpdatedMillis = stored.lastUpdatedMillis,
      )
    }.getOrDefault(WidgetBalanceState())
  }

  private companion object {
    val KEY_USAGE = stringPreferencesKey("usage_records")
    val KEY_WIDGET_STATE = stringPreferencesKey("widget_state")
    val KEY_LAST_LOW_NOTIFY = longPreferencesKey("last_low_balance_notify")
  }
}
