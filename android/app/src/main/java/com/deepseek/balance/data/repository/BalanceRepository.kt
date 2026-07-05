package com.deepseek.balance.data.repository

import com.deepseek.balance.data.aggregator.UsageAggregator
import com.deepseek.balance.data.api.DeepSeekApi
import com.deepseek.balance.data.local.AppDataStorage
import com.deepseek.balance.data.local.SecureStorage
import com.deepseek.balance.data.local.SettingsStorage
import com.deepseek.balance.data.model.AppSettings
import com.deepseek.balance.data.model.BalanceInfo
import com.deepseek.balance.data.model.BalanceResponse
import com.deepseek.balance.data.model.CurrencyPreference
import com.deepseek.balance.data.model.DailyUsageRecord
import com.deepseek.balance.data.model.WidgetBalanceState
import com.deepseek.balance.data.parser.UsageCsvParser
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 余额与用量数据仓库
 */
@Singleton
class BalanceRepository @Inject constructor(
  private val api: DeepSeekApi,
  private val secureStorage: SecureStorage,
  private val settingsStorage: SettingsStorage,
  private val appDataStorage: AppDataStorage,
) {
  val settingsFlow: Flow<AppSettings> = settingsStorage.settingsFlow
  val usageRecordsFlow: Flow<List<DailyUsageRecord>> = appDataStorage.usageRecordsFlow
  val widgetStateFlow: Flow<WidgetBalanceState> = appDataStorage.widgetStateFlow

  /**
   * 是否已配置 API Key
   */
  fun hasApiKey(): Boolean = secureStorage.hasApiKey()

  /**
   * 读取 API Key（仅用于 UI 判断是否已配置）
   */
  fun getApiKeyMasked(): String {
    val key = secureStorage.loadApiKey()
    if (key.length <= 8) return if (key.isBlank()) "" else "****"
    return "${key.take(4)}...${key.takeLast(4)}"
  }

  /**
   * 保存 API Key
   * @param apiKey API Key
   */
  fun saveApiKey(apiKey: String) {
    secureStorage.saveApiKey(apiKey)
  }

  /**
   * 清除 API Key
   */
  fun clearApiKey() {
    secureStorage.clearApiKey()
  }

  /**
   * 更新设置
   * @param patch 设置补丁
   */
  suspend fun updateSettings(patch: AppSettings.() -> AppSettings) {
    settingsStorage.patchSettings(patch)
  }

  /**
   * 从余额列表中选取优先货币条目
   * @param infos 余额列表
   * @param prefer 偏好货币
   */
  fun pickBalanceInfo(
    infos: List<BalanceInfo>,
    prefer: CurrencyPreference,
  ): BalanceInfo? {
    if (infos.isEmpty()) return null
    if (prefer != CurrencyPreference.AUTO) {
      return infos.find { it.currency == prefer.name } ?: infos.first()
    }
    return infos.find { it.currency == "USD" }
      ?: infos.find { it.currency == "CNY" }
      ?: infos.first()
  }

  /**
   * 拉取余额并缓存小组件状态
   * @return 余额响应，失败时返回 null
   */
  suspend fun fetchAndCacheBalance(): BalanceResponse? {
    val apiKey = secureStorage.loadApiKey()
    if (apiKey.isBlank()) return null

    return try {
      val settings = settingsStorage.getSettings()
      val response = api.getBalance("Bearer $apiKey")
      val selected = pickBalanceInfo(response.balanceInfos, settings.currency)
      val total = selected?.totalBalance?.toDoubleOrNull() ?: 0.0
      val isLow = total < settings.balanceThreshold

      appDataStorage.saveWidgetState(
        WidgetBalanceState(
          displayText = selected?.let {
            UsageAggregator.formatCurrency(it.totalBalance, it.currency)
          } ?: "--",
          isLowBalance = isLow,
          isAvailable = response.isAvailable,
          hasError = false,
          lastUpdatedMillis = System.currentTimeMillis(),
        ),
      )
      response
    } catch (e: IOException) {
      markWidgetError()
      throw e
    } catch (e: HttpException) {
      markWidgetError()
      throw e
    } catch (e: Exception) {
      markWidgetError()
      throw e
    }
  }

  /**
   * 导入 CSV 用量数据
   * @param csvText CSV 文本
   * @return 导入的天数
   */
  suspend fun importUsageCsv(csvText: String): Int {
    val parsed = UsageCsvParser.parseUsageCsv(csvText)
    if (parsed.isEmpty()) return 0
    val merged = UsageCsvParser.mergeUsageRecords(
      appDataStorage.getUsageRecords(),
      parsed,
    )
    appDataStorage.saveUsageRecords(merged)
    return parsed.size
  }

  /**
   * 读取小组件缓存状态
   */
  suspend fun getWidgetState(): WidgetBalanceState = appDataStorage.getWidgetState()

  /**
   * 读取上次低余额通知时间
   */
  suspend fun getLastLowBalanceNotifyMillis(): Long =
    appDataStorage.getLastLowBalanceNotifyMillis()

  /**
   * 更新上次低余额通知时间
   */
  suspend fun setLastLowBalanceNotifyMillis(millis: Long) {
    appDataStorage.setLastLowBalanceNotifyMillis(millis)
  }

  private suspend fun markWidgetError() {
    val current = appDataStorage.getWidgetState()
    appDataStorage.saveWidgetState(
      current.copy(
        displayText = "--",
        hasError = true,
        lastUpdatedMillis = System.currentTimeMillis(),
      ),
    )
  }
}
