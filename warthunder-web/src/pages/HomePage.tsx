import { useState, useEffect, useCallback } from 'react'
import { fetchVehicles, fetchCountries, searchVehicles, triggerSync } from '../api/vehicleApi'
import type { VehicleListItem, PageResponse } from '../api/vehicleApi'
import SearchBar from '../components/SearchBar'
import FilterBar, { type Filters } from '../components/FilterBar'
import VehicleList from '../components/VehicleList'

const DEFAULT_FILTERS: Filters = { country: '', type: '', minBR: '', maxBR: '' }

export default function HomePage() {
  const [vehicles, setVehicles] = useState<VehicleListItem[]>([])
  const [pageInfo, setPageInfo] = useState<Omit<PageResponse<unknown>, 'items'>>({
    totalElements: 0, totalPages: 0, currentPage: 0, size: 20,
  })
  const [loading, setLoading] = useState(false)
  const [countries, setCountries] = useState<string[]>([])
  const [filters, setFilters] = useState<Filters>(DEFAULT_FILTERS)
  const [searchQuery, setSearchQuery] = useState('')
  const [page, setPage] = useState(0)
  const [syncing, setSyncing] = useState(false)

  // 국가 목록 최초 로드
  useEffect(() => {
    fetchCountries().then(setCountries).catch(console.error)
  }, [])

  // 차량 목록 로드 (필터/검색/페이지 변경 시)
  const loadVehicles = useCallback(async () => {
    setLoading(true)
    try {
      let result: PageResponse<VehicleListItem>
      if (searchQuery.length >= 2) {
        result = await searchVehicles(searchQuery, page)
      } else {
        result = await fetchVehicles({
          country: filters.country || undefined,
          type: (filters.type as any) || undefined,
          minBR: filters.minBR || undefined,
          maxBR: filters.maxBR || undefined,
          page,
        })
      }
      setVehicles(result.items)
      setPageInfo({
        totalElements: result.totalElements,
        totalPages: result.totalPages,
        currentPage: result.currentPage,
        size: result.size,
      })
    } catch (err) {
      console.error('차량 목록 로드 실패:', err)
    } finally {
      setLoading(false)
    }
  }, [filters, searchQuery, page])

  useEffect(() => { loadVehicles() }, [loadVehicles])

  const handleSearch = (query: string) => {
    setSearchQuery(query)
    setPage(0)
  }

  const handleFilterChange = (newFilters: Filters) => {
    setFilters(newFilters)
    setSearchQuery('')
    setPage(0)
  }

  const handleReset = () => {
    setFilters(DEFAULT_FILTERS)
    setSearchQuery('')
    setPage(0)
  }

  const handleSync = async () => {
    if (!confirm('위키에서 전체 차량 데이터를 동기화하시겠습니까?\n수분이 걸릴 수 있습니다.')) return
    setSyncing(true)
    try {
      const result = await triggerSync()
      alert(`동기화 완료!\n신규: ${result.new}개 / 업데이트: ${result.updated}개 / 오류: ${result.error}개`)
      loadVehicles()
    } catch {
      alert('동기화 실패. 서버 로그를 확인하세요.')
    } finally {
      setSyncing(false)
    }
  }

  return (
    <div className="home-page">
      {/* 헤더 */}
      <header className="site-header">
        <div className="container">
          <div className="site-header__inner">
            <div className="site-header__brand">
              <span className="brand-icon">⚔</span>
              <h1 className="brand-name">War Thunder DB</h1>
            </div>
            <button onClick={handleSync} disabled={syncing} className="sync-btn">
              {syncing ? '동기화 중...' : '🔄 데이터 동기화'}
            </button>
          </div>
        </div>
      </header>

      {/* 메인 콘텐츠 */}
      <main className="container main-content">
        <SearchBar onSearch={handleSearch} />

        <div className="filter-section">
          <FilterBar
            filters={filters}
            countries={countries}
            onChange={handleFilterChange}
            onReset={handleReset}
          />
        </div>

        <VehicleList
          vehicles={vehicles}
          loading={loading}
          totalElements={pageInfo.totalElements}
          totalPages={pageInfo.totalPages}
          currentPage={pageInfo.currentPage}
          onPageChange={setPage}
        />
      </main>

      <style>{`
        .home-page { min-height: 100vh; }

        .site-header {
          background: var(--bg-secondary);
          border-bottom: 1px solid var(--border);
          position: sticky;
          top: 0;
          z-index: 100;
          backdrop-filter: blur(8px);
        }
        .site-header__inner {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 14px 0;
        }
        .site-header__brand {
          display: flex;
          align-items: center;
          gap: 10px;
        }
        .brand-icon {
          font-size: 24px;
          filter: sepia(1) saturate(3) hue-rotate(5deg);
        }
        .brand-name {
          font-size: 20px;
          font-weight: 700;
          color: var(--gold);
          letter-spacing: -0.3px;
        }
        .sync-btn {
          background: transparent;
          border: 1px solid var(--border);
          color: var(--text-secondary);
          border-radius: var(--radius-sm);
          padding: 7px 14px;
          font-size: 13px;
        }
        .sync-btn:hover:not(:disabled) {
          border-color: var(--gold-dim);
          color: var(--gold);
        }
        .sync-btn:disabled { opacity: 0.5; cursor: not-allowed; }

        .main-content {
          padding-top: 28px;
          padding-bottom: 60px;
          display: flex;
          flex-direction: column;
          gap: 20px;
        }
        .filter-section { width: 100%; }
      `}</style>
    </div>
  )
}
