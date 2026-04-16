import { useState, useCallback } from 'react'

interface Props {
  onSearch: (query: string) => void
  placeholder?: string
}

export default function SearchBar({ onSearch, placeholder = '차량 이름 검색 (예: T-34, Bf 109)' }: Props) {
  const [value, setValue] = useState('')

  const handleSubmit = useCallback((e: React.FormEvent) => {
    e.preventDefault()
    if (value.trim().length >= 2) {
      onSearch(value.trim())
    }
  }, [value, onSearch])

  const handleClear = () => {
    setValue('')
    onSearch('')
  }

  return (
    <form onSubmit={handleSubmit} className="search-bar">
      <div className="search-bar__inner">
        <span className="search-bar__icon">🔍</span>
        <input
          type="text"
          value={value}
          onChange={e => setValue(e.target.value)}
          placeholder={placeholder}
          className="search-bar__input"
        />
        {value && (
          <button type="button" onClick={handleClear} className="search-bar__clear">✕</button>
        )}
        <button type="submit" disabled={value.trim().length < 2} className="search-bar__btn">
          검색
        </button>
      </div>

      <style>{`
        .search-bar { width: 100%; }
        .search-bar__inner {
          display: flex;
          align-items: center;
          background: var(--bg-secondary);
          border: 1px solid var(--border);
          border-radius: var(--radius-md);
          overflow: hidden;
          transition: border-color var(--transition);
        }
        .search-bar__inner:focus-within {
          border-color: var(--gold);
          box-shadow: 0 0 0 3px rgba(200, 168, 75, 0.1);
        }
        .search-bar__icon {
          padding: 0 12px;
          font-size: 16px;
          opacity: 0.5;
        }
        .search-bar__input {
          flex: 1;
          background: transparent;
          border: none;
          padding: 12px 4px;
          font-size: 15px;
          color: var(--text-primary);
          outline: none;
          box-shadow: none;
        }
        .search-bar__input::placeholder { color: var(--text-muted); }
        .search-bar__clear {
          background: none;
          border: none;
          color: var(--text-muted);
          padding: 0 8px;
          font-size: 13px;
        }
        .search-bar__clear:hover { color: var(--text-primary); }
        .search-bar__btn {
          background: var(--gold);
          color: #0d1117;
          border: none;
          padding: 12px 20px;
          font-weight: 700;
          font-size: 14px;
          letter-spacing: 0.3px;
        }
        .search-bar__btn:hover:not(:disabled) { background: var(--gold-light); }
        .search-bar__btn:disabled { opacity: 0.4; cursor: not-allowed; }
      `}</style>
    </form>
  )
}
