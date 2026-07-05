import type { BalanceResponse } from '../types';

const API_BASE = import.meta.env.DEV ? '/api/deepseek' : 'https://api.deepseek.com';

/**
 * 构建带鉴权的请求头
 * @param apiKey API Key
 */
function authHeaders(apiKey: string): HeadersInit {
  return {
    Accept: 'application/json',
    Authorization: `Bearer ${apiKey}`,
  };
}

/**
 * 解析 API 错误信息
 * @param response HTTP 响应
 */
async function parseApiError(response: Response): Promise<string> {
  try {
    const body = (await response.json()) as { error?: { message?: string }; msg?: string };
    return body.error?.message ?? body.msg ?? `HTTP ${response.status}`;
  } catch {
    return `HTTP ${response.status}`;
  }
}

/**
 * 查询 DeepSeek 账户余额
 * @param apiKey API Key
 */
export async function fetchBalance(apiKey: string): Promise<BalanceResponse> {
  const response = await fetch(`${API_BASE}/user/balance`, {
    method: 'GET',
    headers: authHeaders(apiKey),
  });

  if (!response.ok) {
    throw new Error(await parseApiError(response));
  }

  return (await response.json()) as BalanceResponse;
}

/**
 * 尝试拉取平台用量（Bearer 认证通常不可用，失败时返回 null）
 * @param apiKey API Key
 */
export async function tryFetchPlatformUsage(apiKey: string): Promise<unknown | null> {
  const endpoints = [
    'https://api.deepseek.com/v1/usage',
    'https://platform.deepseek.com/api/v0/usage/amount',
  ];

  for (const url of endpoints) {
    try {
      const response = await fetch(url, {
        method: 'GET',
        headers: authHeaders(apiKey),
      });
      if (!response.ok) continue;
      const data = (await response.json()) as { code?: number };
      if (data.code === 40003) continue;
      return data;
    } catch {
      /* 跨域或网络错误，尝试下一个端点 */
    }
  }

  return null;
}
