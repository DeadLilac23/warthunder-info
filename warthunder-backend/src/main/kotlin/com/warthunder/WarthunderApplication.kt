package com.warthunder

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling // DataSyncScheduler 스케줄러 활성화
class WarthunderApplication

fun main(args: Array<String>) {
    runApplication<WarthunderApplication>(*args)
}
