import type { AppSettings, DailyUsageRecord, DeepSeekModel } from '../types';
import { DEFAULT_SETTINGS, STORAGE_KEYS } from '../types';

/**
 * 从 localStorage 安全读取字符串
 * @param key 存储键
 */
function readString(key: string): string {
  try {
    return localStorage.getItem(key) ?? '';
  } catch {
    return '';
  }
}

/**
 * 从 localStorage 安全写入字符串
 * @param key 存储键
 * @param value 存储值
 */
function writeString(key: string, value: string): void {
  try {
    if (value) {
      localStorage.setItem(key, value);
    } else {
      localStorage.removeItem(key);
    }
  } catch {
    /* 隐私模式或存储已满时静默失败 */
  }
}

/**
 * 读取 API Key（仅本地存储）
 */
export function loadApiKey(): string {
  return readString(STORAGE_KEYS.apiKey);
}

/**
 * 保存 API Key 到 localStorage
 * @param apiKey DeepSeek API Key
 */
export function saveApiKey(apiKey: string): void {
  writeString(STORAGE_KEYS.apiKey, apiKey.trim());
}

/**
 * 清除本地 API Key
 */
export function clearApiKey(): void {
  localStorage.removeItem(STORAGE_KEYS.apiKey);
}

/**
 * 读取应用设置
 */
export function loadSettings(): AppSettings {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.settings);
    if (!raw) return { ...DEFAULT_SETTINGS };
    return { ...DEFAULT_SETTINGS, ...JSON.parse(raw) };
  } catch {
    return { ...DEFAULT_SETTINGS };
  }
}

/**
 * 保存应用设置
 * @param settings 设置对象
 */
export function saveSettings(settings: AppSettings): void {
  try {
    localStorage.setItem(STORAGE_KEYS.settings, JSON.stringify(settings));
  } catch {
    /* 静默失败 */
  }
}

/**
 * 读取本地用量记录
 */
export function loadUsageRecords(): DailyUsageRecord[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.usageRecords);
    if (!raw) return [];
    const parsed = JSON.parse(raw) as DailyUsageRecord[];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

/**
 * 保存本地用量记录
 * @param records 用量记录数组
 */
export function saveUsageRecords(records: DailyUsageRecord[]): void {
  try {
    localStorage.setItem(STORAGE_KEYS.usageRecords, JSON.stringify(records));
  } catch {
    /* 静默失败 */
  }
}

/**
 * 合并并去重用量记录（按日期）
 * @param existing 已有记录
 * @param incoming 新记录
 */
export function mergeUsageRecords(
  existing: DailyUsageRecord[],
  incoming: DailyUsageRecord[],
): DailyUsageRecord[] {
  const map = new Map<string, DailyUsageRecord>();

  for (const record of [...existing, ...incoming]) {
    const prev = map.get(record.date);
    if (!prev) {
      map.set(record.date, structuredClone(record));
      continue;
    }
    for (const [model, usage] of Object.entries(record.models)) {
      const key = model as DeepSeekModel;
      const current = prev.models[key] ?? { promptTokens: 0, completionTokens: 0 };
      prev.models[key] = {
        promptTokens: current.promptTokens + (usage?.promptTokens ?? 0),
        completionTokens: current.completionTokens + (usage?.completionTokens ?? 0),
      };
    }
  }

  return [...map.values()].sort((a, b) => a.date.localeCompare(b.date));
}
