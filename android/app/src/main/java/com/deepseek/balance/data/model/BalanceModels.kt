package com.deepseek.balance.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/** DeepSeek 支持的模型标识 */
enum class DeepSeekModel {
  @Json(name = "deepseek-chat")
  CHAT,

  @Json(name = "deepseek-coder")
  CODER,
}

/** 时间范围筛选 */
enum class TimeRange {
  TODAY,
  YESTERDAY,
  DAYS_7,
  DAYS_30,
}

/** App 内自动刷新间隔 */
enum class PollInterval {
  OFF,
  SEC_30,
  MIN_5,
}

/** 小组件后台刷新间隔 */
enum class WidgetRefreshInterval {
  OFF,
  MIN_30,
  HOURS_2,
}

/** 货币偏好 */
enum class CurrencyPreference {
  AUTO,
  CNY,
  USD,
}

/** 外观主题模式 */
enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

/** 余额信息条目 */
@JsonClass(generateAdapter = true)
data class BalanceInfo(
  val currency: String,
  @Json(name = "total_balance") val totalBalance: String,
  @Json(name = "granted_balance") val grantedBalance: String,
  @Json(name = "topped_up_balance") val toppedUpBalance: String,
)

/** 余额 API 响应 */
@JsonClass(generateAdapter = true)
data class BalanceResponse(
  @Json(name = "is_available") val isAvailable: Boolean,
  @Json(name = "balance_infos") val balanceInfos: List<BalanceInfo>,
)

/** 单日模型用量 */
data class ModelUsage(
  val promptTokens: Int = 0,
  val completionTokens: Int = 0,
)

/** 单日用量记录 */
data class DailyUsageRecord(
  val date: String,
  val models: Map<DeepSeekModel, ModelUsage> = emptyMap(),
)

/** 聚合后的用量统计 */
data class UsageSummary(
  val promptTokens: Int,
  val completionTokens: Int,
  val totalTokens: Int,
  val byModel: Map<DeepSeekModel, ModelUsage>,
  val dailyTrend: List<DailyTrendPoint>,
)

/** 趋势图数据点 */
data class DailyTrendPoint(
  val date: String,
  val label: String,
  val tokens: Int,
)

/** 应用设置 */
data class AppSettings(
  val balanceThreshold: Double = 5.0,
  val pollInterval: PollInterval = PollInterval.OFF,
  val widgetRefreshInterval: WidgetRefreshInterval = WidgetRefreshInterval.MIN_30,
  val currency: CurrencyPreference = CurrencyPreference.AUTO,
  val lowBalanceNotificationEnabled: Boolean = true,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

/** 小组件缓存状态 */
data class WidgetBalanceState(
  val displayText: String = "--",
  val isLowBalance: Boolean = false,
  val isAvailable: Boolean = true,
  val hasError: Boolean = false,
  val lastUpdatedMillis: Long = 0L,
)

/** 模型显示名 */
val MODEL_LABELS: Map<DeepSeekModel, String> = mapOf(
  DeepSeekModel.CHAT to "deepseek-chat",
  DeepSeekModel.CODER to "deepseek-coder",
)

/** 时间范围显示名 */
val TIME_RANGE_LABELS: Map<TimeRange, String> = mapOf(
  TimeRange.TODAY to "今日",
  TimeRange.YESTERDAY to "昨日",
  TimeRange.DAYS_7 to "近 7 天",
  TimeRange.DAYS_30 to "近 30 天",
)

/** App 内轮询间隔毫秒 */
val POLL_INTERVAL_MS: Map<PollInterval, Long> = mapOf(
  PollInterval.SEC_30 to 30_000L,
  PollInterval.MIN_5 to 300_000L,
)

/** 小组件后台刷新间隔毫秒 */
val WIDGET_REFRESH_INTERVAL_MS: Map<WidgetRefreshInterval, Long> = mapOf(
  WidgetRefreshInterval.MIN_30 to 30L * 60 * 1000,
  WidgetRefreshInterval.HOURS_2 to 2L * 60 * 60 * 1000,
)
