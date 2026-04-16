package com.warthunder.app.data.repository

import com.warthunder.app.data.api.VehicleApiService
import com.warthunder.app.data.model.PageResponse
import com.warthunder.app.data.model.VehicleDetail
import com.warthunder.app.data.model.VehicleListItem
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 차량 데이터 Repository.
 * ViewModel과 API 레이어 사이의 중간 계층으로 데이터 소스를 추상화한다.
 * runCatching으로 네트워크 예외를 Result로 감싸 ViewModel이 에러를 안전하게 처리하도록 한다.
 */
@Singleton
class VehicleRepository @Inject constructor(
    private val apiService: VehicleApiService
) {

    /**
     * 차량 목록 조회 (필터 + 페이지네이션)
     */
    suspend fun getVehicles(
        page: Int,
        size: Int = 20,
        country: String? = null,
        type: String? = null
    ): Result<PageResponse<VehicleListItem>> = runCatching {
        apiService.getVehicles(page = page, size = size, country = country, type = type)
    }

    /**
     * 차량 상세 조회
     */
    suspend fun getVehicleById(id: Long): Result<VehicleDetail> = runCatching {
        apiService.getVehicleById(id)
    }

    /**
     * 차량 이름 검색
     */
    suspend fun searchVehicles(
        query: String,
        page: Int = 0,
        size: Int = 20
    ): Result<PageResponse<VehicleListItem>> = runCatching {
        apiService.searchVehicles(query = query, page = page, size = size)
    }

    /**
     * 국가 목록 조회
     */
    suspend fun getCountries(): Result<List<String>> = runCatching {
        apiService.getCountries()
    }
}
