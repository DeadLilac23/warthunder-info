package com.warthunder.repository

import com.warthunder.model.Vehicle
import com.warthunder.model.VehicleType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface VehicleRepository : JpaRepository<Vehicle, Long> {

    /** 위키 내부명으로 단일 조회 (동기화 시 중복 방지용) */
    fun findByInternalName(internalName: String): Vehicle?

    /** 국가 필터 */
    fun findByCountry(country: String, pageable: Pageable): Page<Vehicle>

    /** 차량 종류 필터 */
    fun findByVehicleType(vehicleType: VehicleType, pageable: Pageable): Page<Vehicle>

    /** 국가 + 차량 종류 복합 필터 */
    fun findByCountryAndVehicleType(
        country: String,
        vehicleType: VehicleType,
        pageable: Pageable
    ): Page<Vehicle>

    /**
     * BR 범위 필터 포함 복합 검색.
     * 리얼리스틱 BR 기준으로 필터링하며 null 값은 제외한다.
     */
    @Query("""
        SELECT v FROM Vehicle v
        WHERE (:country IS NULL OR v.country = :country)
          AND (:vehicleType IS NULL OR v.vehicleType = :vehicleType)
          AND (:minBR IS NULL OR v.battleRatingRealistic >= :minBR)
          AND (:maxBR IS NULL OR v.battleRatingRealistic <= :maxBR)
    """)
    fun findWithFilters(
        @Param("country") country: String?,
        @Param("vehicleType") vehicleType: VehicleType?,
        @Param("minBR") minBR: String?,
        @Param("maxBR") maxBR: String?,
        pageable: Pageable
    ): Page<Vehicle>

    /** 이름 검색 (대소문자 무시) */
    @Query("SELECT v FROM Vehicle v WHERE LOWER(v.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    fun searchByName(@Param("query") query: String, pageable: Pageable): Page<Vehicle>

    /** 저장된 국가 목록 (중복 제거, 알파벳순) */
    @Query("SELECT DISTINCT v.country FROM Vehicle v ORDER BY v.country ASC")
    fun findDistinctCountries(): List<String>
}
