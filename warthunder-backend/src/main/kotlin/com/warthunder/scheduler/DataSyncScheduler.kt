package com.warthunder.scheduler

import com.warthunder.service.VehicleService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * 워 썬더 위키 데이터 자동 동기화 스케줄러.
 * 매일 새벽 3시에 실행되어 위키의 최신 차량 정보를 DB에 반영한다.
 */
@Component
class DataSyncScheduler(private val vehicleService: VehicleService) {

    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * 매일 새벽 3시 정각 실행 (cron: 초 분 시 일 월 요일)
     * 서버 타임존 기준이므로 운영 환경에서는 application.yml의 spring.jackson.time-zone을 확인할 것.
     */
    @Scheduled(cron = "0 0 3 * * *")
    fun scheduledSync() {
        log.info("[스케줄러] 위키 데이터 동기화 시작 - ${LocalDateTime.now()}")

        try {
            val result = vehicleService.syncAllVehicles()
            log.info("[스케줄러] 동기화 완료 - 신규: ${result["new"]}, 업데이트: ${result["updated"]}, 오류: ${result["error"]}")
        } catch (e: Exception) {
            log.error("[스케줄러] 동기화 중 예외 발생: ${e.message}", e)
        }
    }
}
