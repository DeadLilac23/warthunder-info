import type { VehicleListItem } from '../api/vehicleApi'
import VehicleCard from './VehicleCard'

interface Props {
  vehicles: VehicleListItem[]
  loading: boolean
  totalElements: number
  totalPages: number
  currentPage: number
  onPageChange: (page: number) => void
}

export default function VehicleList({
  vehicles,
  loading,
  totalElements,
  totalPages,
  currentPage,
  onPageChange,
}: Props) {
  if (loading) {
    return (
      <div className="list-state">
        <div className="spinner" />
        <p>불러오는 중...</p>
        <style>{spinnerStyle}</style>
      </div>
    )
  }

  if (!loading && vehicles.length === 0) {
    return (
      <div className="list-state">
        <p style={{ fontSize: 40, marginBottom: 12 }}>🔍</p>
        <p style={{ color: 'var(--text-secondary)' }}>검색 결과가 없습니다.</p>
      </div>
    )
  }

  return (
    <div>
      <p className="list-count">총 {totalElements.toLocaleString()}개 차량</p>

      <div className="vehicle-grid">
        {vehicles.map(v => <VehicleCard key={v.id} vehicle={v} />)}
      </div>

      {/* 페이지네이션 */}
      {totalPages > 1 && (
        <div className="pagination">
          <button
            onClick={() => onPageChange(currentPage - 1)}
            disabled={currentPage === 0}
            className="page-btn"
          >
            ← 이전
          </button>

          {Array.from({ length: Math.min(totalPages, 7) }, (_, i) => {
            // 현재 페이지 주변 7개만 표시
            const start = Math.max(0, Math.min(currentPage - 3, totalPages - 7))
            const page = start + i
            return (
              <button
                key={page}
                onClick={() => onPageChange(page)}
                className={`page-btn ${page === currentPage ? 'page-btn--active' : ''}`}
              >
                {page + 1}
              </button>
            )
          })}

          <button
            onClick={() => onPageChange(currentPage + 1)}
            disabled={currentPage >= totalPages - 1}
            className="page-btn"
          >
            다음 →
          </button>
        </div>
      )}

      <style>{`
        .list-count {
          font-size: 13px;
          color: var(--text-muted);
          margin-bottom: 16px;
        }
        .vehicle-grid {
          display: grid;
          grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
          gap: 16px;
        }
        .list-state {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          padding: 80px 20px;
          color: var(--text-muted);
          gap: 8px;
        }
        .pagination {
          display: flex;
          justify-content: center;
          align-items: center;
          gap: 6px;
          margin-top: 40px;
        }
        .page-btn {
          background: var(--bg-secondary);
          border: 1px solid var(--border);
          color: var(--text-secondary);
          border-radius: var(--radius-sm);
          padding: 7px 13px;
          font-size: 13px;
          min-width: 40px;
        }
        .page-btn:hover:not(:disabled) {
          border-color: var(--gold-dim);
          color: var(--gold);
        }
        .page-btn:disabled { opacity: 0.3; cursor: not-allowed; }
        .page-btn--active {
          background: var(--gold);
          border-color: var(--gold);
          color: #0d1117;
          font-weight: 700;
        }
        ${spinnerStyle}
      `}</style>
    </div>
  )
}

const spinnerStyle = `
  .spinner {
    width: 36px;
    height: 36px;
    border: 3px solid var(--border);
    border-top-color: var(--gold);
    border-radius: 50%;
    animation: spin 0.7s linear infinite;
    margin-bottom: 12px;
  }
  @keyframes spin { to { transform: rotate(360deg); } }
`
