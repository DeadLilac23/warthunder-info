package com.warthunder.dto

import com.warthunder.model.Vehicle
import com.warthunder.model.VehicleType
import java.time.LocalDateTime

// ── 위키 스크래핑 결과를 담는 내부 DTO ─────────────────────────────────────

/** 카테고리 조회 시 반환되는 차량 기본 정보 */
data class VehicleDto(
    val name: String,
    val internalName: String,
    val country: String,
    val vehicleType: VehicleType
)

/** 차량 상세 정보 (위키 인포박스 파싱 결과) */
data class VehicleDetailDto(
    val internalName: String,
    val battleRatingArcade: String?,
    val battleRatingRealistic: String?,
    val battleRatingSimulator: String?,
    val repairCost: Int?,
    val researchCost: Int?,
    val purchaseCost: Int?,
    val imageUrl: String?,
    val description: String?
)

// ── REST API 응답 DTO ──────────────────────────────────────────────────────

/** 목록 조회용 응답 (가벼운 필드만 포함) */
data class VehicleListResponse(
    val id: Long,
    val name: String,
    val internalName: String,
    val country: String,
    val vehicleType: VehicleType,
    val battleRatingRealistic: String?,
    val repairCost: Int?,
    val imageUrl: String?
) {
    companion object {
        fun from(v: Vehicle) = VehicleListResponse(
            id = v.id,
            name = v.name,
            internalName = v.internalName,
            country = v.country,
            vehicleType = v.vehicleType,
            battleRatingRealistic = v.battleRatingRealistic,
            repairCost = v.repairCost,
            imageUrl = v.imageUrl
        )
    }
}

/** 상세 조회용 응답 (전체 필드) */
data class VehicleDetailResponse(
    val id: Long,
    val name: String,
    val internalName: String,
    val country: String,
    val vehicleType: VehicleType,
    val battleRatingArcade: String?,
    val battleRatingRealistic: String?,
    val battleRatingSimulator: String?,
    val repairCost: Int?,
    val researchCost: Int?,
    val purchaseCost: Int?,
    val imageUrl: String?,
    val description: String?,
    val lastUpdated: LocalDateTime
) {
    companion object {
        fun from(v: Vehicle) = VehicleDetailResponse(
            id = v.id,
            name = v.name,
            internalName = v.internalName,
            country = v.country,
            vehicleType = v.vehicleType,
            battleRatingArcade = v.battleRatingArcade,
            battleRatingRealistic = v.battleRatingRealistic,
            battleRatingSimulator = v.battleRatingSimulator,
            repairCost = v.repairCost,
            researchCost = v.researchCost,
            purchaseCost = v.purchaseCost,
            imageUrl = v.imageUrl,
            description = v.description,
            lastUpdated = v.lastUpdated
        )
    }
}

/** 공통 페이지네이션 래퍼 */
data class PageResponse<T>(
    val items: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val currentPage: Int,
    val size: Int
)
