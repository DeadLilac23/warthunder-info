package com.warthunder.controller

import com.warthunder.dto.*
import com.warthunder.model.VehicleType
import com.warthunder.service.VehicleService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
class VehicleController(private val vehicleService: VehicleService) {

    /**
     * GET /api/vehicles
     * 차량 목록 조회 (필터 + 페이지네이션)
     *
     * @param country     국가 필터 (예: USSR, Germany)
     * @param type        차량 종류 (GROUND, AIR, NAVAL, HELICOPTER)
     * @param minBR       최소 배틀 레이팅 (리얼리스틱 기준)
     * @param maxBR       최대 배틀 레이팅
     * @param page        페이지 번호 (0부터 시작)
     * @param size        페이지 크기 (기본 20)
     */
    @GetMapping("/vehicles")
    fun getVehicles(
        @RequestParam(required = false) country: String?,
        @RequestParam(required = false) type: String?,
        @RequestParam(required = false) minBR: String?,
        @RequestParam(required = false) maxBR: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<PageResponse<VehicleListResponse>> {
        val vehicleType = type?.let { runCatching { VehicleType.valueOf(it.uppercase()) }.getOrNull() }
        val result = vehicleService.getVehicles(country, vehicleType, minBR, maxBR, page, size.coerceAtMost(100))
        return ResponseEntity.ok(result)
    }

    /**
     * GET /api/vehicles/{id}
     * 단일 차량 상세 조회
     */
    @GetMapping("/vehicles/{id}")
    fun getVehicleById(@PathVariable id: Long): ResponseEntity<VehicleDetailResponse> {
        return try {
            ResponseEntity.ok(vehicleService.getVehicleById(id))
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * GET /api/vehicles/search?q=T-34
     * 차량 이름 검색
     */
    @GetMapping("/vehicles/search")
    fun searchVehicles(
        @RequestParam q: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<Any> {
        if (q.length < 2) {
            return ResponseEntity.badRequest().body(mapOf("error" to "검색어는 2자 이상이어야 합니다."))
        }
        return ResponseEntity.ok(vehicleService.searchVehicles(q, page, size.coerceAtMost(100)))
    }

    /**
     * GET /api/vehicles/countries
     * DB에 저장된 국가 목록 반환
     */
    @GetMapping("/vehicles/countries")
    fun getCountries(): ResponseEntity<List<String>> {
        return ResponseEntity.ok(vehicleService.getCountries())
    }

    /**
     * POST /api/sync
     * 수동 데이터 동기화 트리거.
     * 위키에서 전체 차량 데이터를 다시 가져온다.
     */
    @PostMapping("/sync")
    fun syncVehicles(): ResponseEntity<Map<String, Int>> {
        val result = vehicleService.syncAllVehicles()
        return ResponseEntity.ok(result)
    }
}
