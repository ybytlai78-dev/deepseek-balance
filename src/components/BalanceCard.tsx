import type { BalanceInfo } from '../types';
import { formatCurrency } from '../services/usage';
import { useCountUp } from '../hooks/useCountUp';

interface BalanceCardProps {
  balance: BalanceInfo | null;
  isAvailable: boolean;
  threshold: number;
  loading: boolean;
}

/**
 * 余额展示卡片
 */
export function BalanceCard({ balance, isAvailable, threshold, loading }: BalanceCardProps) {
  if (loading && !balance) {
    return (
      <section className="card balance-card">
        <div className="card-header">
          <h2>账户余额</h2>
          <span className="badge">加载中</span>
        </div>
        <div className="skeleton-wrapper">
          <div className="skeleton-line skeleton-line--lg" />
          <div className="skeleton-line skeleton-line--sm" />
          <div className="skeleton-grid">
            <div className="skeleton-box" />
            <div className="skeleton-box" />
          </div>
          <div className="skeleton-line skeleton-line--bar" />
        </div>
      </section>
    );
  }

  if (!balance) {
    return (
      <section className="card balance-card">
        <div className="card-header">
          <h2>账户余额</h2>
        </div>
        <div className="empty-state-balance">
          <div className="empty-icon" aria-hidden="true">💰</div>
          <p className="empty-title">尚未查询余额</p>
          <p className="hint-text">请在下方设置中输入 API Key 后查询余额</p>
        </div>
      </section>
    );
  }

  const total = parseFloat(balance.total_balance);
  const granted = parseFloat(balance.granted_balance);
  const toppedUp = parseFloat(balance.topped_up_balance);
  const animatedTotal = useCountUp(Number.isFinite(total) ? total : 0);
  const isLow = Number.isFinite(total) && total < threshold;
  const currency = balance.currency;

  return (
    <section className="card balance-card">
      <div className="card-header">
        <h2>账户余额</h2>
        <span className={`badge ${isAvailable ? 'badge-ok' : 'badge-warn'}`}>
          {isAvailable ? '可用' : '不可用'}
        </span>
      </div>

      <div className={`balance-total ${isLow ? 'balance-low' : ''}`}>
        <span className="balance-label">总余额</span>
        <span className="balance-value">{formatCurrency(animatedTotal, currency)}</span>
        {isLow && <span className="balance-alert">余额低于 ¥{threshold}，请及时充值</span>}
      </div>

      <div className="balance-grid">
        <div className="balance-item">
          <span className="item-label">充值余额</span>
          <span className={`item-value ${isLow ? 'text-danger' : ''}`}>
            {formatCurrency(balance.topped_up_balance, currency)}
          </span>
        </div>
        <div className="balance-item">
          <span className="item-label">赠送余额</span>
          <span className="item-value">{formatCurrency(balance.granted_balance, currency)}</span>
        </div>
      </div>

      <div className="balance-breakdown">
        <div className="breakdown-bar">
          <div
            className="bar-segment bar-paid"
            style={{ width: total > 0 ? `${(toppedUp / total) * 100}%` : '50%' }}
          />
          <div
            className="bar-segment bar-granted"
            style={{ width: total > 0 ? `${(granted / total) * 100}%` : '50%' }}
          />
        </div>
        <div className="breakdown-legend">
          <span><i className="dot dot-paid" />充值 {formatCurrency(toppedUp, currency)}</span>
          <span><i className="dot dot-granted" />赠送 {formatCurrency(granted, currency)}</span>
        </div>
      </div>
    </section>
  );
}
