package com.warthunder.model

import jakarta.persistence.*
import java.time.LocalDateTime

/** 차량 종류 */
enum class VehicleType {
    GROUND,      // 지상군 (전차, 장갑차 등)
    AIR,         // 항공기
    NAVAL,       // 함선
    HELICOPTER   // 헬리콥터
}

/**
 * 워 썬더 차량 JPA 엔티티.
 * 위키에서 스크래핑한 데이터를 저장하며, 게임 모드별 BR은 별도 필드로 관리한다.
 */
@Entity
@Table(
    name = "vehicle",
    indexes = [
        Index(name = "idx_vehicle_country", columnList = "country"),
        Index(name = "idx_vehicle_type", columnList = "vehicle_type"),
        Index(name = "idx_vehicle_name", columnList = "name")
    ]
)
class Vehicle(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    /** 표시용 이름 (예: "T-34 (1942)") */
    @Column(nullable = false)
    var name: String,

    /** 위키 내부 페이지명 (API 호출 키) */
    @Column(nullable = false, unique = true)
    var internalName: String,

    /** 국가 코드 (예: "USSR", "Germany", "USA") */
    @Column(nullable = false, length = 50)
    var country: String,

    /** 차량 종류 */
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false)
    var vehicleType: VehicleType,

    /** 아케이드 배틀 레이팅 (예: "5.7") */
    @Column(length = 10)
    var battleRatingArcade: String? = null,

    /** 리얼리스틱 배틀 레이팅 */
    @Column(length = 10)
    var battleRatingRealistic: String? = null,

    /** 시뮬레이터 배틀 레이팅 */
    @Column(length = 10)
    var battleRatingSimulator: String? = null,

    /** 수리비 (실버 라이온) */
    var repairCost: Int? = null,

    /** 연구비 (리서치 포인트) */
    var researchCost: Int? = null,

    /** 구매비 (실버 라이온) */
    var purchaseCost: Int? = null,

    /** 차고 이미지 URL */
    @Column(length = 500)
    var imageUrl: String? = null,

    /** 차량 간략 설명 */
    @Column(columnDefinition = "TEXT")
    var description: String? = null,

    /** 마지막 위키 데이터 갱신 시각 */
    var lastUpdated: LocalDateTime = LocalDateTime.now()
)
