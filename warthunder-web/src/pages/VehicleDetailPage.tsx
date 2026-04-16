import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { fetchVehicleById } from '../api/vehicleApi'
import type { VehicleDetail, VehicleType } from '../api/vehicleApi'

const TYPE_LABEL: Record<VehicleType, string> = {
  GROUND: '지상군', AIR: '항공기', NAVAL: '함선', HELICOPTER: '헬기',
}

export default function VehicleDetailPage() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const [vehicle, setVehicle] = useState<VehicleDetail | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (!id) return
    setLoading(true)
    fetchVehicleById(Number(id))
      .then(setVehicle)
      .catch(() => setError('차량 정보를 불러올 수 없습니다.'))
      .finally(() => setLoading(false))
  }, [id])

  if (loading) return (
    <div className="detail-state">
      <div className="spinner" />
      <p>불러오는 중...</p>
      <style>{spinnerStyle}</style>
    </div>
  )

  if (error || !vehicle) return (
    <div className="detail-state">
      <p style={{ fontSize: 40 }}>⚠️</p>
      <p>{error ?? '차량을 찾을 수 없습니다.'}</p>
      <button onClick={() => navigate(-1)} className="back-btn">← 목록으로</button>
    </div>
  )

  return (
    <div className="detail-page">
      <div className="container">
        {/* 뒤로가기 */}
        <button onClick={() => navigate(-1)} className="back-btn">← 목록으로</button>

        <div className="detail-layout">
          {/* 왼쪽: 이미지 */}
          <div className="detail-image-section">
            <div className="detail-image">
              {vehicle.imageUrl
                ? <img src={vehicle.imageUrl} alt={vehicle.name} />
                : <div className="detail-image-placeholder">
                    {vehicle.vehicleType === 'AIR' ? '✈' : vehicle.vehicleType === 'NAVAL' ? '⚓' : '🛡'}
                  </div>
              }
            </div>
            <p className="wiki-link-note">
              위키 페이지: <a
                href={`https://wiki.warthunder.com/${encodeURIComponent(vehicle.internalName)}`}
                target="_blank" rel="noopener noreferrer"
              >{vehicle.internalName}</a>
            </p>
          </div>

          {/* 오른쪽: 상세 정보 */}
          <div className="detail-info">
            <div className="detail-meta">
              <span className="detail-country">{vehicle.country}</span>
              <span className="detail-type">{TYPE_LABEL[vehicle.vehicleType]}</span>
            </div>
            <h1 className="detail-name">{vehicle.name}</h1>

            {vehicle.description && (
              <p className="detail-desc">{vehicle.description}</p>
            )}

            {/* 배틀 레이팅 */}
            <section className="detail-section">
              <h2 className="detail-section__title">배틀 레이팅</h2>
              <div className="br-grid">
                <StatItem label="아케이드" value={vehicle.battleRatingArcade ?? '—'} highlight />
                <StatItem label="리얼리스틱" value={vehicle.battleRatingRealistic ?? '—'} highlight />
                <StatItem label="시뮬레이터" value={vehicle.battleRatingSimulator ?? '—'} highlight />
              </div>
            </section>

            {/* 비용 */}
            <section className="detail-section">
              <h2 className="detail-section__title">비용 (Silver Lions)</h2>
              <div className="cost-grid">
                <StatItem label="수리비" value={vehicle.repairCost != null ? `${vehicle.repairCost.toLocaleString()} SL` : '—'} />
                <StatItem label="연구비" value={vehicle.researchCost != null ? `${vehicle.researchCost.toLocaleString()} RP` : '—'} />
                <StatItem label="구매비" value={vehicle.purchaseCost != null ? `${vehicle.purchaseCost.toLocaleString()} SL` : '—'} />
              </div>
            </section>

            <p className="detail-updated">
              마지막 업데이트: {new Date(vehicle.lastUpdated).toLocaleDateString('ko-KR')}
            </p>
          </div>
        </div>
      </div>

      <style>{`
        .detail-page {
          min-height: 100vh;
          padding: 32px 0 80px;
        }
        .back-btn {
          background: transparent;
          border: 1px solid var(--border);
          color: var(--text-secondary);
          border-radius: var(--radius-sm);
          padding: 8px 16px;
          font-size: 13px;
          margin-bottom: 28px;
          display: inline-block;
        }
        .back-btn:hover { border-color: var(--gold-dim); color: var(--gold); }

        .detail-layout {
          display: grid;
          grid-template-columns: 360px 1fr;
          gap: 40px;
          align-items: start;
        }
        @media (max-width: 768px) {
          .detail-layout { grid-template-columns: 1fr; }
        }

        .detail-image {
          background: var(--bg-secondary);
          border: 1px solid var(--border);
          border-radius: var(--radius-lg);
          overflow: hidden;
          aspect-ratio: 16/10;
          display: flex;
          align-items: center;
          justify-content: center;
        }
        .detail-image img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
        .detail-image-placeholder { font-size: 80px; opacity: 0.2; }
        .wiki-link-note {
          margin-top: 10px;
          font-size: 12px;
          color: var(--text-muted);
        }

        .detail-meta {
          display: flex;
          gap: 10px;
          align-items: center;
          margin-bottom: 8px;
        }
        .detail-country {
          font-size: 12px;
          color: var(--text-muted);
          background: var(--bg-tertiary);
          padding: 2px 8px;
          border-radius: 4px;
        }
        .detail-type {
          font-size: 12px;
          color: var(--gold);
          font-weight: 600;
        }
        .detail-name {
          font-size: 28px;
          font-weight: 700;
          line-height: 1.2;
          margin-bottom: 16px;
          color: var(--text-primary);
        }
        .detail-desc {
          font-size: 14px;
          color: var(--text-secondary);
          line-height: 1.7;
          margin-bottom: 28px;
          padding: 14px 16px;
          background: var(--bg-secondary);
          border-left: 3px solid var(--gold-dim);
          border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
        }

        .detail-section { margin-bottom: 24px; }
        .detail-section__title {
          font-size: 11px;
          text-transform: uppercase;
          letter-spacing: 1px;
          color: var(--text-muted);
          margin-bottom: 12px;
          font-weight: 600;
        }
        .br-grid, .cost-grid {
          display: flex;
          gap: 12px;
          flex-wrap: wrap;
        }

        .detail-updated {
          font-size: 11px;
          color: var(--text-muted);
          margin-top: 12px;
        }

        .detail-state {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          min-height: 60vh;
          gap: 12px;
          color: var(--text-muted);
        }
        ${spinnerStyle}
      `}</style>
    </div>
  )
}

function StatItem({ label, value, highlight }: { label: string; value: string; highlight?: boolean }) {
  return (
    <div className="stat-item">
      <span className="stat-item__label">{label}</span>
      <span className={`stat-item__value ${highlight ? 'stat-item__value--gold' : ''}`}>{value}</span>
      <style>{`
        .stat-item {
          background: var(--bg-secondary);
          border: 1px solid var(--border);
          border-radius: var(--radius-md);
          padding: 12px 16px;
          min-width: 100px;
          display: flex;
          flex-direction: column;
          gap: 4px;
        }
        .stat-item__label {
          font-size: 10px;
          text-transform: uppercase;
          letter-spacing: 0.5px;
          color: var(--text-muted);
        }
        .stat-item__value {
          font-size: 20px;
          font-weight: 700;
          color: var(--text-primary);
        }
        .stat-item__value--gold { color: var(--gold); }
      `}</style>
    </div>
  )
}

const spinnerStyle = `
  .spinner {
    width: 36px; height: 36px;
    border: 3px solid var(--border);
    border-top-color: var(--gold);
    border-radius: 50%;
    animation: spin 0.7s linear infinite;
  }
  @keyframes spin { to { transform: rotate(360deg); } }
`
