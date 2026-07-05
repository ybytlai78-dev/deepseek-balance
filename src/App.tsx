import { BalanceCard } from './components/BalanceCard';

import { SettingsPanel } from './components/SettingsPanel';

import { useDeepSeekDashboard } from './hooks/useDeepSeekDashboard';

import './styles/global.css';



/**

 * DeepSeek 余额监控主应用

 */

export default function App() {

  const {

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

  } = useDeepSeekDashboard();



  return (

    <div className="app">

      <header className="app-header">

        <div className="header-brand">

          <span className="logo">🔷</span>

          <div>

            <h1>deepseek氪金版</h1>

            <p className="header-sub">余额 · 预警 · 刷新</p>

          </div>

        </div>

        <button

          type="button"

          className="btn-icon"

          aria-label="刷新"

          disabled={loading || !apiKey}

          onClick={() => void refresh()}

        >

          <span className={loading ? 'spin' : ''}>↻</span>

        </button>

      </header>



      {error && (

        <div className="error-banner" role="alert">

          {error}

        </div>

      )}



      <main className="app-main">

        <BalanceCard

          balance={selectedBalance}

          isAvailable={balance?.is_available ?? false}

          threshold={settings.balanceThreshold}

          loading={loading}

        />

        <SettingsPanel

          apiKey={apiKey}

          settings={settings}

          loading={loading}

          lastUpdated={lastUpdated}

          onApiKeyChange={setApiKey}

          onClearKey={clearKey}

          onSettingsChange={updateSettings}

          onRefresh={() => void refresh()}

        />

      </main>



      <footer className="app-footer">

        <p>数据仅存于本机 · 余额接口 api.deepseek.com</p>

      </footer>

    </div>

  );

}

