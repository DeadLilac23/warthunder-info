import type { VehicleType } from '../api/vehicleApi'

const BR_OPTIONS = ['1.0','1.3','1.7','2.0','2.3','2.7','3.0','3.3','3.7',
  '4.0','4.3','4.7','5.0','5.3','5.7','6.0','6.3','6.7','7.0','7.3','7.7',
  '8.0','8.3','8.7','9.0','9.3','9.7','10.0','10.3','10.7','11.0','11.3',
  '11.7','12.0','12.3','12.7']

export interface Filters {
  country: string
  type: string
  minBR: string
  maxBR: string
}

interface Props {
  filters: Filters
  countries: string[]
  onChange: (filters: Filters) => void
  onReset: () => void
}

export default function FilterBar({ filters, countries, onChange, onReset }: Props) {
  const set = (key: keyof Filters, value: string) => onChange({ ...filters, [key]: value })

  return (
    <div className="filter-bar">
      {/* 국가 */}
      <div className="filter-group">
        <label className="filter-label">국가</label>
        <select value={filters.country} onChange={e => set('country', e.target.value)}>
          <option value="">전체</option>
          {countries.map(c => <option key={c} value={c}>{c}</option>)}
        </select>
      </div>

      {/* 차량 종류 */}
      <div className="filter-group">
        <label className="filter-label">종류</label>
        <select value={filters.type} onChange={e => set('type', e.target.value)}>
          <option value="">전체</option>
          <option value="GROUND">지상군</option>
          <option value="AIR">항공기</option>
          <option value="NAVAL">함선</option>
          <option value="HELICOPTER">헬기</option>
        </select>
      </div>

      {/* 최소 BR */}
      <div className="filter-group">
        <label className="filter-label">최소 BR</label>
        <select value={filters.minBR} onChange={e => set('minBR', e.target.value)}>
          <option value="">-</option>
          {BR_OPTIONS.map(br => <option key={br} value={br}>{br}</option>)}
        </select>
      </div>

      {/* 최대 BR */}
      <div className="filter-group">
        <label className="filter-label">최대 BR</label>
        <select value={filters.maxBR} onChange={e => set('maxBR', e.target.value)}>
          <option value="">-</option>
          {BR_OPTIONS.map(br => <option key={br} value={br}>{br}</option>)}
        </select>
      </div>

      <button onClick={onReset} className="filter-reset">초기화</button>

      <style>{`
        .filter-bar {
          display: flex;
          flex-wrap: wrap;
          gap: 12px;
          align-items: flex-end;
          padding: 16px 20px;
          background: var(--bg-secondary);
          border: 1px solid var(--border);
          border-radius: var(--radius-md);
        }
        .filter-group {
          display: flex;
          flex-direction: column;
          gap: 4px;
          min-width: 120px;
        }
        .filter-label {
          font-size: 11px;
          text-transform: uppercase;
          letter-spacing: 0.5px;
          color: var(--text-muted);
          font-weight: 600;
        }
        .filter-group select {
          background: var(--bg-tertiary);
          border: 1px solid var(--border);
          color: var(--text-primary);
          border-radius: var(--radius-sm);
          padding: 7px 10px;
          font-size: 13px;
        }
        .filter-group select:focus {
          border-color: var(--gold);
          outline: none;
        }
        .filter-reset {
          background: transparent;
          border: 1px solid var(--border);
          color: var(--text-secondary);
          border-radius: var(--radius-sm);
          padding: 7px 14px;
          font-size: 13px;
          margin-top: auto;
        }
        .filter-reset:hover {
          border-color: var(--gold-dim);
          color: var(--gold);
        }
      `}</style>
    </div>
  )
}
