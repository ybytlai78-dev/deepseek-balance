import { useState } from 'react';

import type { AppSettings, PollInterval } from '../types';



interface SettingsPanelProps {

  apiKey: string;

  settings: AppSettings;

  loading: boolean;

  lastUpdated: Date | null;

  onApiKeyChange: (key: string) => void;

  onClearKey: () => void;

  onSettingsChange: (patch: Partial<AppSettings>) => void;

  onRefresh: () => void;

}



const POLL_OPTIONS: { value: PollInterval; label: string }[] = [

  { value: 'off', label: '关闭' },

  { value: '30s', label: '30 秒' },

  { value: '5min', label: '5 分钟' },

];



/**

 * 设置面板：API Key、刷新、阈值

 */

export function SettingsPanel({

  apiKey,

  settings,

  loading,

  lastUpdated,

  onApiKeyChange,

  onClearKey,

  onSettingsChange,

  onRefresh,

}: SettingsPanelProps) {

  const [draftKey, setDraftKey] = useState(apiKey);

  const [showKey, setShowKey] = useState(false);

  const [justSaved, setJustSaved] = useState(false);



  const handleSaveKey = () => {

    onApiKeyChange(draftKey);
    setJustSaved(true);
    setTimeout(() => setJustSaved(false), 1500);

  };



  return (

    <section className="card settings-card">

      <div className="card-header">

        <h2>设置</h2>

      </div>



      <div className="form-group">

        <label htmlFor="api-key">API Key</label>

        <div className="input-row">

          <input

            id="api-key"

            type={showKey ? 'text' : 'password'}

            className={`input ${justSaved ? 'input-success' : ''}`}

            placeholder="sk-..."

            value={draftKey}

            onChange={(e) => setDraftKey(e.target.value)}

            autoComplete="off"

            spellCheck={false}

          />

          <button type="button" className="btn btn-ghost" onClick={() => setShowKey((v) => !v)}>

            {showKey ? '隐藏' : '显示'}

          </button>

        </div>

        <p className="hint-text">密钥仅保存在本机 localStorage，不会发送到任何后端服务器</p>

        <div className="btn-row">

          <button type="button" className="btn btn-primary" onClick={handleSaveKey}>

            保存密钥

          </button>

          <button type="button" className="btn btn-danger" onClick={onClearKey}>

            清除密钥

          </button>

        </div>

      </div>



      <div className="form-group">

        <label htmlFor="threshold">余额预警阈值（元）</label>

        <input

          id="threshold"

          type="number"

          className="input"

          min={0}

          step={1}

          value={settings.balanceThreshold}

          onChange={(e) => onSettingsChange({ balanceThreshold: Number(e.target.value) || 0 })}

        />

      </div>



      <div className="form-group">

        <label>自动刷新</label>

        <div className="tab-group" role="radiogroup">

          {POLL_OPTIONS.map((opt) => (

            <button

              key={opt.value}

              type="button"

              role="radio"

              aria-checked={settings.pollInterval === opt.value}

              className={`tab-btn ${settings.pollInterval === opt.value ? 'tab-active' : ''}`}

              onClick={() => onSettingsChange({ pollInterval: opt.value })}

            >

              {opt.label}

            </button>

          ))}

        </div>

        {settings.pollInterval !== 'off' && (

          <p className="hint-text">

            每 {settings.pollInterval === '30s' ? '30 秒' : '5 分钟'}自动刷新余额

          </p>

        )}

      </div>



      <div className="form-group">

        <label>货币显示</label>

        <div className="tab-group" role="radiogroup">

          {(['auto', 'CNY', 'USD'] as const).map((c) => (

            <button

              key={c}

              type="button"

              role="radio"

              aria-checked={settings.currency === c}

              className={`tab-btn ${settings.currency === c ? 'tab-active' : ''}`}

              onClick={() => onSettingsChange({ currency: c })}

            >

              {c === 'auto' ? '自动' : c}

            </button>

          ))}

        </div>

      </div>



      <div className="btn-row">

        <button type="button" className="btn btn-primary btn-block" disabled={loading || !apiKey} onClick={onRefresh}>

          {loading ? '刷新中…' : '手动刷新'}

        </button>

      </div>



      {lastUpdated && (

        <p className="hint-text text-center">

          上次更新：{lastUpdated.toLocaleString('zh-CN')}

        </p>

      )}

    </section>

  );

}

