package com.warthunder.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.warthunder.app.data.model.VehicleDetail
import com.warthunder.app.ui.components.TypeBadge
import com.warthunder.app.ui.components.countryFlagEmoji
import com.warthunder.app.ui.theme.DarkBackground
import com.warthunder.app.ui.theme.DarkSurface
import com.warthunder.app.ui.theme.ErrorColor
import com.warthunder.app.ui.theme.GoldAccent
import com.warthunder.app.ui.theme.TextPrimary
import com.warthunder.app.ui.theme.TextSecondary

/**
 * 차량 상세 화면.
 * 풀스크린 상단 이미지와 아케이드/리얼리스틱/시뮬레이터 BR, 비용, 설명 등 전체 스펙을 표시한다.
 */
@Composable
fun DetailScreen(
    vehicleId: Long,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(vehicleId) {
        viewModel.loadVehicle(vehicleId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = GoldAccent
                )
            }

            uiState.error != null -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.error ?: "",
                        color = ErrorColor,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadVehicle(vehicleId) }) {
                        Text("다시 시도")
                    }
                }
                // 에러 상태에서도 뒤로가기 가능
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(8.dp)
                        .statusBarsPadding()
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "뒤로가기",
                        tint = TextPrimary
                    )
                }
            }

            uiState.vehicle != null -> {
                VehicleDetailContent(
                    vehicle = uiState.vehicle!!,
                    onBack = onBack
                )
            }
        }
    }
}

@Composable
private fun VehicleDetailContent(
    vehicle: VehicleDetail,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ── 상단 풀스크린 이미지 ──────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            AsyncImage(
                model = vehicle.imageUrl,
                contentDescription = vehicle.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 이미지 하단 그라데이션 (배경과 자연스럽게 이어지도록)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, DarkBackground),
                            startY = 120f
                        )
                    )
            )

            // 뒤로가기 버튼
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(8.dp)
                    .statusBarsPadding()
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "뒤로가기",
                    tint = TextPrimary
                )
            }
        }

        // ── 차량 기본 정보 ────────────────────────────────────────────────
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {

            // 차량 이름 + 타입 배지
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = vehicle.name,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                TypeBadge(vehicleType = vehicle.vehicleType)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 국가 이모지 + 국가명
            Text(
                text = "${countryFlagEmoji(vehicle.country)}  ${vehicle.country}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── 배틀 레이팅 섹션 ─────────────────────────────────────────
            SectionTitle("배틀 레이팅")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BrItem(label = "아케이드", value = vehicle.battleRatingArcade)
                    BrDivider()
                    BrItem(label = "리얼리스틱", value = vehicle.battleRatingRealistic)
                    BrDivider()
                    BrItem(label = "시뮬레이터", value = vehicle.battleRatingSimulator)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── 비용 섹션 ─────────────────────────────────────────────────
            SectionTitle("비용")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    CostItem(label = "연구비", value = vehicle.researchCost, unit = "RP")
                    HorizontalDivider(color = DarkBackground, thickness = 1.dp)
                    CostItem(label = "구매비", value = vehicle.purchaseCost, unit = "SL")
                    HorizontalDivider(color = DarkBackground, thickness = 1.dp)
                    CostItem(label = "수리비", value = vehicle.repairCost, unit = "SL")
                }
            }

            // ── 설명 섹션 (있을 때만 표시) ────────────────────────────────
            vehicle.description?.takeIf { it.isNotBlank() }?.let { desc ->
                Spacer(modifier = Modifier.height(16.dp))
                SectionTitle("설명")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/** 섹션 제목 (골드 텍스트) */
@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            color = GoldAccent,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        ),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

/** 배틀 레이팅 항목 (값 + 레이블) */
@Composable
private fun BrItem(label: String, value: String?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value ?: "-",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = GoldAccent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/** BR 항목 사이 세로 구분선 */
@Composable
private fun BrDivider() {
    Box(
        modifier = Modifier
            .height(40.dp)
            .padding(horizontal = 4.dp)
            .background(DarkBackground)
    ) {
        HorizontalDivider(
            modifier = Modifier
                .height(40.dp)
                .padding(start = 1.dp),
            color = TextSecondary.copy(alpha = 0.3f)
        )
    }
}

/** 비용 항목 (레이블 + 값 + 단위) */
@Composable
private fun CostItem(label: String, value: Int?, unit: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = if (value != null) "%,d $unit".format(value) else "-",
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Medium
        )
    }
}
