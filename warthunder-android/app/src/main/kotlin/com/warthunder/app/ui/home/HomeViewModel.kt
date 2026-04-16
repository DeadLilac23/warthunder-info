package com.warthunder.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.warthunder.app.data.model.VehicleListItem
import com.warthunder.app.data.repository.VehicleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * HomeScreen UI 상태.
 * 불변 data class로 StateFlow를 통해 단방향 데이터 흐름을 구현한다.
 */
data class HomeUiState(
    val vehicles: List<VehicleListItem> = emptyList(),
    val countries: List<String> = emptyList(),
    val selectedCountry: String? = null,
    val selectedType: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,       // 첫 로딩 스피너 표시
    val isLoadingMore: Boolean = false,   // 하단 페이지 로딩 스피너
    val error: String? = null,
    val currentPage: Int = 0,
    val hasMore: Boolean = true           // 추가 페이지 존재 여부
)

/**
 * HomeScreen ViewModel.
 * 차량 목록 조회, 검색(디바운스), 필터링, 무한 스크롤 페이지네이션을 담당한다.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: VehicleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // 검색 디바운스용 Job — 새 입력 시 이전 Job을 취소한다
    private var searchJob: Job? = null

    init {
        loadCountries()
        loadVehicles(refresh = true)
    }

    /** 백엔드에서 등록된 국가 목록을 가져온다 */
    private fun loadCountries() {
        viewModelScope.launch {
            repository.getCountries().onSuccess { countries ->
                _uiState.update { it.copy(countries = countries) }
            }
        }
    }

    /**
     * 차량 목록 로드 (필터 적용, 페이지네이션).
     * @param refresh true이면 기존 목록을 초기화하고 첫 페이지부터 다시 로드한다.
     */
    fun loadVehicles(refresh: Boolean = false) {
        val state = _uiState.value
        // 추가 로드: 더 이상 페이지가 없거나 이미 로딩 중이면 무시
        if (!refresh && (!state.hasMore || state.isLoadingMore)) return

        val page = if (refresh) 0 else state.currentPage

        viewModelScope.launch {
            _uiState.update {
                if (refresh) it.copy(isLoading = true, error = null)
                else it.copy(isLoadingMore = true, error = null)
            }

            repository.getVehicles(
                page = page,
                country = state.selectedCountry,
                type = state.selectedType
            ).onSuccess { response ->
                _uiState.update {
                    it.copy(
                        vehicles = if (refresh) response.items else it.vehicles + response.items,
                        currentPage = page + 1,
                        hasMore = page + 1 < response.totalPages,
                        isLoading = false,
                        isLoadingMore = false
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        error = e.message ?: "데이터를 불러오지 못했습니다."
                    )
                }
            }
        }
    }

    /**
     * 검색어 변경 이벤트.
     * 300ms 디바운스 후 검색 실행. 2자 미만이면 일반 목록으로 복귀.
     */
    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }

        searchJob?.cancel()

        if (query.length < 2) {
            // 검색어를 지우면 필터 상태를 유지한 채 일반 목록으로 복귀
            loadVehicles(refresh = true)
            return
        }

        searchJob = viewModelScope.launch {
            delay(300) // 디바운스
            performSearch(query)
        }
    }

    /** 검색 API 호출 */
    private suspend fun performSearch(query: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        repository.searchVehicles(query = query).onSuccess { response ->
            _uiState.update {
                it.copy(
                    vehicles = response.items,
                    currentPage = 1,
                    hasMore = false, // 검색 결과는 단일 페이지만 표시
                    isLoading = false
                )
            }
        }.onFailure { e ->
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = e.message ?: "검색 중 오류가 발생했습니다."
                )
            }
        }
    }

    /** 국가 필터 선택/해제 */
    fun onCountrySelected(country: String?) {
        _uiState.update { it.copy(selectedCountry = country, searchQuery = "") }
        loadVehicles(refresh = true)
    }

    /** 차량 타입 필터 선택/해제 */
    fun onTypeSelected(type: String?) {
        _uiState.update { it.copy(selectedType = type, searchQuery = "") }
        loadVehicles(refresh = true)
    }

    /** Snackbar 표시 후 에러 상태 초기화 */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
