package com.warthunder.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

@Configuration
class WebClientConfig {

    /**
     * 워 썬더 위키 API 호출용 WebClient.
     * baseUrl을 위키 도메인으로 고정해 서비스에서 경로만 지정하면 된다.
     */
    @Bean
    fun wikiWebClient(): WebClient {
        return WebClient.builder()
            .baseUrl("https://wiki.warthunder.com")
            .defaultHeader("User-Agent", "WarThunderInfoBot/1.0")
            .codecs { it.defaultCodecs().maxInMemorySize(10 * 1024 * 1024) } // 10MB
            .build()
    }
}
