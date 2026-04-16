package com.warthunder.service

import com.warthunder.dto.*
import com.warthunder.model.Vehicle
import com.warthunder.model.VehicleType
import com.warthunder.repository.VehicleRepository
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class VehicleService(
    private val vehicleRepository: VehicleRepository,
    private val wikiScraperService: WikiScraperService
) {

    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * 필터 조건을 적용해 차량 목록을 페이지네이션으로 반환한다.
     * country, vehicleType, minBR, maxBR 파라미터는 모두 선택적이다.
     */
    fun getVehicles(
        country: String?,
        vehicleType: VehicleType?,
        minBR: String?,
        maxBR: String?,
        page: Int,
        size: Int
    ): PageResponse<VehicleListResponse> {
        val pageable = PageRequest.of(page, size, Sort.by("name").ascending())
        val result = vehicleRepository.findWithFilters(country, vehicleType, minBR, maxBR, pageable)
        return PageResponse(
            items = result.content.map { VehicleListResponse.from(it) },
            totalElements = result.totalElements,
            totalPages = result.totalPages,
            currentPage = page,
            size = size
        )
    }

    /** 단일 차량 상세 조회 */
    fun getVehicleById(id: Long): VehicleDetailResponse {
        val vehicle = vehicleRepository.findById(id)
            .orElseThrow { NoSuchElementException("차량을 찾을 수 없습니다. id=$id") }
        return VehicleDetailResponse.from(vehicle)
    }

    /** 이름으로 차량 검색 */
    fun searchVehicles(query: String, page: Int, size: Int): PageResponse<VehicleListResponse> {
        val pageable = PageRequest.of(page, size, Sort.by("name").ascending())
        val result = vehicleRepository.searchByName(query, pageable)
        return PageResponse(
            items = result.content.map { VehicleListResponse.from(it) },
            totalElements = result.totalElements,
            totalPages = result.totalPages,
            currentPage = page,
            size = size
        )
    }

    /** DB에 저장된 국가 목록 반환 */
    fun getCountries(): List<String> = vehicleRepository.findDistinctCountries()

    /**
     * 위키에서 전체 차량 데이터를 동기화한다.
     * 기존 차량은 업데이트하고, 신규 차량은 저장한다.
     * 스케줄러와 수동 트리거 API 모두에서 호출된다.
     */
    @Transactional
    fun syncAllVehicles(): Map<String, Int> {
        var newCount = 0
        var updatedCount = 0
        var errorCount = 0

        WikiScraperService.CATEGORIES.keys.forEach { category ->
            try {
                val vehicles = wikiScraperService.fetchVehiclesByCategory(category)
                vehicles.forEach { dto ->
                    syncSingleVehicle(dto, ::fetchDetail)
                        ?.let { isNew -> if (isNew) newCount++ else updatedCount++ }
                        ?: errorCount++
                }
            } catch (e: Exception) {
                log.error("카테고리 동기화 실패 [$category]: ${e.message}")
                errorCount++
            }
        }

        log.info("동기화 완료 - 신규: $newCount, 업데이트: $updatedCount, 오류: $errorCount")
        return mapOf("new" to newCount, "updated" to updatedCount, "error" to errorCount)
    }

    // ─── 내부 메서드 ─────────────────────────────────────────────────────

    private fun fetchDetail(internalName: String) =
        wikiScraperService.fetchVehicleDetail(internalName)

    /**
     * 단일 차량을 동기화한다.
     * @return true = 신규, false = 업데이트, null = 오류
     */
    private fun syncSingleVehicle(
        dto: VehicleDto,
        detailFetcher: (String) -> VehicleDetailDto
    ): Boolean? {
        return try {
            val detail = detailFetcher(dto.internalName)
            val existing = vehicleRepository.findByInternalName(dto.internalName)

            if (existing == null) {
                // 신규 저장
                vehicleRepository.save(
                    Vehicle(
                        name = dto.name,
                        internalName = dto.internalName,
                        country = dto.country,
                        vehicleType = dto.vehicleType,
                        battleRatingArcade = detail.battleRatingArcade,
                        battleRatingRealistic = detail.battleRatingRealistic,
                        battleRatingSimulator = detail.battleRatingSimulator,
                        repairCost = detail.repairCost,
                        researchCost = detail.researchCost,
                        purchaseCost = detail.purchaseCost,
                        imageUrl = detail.imageUrl,
                        description = detail.description,
                        lastUpdated = LocalDateTime.now()
                    )
                )
                true
            } else {
                // 기존 데이터 업데이트
                existing.apply {
                    name = dto.name
                    battleRatingArcade = detail.battleRatingArcade
                    battleRatingRealistic = detail.battleRatingRealistic
                    battleRatingSimulator = detail.battleRatingSimulator
                    repairCost = detail.repairCost
                    researchCost = detail.researchCost
                    purchaseCost = detail.purchaseCost
                    imageUrl = detail.imageUrl
                    description = detail.description
                    lastUpdated = LocalDateTime.now()
                }
                vehicleRepository.save(existing)
                false
            }
        } catch (e: Exception) {
            log.error("차량 동기화 실패 [${dto.internalName}]: ${e.message}")
            null
        }
    }
}
