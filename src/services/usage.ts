import type {
  DailyUsageRecord,
  DeepSeekModel,
  TimeRange,
  UsageSummary,
} from '../types';
import { MODEL_LABELS } from '../types';

/**
 * 将日期格式化为 YYYY-MM-DD
 * @param date 日期对象
 */
export function formatDateKey(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

/**
 * 根据时间范围获取起止日期
 * @param range 时间范围
 */
export function getDateRange(range: TimeRange): { start: string; end: string } {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const end = formatDateKey(today);

  if (range === 'today') {
    return { start: end, end };
  }

  if (range === 'yesterday') {
    const yesterday = new Date(today);
    yesterday.setDate(yesterday.getDate() - 1);
    const key = formatDateKey(yesterday);
    return { start: key, end: key };
  }

  const days = range === '7d' ? 6 : 29;
  const startDate = new Date(today);
  startDate.setDate(startDate.getDate() - days);
  return { start: formatDateKey(startDate), end };
}

/**
 * 判断日期是否在范围内（含边界）
 * @param date 日期键
 * @param start 起始
 * @param end 结束
 */
function isInRange(date: string, start: string, end: string): boolean {
  return date >= start && date <= end;
}

/**
 * 创建空模型用量
 */
function emptyModelUsage(): Record<DeepSeekModel, { promptTokens: number; completionTokens: number }> {
  return {
    'deepseek-chat': { promptTokens: 0, completionTokens: 0 },
    'deepseek-coder': { promptTokens: 0, completionTokens: 0 },
  };
}

/**
 * 聚合指定时间范围内的用量
 * @param records 全部记录
 * @param range 时间范围
 */
export function aggregateUsage(records: DailyUsageRecord[], range: TimeRange): UsageSummary {
  const { start, end } = getDateRange(range);
  const filtered = records.filter((r) => isInRange(r.date, start, end));

  const byModel = emptyModelUsage();
  let promptTokens = 0;
  let completionTokens = 0;

  for (const record of filtered) {
    for (const model of Object.keys(MODEL_LABELS) as DeepSeekModel[]) {
      const usage = record.models[model];
      if (!usage) continue;
      byModel[model].promptTokens += usage.promptTokens;
      byModel[model].completionTokens += usage.completionTokens;
      promptTokens += usage.promptTokens;
      completionTokens += usage.completionTokens;
    }
  }

  const dailyTrend = buildDailyTrend(filtered, start, end);

  return {
    promptTokens,
    completionTokens,
    totalTokens: promptTokens + completionTokens,
    byModel,
    dailyTrend,
  };
}

/**
 * 构建连续日期的趋势数据（无数据日期填 0）
 * @param records 过滤后的记录
 * @param start 起始日期
 * @param end 结束日期
 */
function buildDailyTrend(
  records: DailyUsageRecord[],
  start: string,
  end: string,
): { date: string; label: string; tokens: number }[] {
  const map = new Map<string, number>();
  for (const record of records) {
    let total = 0;
    for (const usage of Object.values(record.models)) {
      if (!usage) continue;
      total += usage.promptTokens + usage.completionTokens;
    }
    map.set(record.date, total);
  }

  const result: { date: string; label: string; tokens: number }[] = [];
  const cursor = new Date(`${start}T00:00:00`);
  const endDate = new Date(`${end}T00:00:00`);

  while (cursor <= endDate) {
    const key = formatDateKey(cursor);
    result.push({
      date: key,
      label: `${cursor.getMonth() + 1}/${cursor.getDate()}`,
      tokens: map.get(key) ?? 0,
    });
    cursor.setDate(cursor.getDate() + 1);
  }

  return result;
}

/**
 * 标准化模型名称
 * @param raw 原始模型名
 */
function normalizeModel(raw: string): DeepSeekModel | null {
  const lower = raw.toLowerCase();
  if (lower.includes('coder')) return 'deepseek-coder';
  if (lower.includes('chat') || lower.includes('reasoner') || lower.includes('deepseek')) {
    return 'deepseek-chat';
  }
  return null;
}

/**
 * 解析 DeepSeek 导出的 amount CSV 用量文件
 * @param csvText CSV 文本内容
 */
export function parseUsageCsv(csvText: string): DailyUsageRecord[] {
  const lines = csvText.trim().split(/\r?\n/);
  if (lines.length < 2) return [];

  const header = splitCsvLine(lines[0]).map((h) => h.toLowerCase().trim());
  const dateIdx = findColumn(header, ['date', '日期', 'time', '时间', 'day']);
  const modelIdx = findColumn(header, ['model', '模型', 'model_id', 'model name']);
  const promptIdx = findColumn(header, [
    'prompt_tokens',
    'input_tokens',
    '输入token',
    '输入 tokens',
    'prompt token',
  ]);
  const completionIdx = findColumn(header, [
    'completion_tokens',
    'output_tokens',
    '输出token',
    '输出 tokens',
    'completion token',
  ]);
  const totalIdx = findColumn(header, ['total_tokens', '总token', 'total token']);

  const dayMap = new Map<string, DailyUsageRecord>();

  for (let i = 1; i < lines.length; i++) {
    const cols = splitCsvLine(lines[i]);
    if (cols.length < 2) continue;

    const dateRaw = dateIdx >= 0 ? cols[dateIdx] : cols[0];
    const date = normalizeDateKey(dateRaw);
    if (!date) continue;

    const modelRaw = modelIdx >= 0 ? cols[modelIdx] : '';
    const model = normalizeModel(modelRaw) ?? 'deepseek-chat';

    let prompt = promptIdx >= 0 ? parseNumber(cols[promptIdx]) : 0;
    let completion = completionIdx >= 0 ? parseNumber(cols[completionIdx]) : 0;

    if (prompt === 0 && completion === 0 && totalIdx >= 0) {
      const total = parseNumber(cols[totalIdx]);
      prompt = Math.floor(total * 0.7);
      completion = total - prompt;
    }

    if (prompt === 0 && completion === 0) continue;

    const record = dayMap.get(date) ?? { date, models: {} };
    const existing = record.models[model] ?? { promptTokens: 0, completionTokens: 0 };
    record.models[model] = {
      promptTokens: existing.promptTokens + prompt,
      completionTokens: existing.completionTokens + completion,
    };
    dayMap.set(date, record);
  }

  return [...dayMap.values()].sort((a, b) => a.date.localeCompare(b.date));
}

/**
 * 查找 CSV 列索引
 * @param header 表头
 * @param candidates 候选列名
 */
function findColumn(header: string[], candidates: string[]): number {
  for (const name of candidates) {
    const idx = header.findIndex((h) => h.includes(name));
    if (idx >= 0) return idx;
  }
  return -1;
}

/**
 * 解析 CSV 行（支持引号包裹字段）
 * @param line CSV 行
 */
function splitCsvLine(line: string): string[] {
  const result: string[] = [];
  let current = '';
  let inQuotes = false;

  for (let i = 0; i < line.length; i++) {
    const ch = line[i];
    if (ch === '"') {
      inQuotes = !inQuotes;
      continue;
    }
    if (ch === ',' && !inQuotes) {
      result.push(current.trim());
      current = '';
      continue;
    }
    current += ch;
  }
  result.push(current.trim());
  return result;
}

/**
 * 将各种日期格式规范为 YYYY-MM-DD
 * @param raw 原始日期字符串
 */
function normalizeDateKey(raw: string): string | null {
  const text = raw.trim();
  if (!text) return null;

  const iso = text.slice(0, 10);
  if (/^\d{4}-\d{2}-\d{2}$/.test(iso)) return iso;

  const slash = text.match(/^(\d{4})[/-](\d{1,2})[/-](\d{1,2})/);
  if (slash) {
    return `${slash[1]}-${slash[2].padStart(2, '0')}-${slash[3].padStart(2, '0')}`;
  }

  const parsed = new Date(text);
  if (!Number.isNaN(parsed.getTime())) return formatDateKey(parsed);
  return null;
}

/**
 * 解析数字（去除逗号与空格）
 * @param raw 原始字符串
 */
function parseNumber(raw: string): number {
  const n = Number(raw.replace(/[,_\s]/g, ''));
  return Number.isFinite(n) ? n : 0;
}

/**
 * 格式化 Token 数量（千分位 + K/M 缩写）
 * @param value Token 数
 */
export function formatTokenCount(value: number): string {
  if (value >= 1_000_000) return `${(value / 1_000_000).toFixed(2)}M`;
  if (value >= 10_000) return `${(value / 1_000).toFixed(1)}K`;
  return value.toLocaleString('zh-CN');
}

/**
 * 格式化金额
 * @param value 金额字符串或数字
 * @param currency 货币代码
 */
export function formatCurrency(value: string | number, currency: string): string {
  const num = typeof value === 'string' ? parseFloat(value) : value;
  if (!Number.isFinite(num)) return '--';
  const symbol = currency === 'CNY' ? '¥' : currency === 'USD' ? '$' : '';
  return `${symbol}${num.toFixed(2)}`;
}
