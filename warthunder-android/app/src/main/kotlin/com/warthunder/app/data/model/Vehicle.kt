package com.warthunder.app.data.model

/**
 * 차량 목록 조회용 데이터 모델.
 * 백엔드 VehicleListResponse DTO와 1:1 매핑된다.
 * 목록 화면에서는 카드 표시에 필요한 핵심 필드만 포함한다.
 */
data class VehicleListItem(
    val id: Long,
    val name: String,
    val internalName: String,
    val country: String,
    val vehicleType: String,            // GROUND, AIR, NAVAL, HELICOPTER
    val battleRatingRealistic: String?, // 리얼리스틱 BR — 카드에서 표시
    val repairCost: Int?,
    val imageUrl: String?
)

/**
 * 차량 상세 조회용 데이터 모델.
 * 백엔드 VehicleDetailResponse DTO와 1:1 매핑된다.
 * 상세 화면에서 모든 스펙을 표시한다.
 */
data class VehicleDetail(
    val id: Long,
    val name: String,
    val internalName: String,
    val country: String,
    val vehicleType: String,
    val battleRatingArcade: String?,     // 아케이드 BR
    val battleRatingRealistic: String?,  // 리얼리스틱 BR
    val battleRatingSimulator: String?,  // 시뮬레이터 BR
    val repairCost: Int?,
    val researchCost: Int?,
    val purchaseCost: Int?,
    val imageUrl: String?,
    val description: String?,
    val lastUpdated: String
)
