/** DeepSeek 支持的模型标识 */
export type DeepSeekModel = 'deepseek-chat' | 'deepseek-coder';

/** 时间范围筛选 */
export type TimeRange = 'today' | 'yesterday' | '7d' | '30d';

/** 自动刷新间隔 */
export type PollInterval = 'off' | '30s' | '5min';

/** 余额信息条目 */
export interface BalanceInfo {
  currency: string;
  total_balance: string;
  granted_balance: string;
  topped_up_balance: string;
}

/** 余额 API 响应 */
export interface BalanceResponse {
  is_available: boolean;
  balance_infos: BalanceInfo[];
}

/** 单日模型用量 */
export interface ModelUsage {
  promptTokens: number;
  completionTokens: number;
}

/** 单日用量记录 */
export interface DailyUsageRecord {
  date: string;
  models: Partial<Record<DeepSeekModel, ModelUsage>>;
}

/** 聚合后的用量统计 */
export interface UsageSummary {
  promptTokens: number;
  completionTokens: number;
  totalTokens: number;
  byModel: Record<DeepSeekModel, ModelUsage>;
  dailyTrend: { date: string; label: string; tokens: number }[];
}

/** 应用设置 */
export interface AppSettings {
  balanceThreshold: number;
  pollInterval: PollInterval;
  currency: 'auto' | 'CNY' | 'USD';
}

/** 应用全局状态 */
export interface AppState {
  apiKey: string;
  settings: AppSettings;
  usageRecords: DailyUsageRecord[];
  lastUpdated: string | null;
}

export const STORAGE_KEYS = {
  apiKey: 'ds_api_key',
  settings: 'ds_settings',
  usageRecords: 'ds_usage_records',
} as const;

export const DEFAULT_SETTINGS: AppSettings = {
  balanceThreshold: 5,
  pollInterval: 'off',
  currency: 'auto',
};

export const MODEL_LABELS: Record<DeepSeekModel, string> = {
  'deepseek-chat': 'deepseek-chat',
  'deepseek-coder': 'deepseek-coder',
};

export const TIME_RANGE_LABELS: Record<TimeRange, string> = {
  today: '今日',
  yesterday: '昨日',
  '7d': '近 7 天',
  '30d': '近 30 天',
};

export const POLL_INTERVAL_MS: Record<Exclude<PollInterval, 'off'>, number> = {
  '30s': 30_000,
  '5min': 300_000,
};
