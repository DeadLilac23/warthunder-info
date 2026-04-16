import { useNavigate } from 'react-router-dom'
import type { VehicleListItem, VehicleType } from '../api/vehicleApi'

// 차량 종류별 한글 레이블
const TYPE_LABEL: Record<VehicleType, string> = {
  GROUND:     '지상군',
  AIR:        '항공기',
  NAVAL:      '함선',
  HELICOPTER: '헬기',
}

const TYPE_BADGE_CLASS: Record<VehicleType, string> = {
  GROUND:     'badge badge-ground',
  AIR:        'badge badge-air',
  NAVAL:      'badge badge-naval',
  HELICOPTER: 'badge badge-helicopter',
}

interface Props {
  vehicle: VehicleListItem
}

export default function VehicleCard({ vehicle }: Props) {
  const navigate = useNavigate()

  return (
    <div className="vehicle-card" onClick={() => navigate(`/vehicles/${vehicle.id}`)}>
      {/* 차량 이미지 */}
      <div className="vehicle-card__image">
        {vehicle.imageUrl ? (
          <img src={vehicle.imageUrl} alt={vehicle.name} loading="lazy" />
        ) : (
          <div className="vehicle-card__image-placeholder">
            <span>{vehicle.vehicleType === 'AIR' ? '✈' : vehicle.vehicleType === 'NAVAL' ? '⚓' : '🛡'}</span>
          </div>
        )}
      </div>

      {/* 카드 본문 */}
      <div className="vehicle-card__body">
        <div className="vehicle-card__header">
          <span className={TYPE_BADGE_CLASS[vehicle.vehicleType]}>
            {TYPE_LABEL[vehicle.vehicleType]}
          </span>
          <span className="vehicle-card__country">{vehicle.country}</span>
        </div>

        <h3 className="vehicle-card__name">{vehicle.name}</h3>

        <div className="vehicle-card__stats">
          {vehicle.battleRatingRealistic && (
            <div className="stat">
              <span className="stat__label">BR (RB)</span>
              <span className="stat__value stat__value--gold">{vehicle.battleRatingRealistic}</span>
            </div>
          )}
          {vehicle.repairCost !== null && (
            <div className="stat">
              <span className="stat__label">수리비</span>
              <span className="stat__value">{vehicle.repairCost.toLocaleString()} SL</span>
            </div>
          )}
        </div>
      </div>

      <style>{`
        .vehicle-card {
          background: var(--bg-secondary);
          border: 1px solid var(--border);
          border-radius: var(--radius-md);
          overflow: hidden;
          cursor: pointer;
          transition: border-color var(--transition), transform var(--transition), box-shadow var(--transition);
          display: flex;
          flex-direction: column;
        }
        .vehicle-card:hover {
          border-color: var(--gold-dim);
          transform: translateY(-2px);
          box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
        }
        .vehicle-card__image {
          height: 140px;
          background: var(--bg-tertiary);
          overflow: hidden;
          display: flex;
          align-items: center;
          justify-content: center;
        }
        .vehicle-card__image img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          transition: transform 0.3s ease;
        }
        .vehicle-card:hover .vehicle-card__image img {
          transform: scale(1.05);
        }
        .vehicle-card__image-placeholder {
          font-size: 48px;
          opacity: 0.3;
        }
        .vehicle-card__body {
          padding: 12px 14px 14px;
          flex: 1;
          display: flex;
          flex-direction: column;
          gap: 8px;
        }
        .vehicle-card__header {
          display: flex;
          align-items: center;
          gap: 8px;
        }
        .vehicle-card__country {
          font-size: 11px;
          color: var(--text-secondary);
          margin-left: auto;
        }
        .vehicle-card__name {
          font-size: 14px;
          font-weight: 600;
          color: var(--text-primary);
          line-height: 1.3;
        }
        .vehicle-card__stats {
          display: flex;
          gap: 16px;
          margin-top: auto;
        }
        .stat {
          display: flex;
          flex-direction: column;
          gap: 1px;
        }
        .stat__label {
          font-size: 10px;
          color: var(--text-muted);
          text-transform: uppercase;
          letter-spacing: 0.5px;
        }
        .stat__value {
          font-size: 13px;
          font-weight: 600;
          color: var(--text-secondary);
        }
        .stat__value--gold {
          color: var(--gold);
        }
      `}</style>
    </div>
  )
}
