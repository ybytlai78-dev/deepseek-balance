import { useCallback, useEffect, useRef, useState } from 'react';

import type { BalanceInfo, BalanceResponse } from '../types';

import { fetchBalance } from '../services/deepseekApi';

import {

  loadApiKey,

  loadSettings,

  saveApiKey,

  saveSettings,

} from '../services/storage';

import type { AppSettings } from '../types';

import { POLL_INTERVAL_MS } from '../types';



interface UseDeepSeekDashboardResult {

  apiKey: string;

  settings: AppSettings;

  balance: BalanceResponse | null;

  selectedBalance: BalanceInfo | null;

  loading: boolean;

  error: string | null;

  lastUpdated: Date | null;

  setApiKey: (key: string) => void;

  clearKey: () => void;

  updateSettings: (patch: Partial<AppSettings>) => void;

  refresh: () => Promise<void>;

}



/**

 * 从余额列表中选取优先货币条目

 * @param infos 余额列表

 * @param prefer 偏好货币

 */

function pickBalanceInfo(

  infos: BalanceInfo[],

  prefer: AppSettings['currency'],

): BalanceInfo | null {

  if (!infos.length) return null;

  if (prefer !== 'auto') {

    return infos.find((i) => i.currency === prefer) ?? infos[0];

  }

  return infos.find((i) => i.currency === 'USD') ?? infos.find((i) => i.currency === 'CNY') ?? infos[0];

}



/**

 * DeepSeek 仪表盘核心状态 Hook

 */

export function useDeepSeekDashboard(): UseDeepSeekDashboardResult {

  const [apiKey, setApiKeyState] = useState(loadApiKey);

  const [settings, setSettingsState] = useState(loadSettings);

  const [balance, setBalance] = useState<BalanceResponse | null>(null);

  const [loading, setLoading] = useState(false);

  const [error, setError] = useState<string | null>(null);

  const [lastUpdated, setLastUpdated] = useState<Date | null>(null);

  const pollRef = useRef<ReturnType<typeof setInterval> | null>(null);



  const selectedBalance = balance ? pickBalanceInfo(balance.balance_infos, settings.currency) : null;



  const refresh = useCallback(async () => {

    const key = loadApiKey();

    if (!key) {

      setBalance(null);

      setError(null);

      return;

    }



    setLoading(true);

    setError(null);



    try {

      const data = await fetchBalance(key);

      setBalance(data);

      setLastUpdated(new Date());

    } catch (err) {

      setError(err instanceof Error ? err.message : '查询失败');

    } finally {

      setLoading(false);

    }

  }, []);



  const setApiKey = useCallback(

    (key: string) => {

      saveApiKey(key);

      setApiKeyState(key.trim());

    },

    [],

  );



  const clearKey = useCallback(() => {

    saveApiKey('');

    setApiKeyState('');

    setBalance(null);

    setError(null);

  }, []);



  const updateSettings = useCallback((patch: Partial<AppSettings>) => {

    setSettingsState((prev: AppSettings) => {

      const next: AppSettings = { ...prev, ...patch };

      saveSettings(next);

      return next;

    });

  }, []);



  useEffect(() => {

    if (apiKey) {

      void refresh();

    }

  }, [apiKey, refresh]);



  useEffect(() => {

    if (pollRef.current) {

      clearInterval(pollRef.current);

      pollRef.current = null;

    }



    if (settings.pollInterval === 'off' || !apiKey) return;



    const interval = settings.pollInterval;

    const ms = POLL_INTERVAL_MS[interval];

    pollRef.current = setInterval(() => {

      void refresh();

    }, ms);



    return () => {

      if (pollRef.current) clearInterval(pollRef.current);

    };

  }, [settings.pollInterval, apiKey, refresh]);



  return {

    apiKey,

    settings,

    balance,

    selectedBalance,

    loading,

    error,

    lastUpdated,

    setApiKey,

    clearKey,

    updateSettings,

    refresh,

  };

}

