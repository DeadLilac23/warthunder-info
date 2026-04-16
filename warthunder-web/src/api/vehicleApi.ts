import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

// ── 타입 정의 ────────────────────────────────────────────────────────────

export type VehicleType = 'GROUND' | 'AIR' | 'NAVAL' | 'HELICOPTER'

export interface VehicleListItem {
  id: number
  name: string
  internalName: string
  country: string
  vehicleType: VehicleType
  battleRatingRealistic: string | null
  repairCost: number | null
  imageUrl: string | null
}

export interface VehicleDetail {
  id: number
  name: string
  internalName: string
  country: string
  vehicleType: VehicleType
  battleRatingArcade: string | null
  battleRatingRealistic: string | null
  battleRatingSimulator: string | null
  repairCost: number | null
  researchCost: number | null
  purchaseCost: number | null
  imageUrl: string | null
  description: string | null
  lastUpdated: string
}

export interface PageResponse<T> {
  items: T[]
  totalElements: number
  totalPages: number
  currentPage: number
  size: number
}

export interface VehicleFilters {
  country?: string
  type?: VehicleType
  minBR?: string
  maxBR?: string
  page?: number
  size?: number
}

// ── API 함수 ─────────────────────────────────────────────────────────────

/** 차량 목록 조회 (필터 + 페이지네이션) */
export async function fetchVehicles(filters: VehicleFilters = {}): Promise<PageResponse<VehicleListItem>> {
  const params = Object.fromEntries(
    Object.entries(filters).filter(([, v]) => v !== undefined && v !== '')
  )
  const { data } = await api.get<PageResponse<VehicleListItem>>('/vehicles', { params })
  return data
}

/** 단일 차량 상세 조회 */
export async function fetchVehicleById(id: number): Promise<VehicleDetail> {
  const { data } = await api.get<VehicleDetail>(`/vehicles/${id}`)
  return data
}

/** 이름 검색 */
export async function searchVehicles(
  query: string,
  page = 0,
  size = 20
): Promise<PageResponse<VehicleListItem>> {
  const { data } = await api.get<PageResponse<VehicleListItem>>('/vehicles/search', {
    params: { q: query, page, size },
  })
  return data
}

/** 국가 목록 조회 */
export async function fetchCountries(): Promise<string[]> {
  const { data } = await api.get<string[]>('/vehicles/countries')
  return data
}

/** 수동 동기화 트리거 */
export async function triggerSync(): Promise<{ new: number; updated: number; error: number }> {
  const { data } = await api.post('/sync')
  return data
}
