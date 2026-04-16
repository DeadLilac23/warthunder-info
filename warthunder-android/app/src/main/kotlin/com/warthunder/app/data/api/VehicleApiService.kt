package com.warthunder.app.data.api

import com.warthunder.app.data.model.PageResponse
import com.warthunder.app.data.model.VehicleDetail
import com.warthunder.app.data.model.VehicleListItem
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API 인터페이스.
 * 백엔드 /api 엔드포인트와 대응되며, suspend 함수로 코루틴 기반 비동기 호출을 지원한다.
 */
interface VehicleApiService {

    /**
     * GET /api/vehicles
     * 차량 목록 조회 — 국가/타입 필터와 페이지네이션 지원
     */
    @GET("api/vehicles")
    suspend fun getVehicles(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
        @Query("country") country: String? = null,
        @Query("type") type: String? = null,
        @Query("minBR") minBR: String? = null,
        @Query("maxBR") maxBR: String? = null
    ): PageResponse<VehicleListItem>

    /**
     * GET /api/vehicles/{id}
     * 단일 차량 상세 조회
     */
    @GET("api/vehicles/{id}")
    suspend fun getVehicleById(@Path("id") id: Long): VehicleDetail

    /**
     * GET /api/vehicles/search?q=T-34
     * 차량 이름 검색 (2자 이상 필요)
     */
    @GET("api/vehicles/search")
    suspend fun searchVehicles(
        @Query("q") query: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<VehicleListItem>

    /**
     * GET /api/vehicles/countries
     * DB에 저장된 국가 목록 반환
     */
    @GET("api/vehicles/countries")
    suspend fun getCountries(): List<String>
}
