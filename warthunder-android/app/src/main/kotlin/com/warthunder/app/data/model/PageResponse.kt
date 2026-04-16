package com.warthunder.app.data.model

/**
 * 페이지네이션 공통 응답 래퍼.
 * 백엔드 PageResponse<T> DTO와 매핑된다.
 * items: 현재 페이지의 항목 목록
 * totalElements: 전체 항목 수
 * totalPages: 전체 페이지 수
 * currentPage: 현재 페이지 번호 (0-based)
 */
data class PageResponse<T>(
    val items: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val currentPage: Int,
    val size: Int
)
