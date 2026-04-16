package com.warthunder.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.warthunder.app.data.model.VehicleDetail
import com.warthunder.app.data.repository.VehicleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * DetailScreen UI 상태
 */
data class DetailUiState(
    val vehicle: VehicleDetail? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * DetailScreen ViewModel.
 * 차량 ID를 받아 백엔드에서 상세 정보를 로드한다.
 */
@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: VehicleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    /**
     * 차량 ID로 상세 정보 로드.
     * DetailScreen에서 LaunchedEffect로 호출된다.
     */
    fun loadVehicle(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getVehicleById(id).onSuccess { vehicle ->
                _uiState.update { it.copy(vehicle = vehicle, isLoading = false) }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "차량 정보를 불러오지 못했습니다."
                    )
                }
            }
        }
    }
}
