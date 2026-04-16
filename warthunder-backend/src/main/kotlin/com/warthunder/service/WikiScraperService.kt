package com.warthunder.service

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.warthunder.dto.VehicleDetailDto
import com.warthunder.dto.VehicleDto
import com.warthunder.model.VehicleType
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Mono

/**
 * 워 썬더 공식 위키(wiki.warthunder.com)에서 데이터를 스크래핑하는 서비스.
 * MediaWiki API(/api.php)를 사용하며 카테고리 목록과 페이지 인포박스를 파싱한다.
 */
@Service
class WikiScraperService(
    private val wikiWebClient: WebClient,
    private val objectMapper: ObjectMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)

    companion object {
        /** 스크래핑 대상 카테고리 → (국가, 차량 종류) 매핑 */
        val CATEGORIES: Map<String, Pair<String, VehicleType>> = mapOf(
            "USSR_ground_vehicles"    to ("USSR"    to VehicleType.GROUND),
            "Germany_ground_vehicles" to ("Germany" to VehicleType.GROUND),
            "USA_ground_vehicles"     to ("USA"     to VehicleType.GROUND),
            "Britain_ground_vehicles" to ("Britain" to VehicleType.GROUND),
            "Japan_ground_vehicles"   to ("Japan"   to VehicleType.GROUND),
            "France_ground_vehicles"  to ("France"  to VehicleType.GROUND),
            "Italy_ground_vehicles"   to ("Italy"   to VehicleType.GROUND),
            "Sweden_ground_vehicles"  to ("Sweden"  to VehicleType.GROUND),
            "China_ground_vehicles"   to ("China"   to VehicleType.GROUND),
            "Israel_ground_vehicles"  to ("Israel"  to VehicleType.GROUND),
            "USSR_aircraft"           to ("USSR"    to VehicleType.AIR),
            "Germany_aircraft"        to ("Germany" to VehicleType.AIR),
            "USA_aircraft"            to ("USA"     to VehicleType.AIR),
            "Britain_aircraft"        to ("Britain" to VehicleType.AIR),
            "Japan_aircraft"          to ("Japan"   to VehicleType.AIR),
            "USSR_helicopters"        to ("USSR"    to VehicleType.HELICOPTER),
            "Germany_helicopters"     to ("Germany" to VehicleType.HELICOPTER),
            "USA_helicopters"         to ("USA"     to VehicleType.HELICOPTER),
        )
    }

    /**
     * 카테고리에 속한 차량 목록을 위키 API로 가져온다.
     * cmcontinue를 활용해 500개 제한을 넘어 전체 목록을 수집한다.
     */
    fun fetchVehiclesByCategory(category: String): List<VehicleDto> {
        val (country, vehicleType) = CATEGORIES[category]
            ?: run {
                log.warn("알 수 없는 카테고리: $category")
                return emptyList()
            }

        val result = mutableListOf<VehicleDto>()
        var continueToken: String? = null

        // 페이지가 있는 동안 계속 조회 (cmcontinue 방식)
        do {
            val params = buildMap {
                put("action", "query")
                put("list", "categorymembers")
                put("cmtitle", "Category:$category")
                put("cmlimit", "500")
                put("cmtype", "page")
                put("format", "json")
                continueToken?.let { put("cmcontinue", it) }
            }

            val response = callApi(params) ?: break

            val members = response.path("query").path("categorymembers")
            members.forEach { member ->
                val title = member.path("title").asText()
                if (title.isNotBlank()) {
                    result.add(
                        VehicleDto(
                            name = title,
                            internalName = title,
                            country = country,
                            vehicleType = vehicleType
                        )
                    )
                }
            }

            // 다음 페이지 토큰 확인
            continueToken = response.path("continue").path("cmcontinue").asText()
                .takeIf { it.isNotBlank() }

        } while (continueToken != null)

        log.info("카테고리 [$category] 차량 ${result.size}개 수집")
        return result
    }

    /**
     * 차량 위키 페이지에서 인포박스 데이터를 파싱해 상세 정보를 반환한다.
     * 위키텍스트를 HTML로 파싱한 후 주요 수치를 정규식으로 추출한다.
     */
    fun fetchVehicleDetail(title: String): VehicleDetailDto {
        val params = mapOf(
            "action" to "parse",
            "page" to title,
            "prop" to "wikitext|images",
            "format" to "json"
        )

        val response = callApi(params)
        val wikitext = response?.path("parse")?.path("wikitext")?.path("*")?.asText() ?: ""

        // 이미지 목록에서 첫 번째 JPG/PNG 이미지를 대표 이미지로 사용
        val images = response?.path("parse")?.path("images")
        val imageUrl = images?.firstOrNull { node ->
            val name = node.asText()
            name.endsWith(".jpg", true) || name.endsWith(".png", true)
        }?.asText()?.let { buildImageUrl(it) }

        return VehicleDetailDto(
            internalName = title,
            battleRatingArcade = extractBR(wikitext, "ab"),
            battleRatingRealistic = extractBR(wikitext, "rb"),
            battleRatingSimulator = extractBR(wikitext, "sb"),
            repairCost = extractInt(wikitext, "repair_cost"),
            researchCost = extractInt(wikitext, "research_cost"),
            purchaseCost = extractInt(wikitext, "purchase_cost"),
            imageUrl = imageUrl,
            description = extractDescription(wikitext)
        )
    }

    // ─── 내부 유틸 ────────────────────────────────────────────────────────

    /** 위키 API를 호출하고 JSON 응답을 JsonNode로 반환한다 */
    private fun callApi(params: Map<String, String>): JsonNode? {
        return try {
            val uri = buildUri(params)
            wikiWebClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono<String>()
                .block()
                ?.let { objectMapper.readTree(it) }
        } catch (e: Exception) {
            log.error("위키 API 호출 실패: ${e.message}")
            null
        }
    }

    /** 쿼리 파라미터 맵을 URI 쿼리 스트링으로 변환 */
    private fun buildUri(params: Map<String, String>): String {
        val query = params.entries.joinToString("&") { (k, v) ->
            "${encode(k)}=${encode(v)}"
        }
        return "/api.php?$query"
    }

    private fun encode(s: String) = java.net.URLEncoder.encode(s, "UTF-8")

    /** 위키텍스트에서 배틀 레이팅을 추출한다 (예: |ab = 5.7) */
    private fun extractBR(wikitext: String, mode: String): String? {
        val regex = Regex("""[|\s]${mode}\s*=\s*([0-9]+\.[0-9])""")
        return regex.find(wikitext)?.groupValues?.get(1)
    }

    /** 위키텍스트에서 정수형 수치를 추출한다 */
    private fun extractInt(wikitext: String, key: String): Int? {
        val regex = Regex("""[|\s]${key}\s*=\s*([0-9]+)""")
        return regex.find(wikitext)?.groupValues?.get(1)?.toIntOrNull()
    }

    /** 위키텍스트 서두에서 설명 문단을 추출한다 */
    private fun extractDescription(wikitext: String): String? {
        // 인포박스 이후 첫 번째 일반 텍스트 문단
        val afterInfobox = wikitext.substringAfter("}}").trimStart()
        val firstParagraph = afterInfobox.lines()
            .firstOrNull { it.length > 50 && !it.startsWith("=") && !it.startsWith("{") }
        return firstParagraph?.replace(Regex("""['\[|\]]+"""), "")?.trim()
    }

    /** 위키 이미지 파일명을 실제 접근 가능한 URL로 변환 */
    private fun buildImageUrl(filename: String): String {
        val encoded = filename.replace(" ", "_")
        return "https://wiki.warthunder.com/images/$encoded"
    }
}
