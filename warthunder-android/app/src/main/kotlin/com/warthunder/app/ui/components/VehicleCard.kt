package com.warthunder.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.warthunder.app.data.model.VehicleListItem
import com.warthunder.app.ui.theme.DarkSurface
import com.warthunder.app.ui.theme.GoldAccent
import com.warthunder.app.ui.theme.TypeAir
import com.warthunder.app.ui.theme.TypeGround
import com.warthunder.app.ui.theme.TypeHelicopter
import com.warthunder.app.ui.theme.TypeNaval
import com.warthunder.app.ui.theme.TextSecondary

/**
 * 차량 목록 카드 컴포넌트.
 * 16:9 비율 이미지, 차량 이름, 국가 이모지, 리얼리스틱 BR, 타입 배지를 표시한다.
 */
@Composable
fun VehicleCard(
    vehicle: VehicleListItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // 차량 이미지 — 16:9 비율 고정
            AsyncImage(
                model = vehicle.imageUrl,
                contentDescription = vehicle.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(10.dp)) {
                // 차량 이름
                Text(
                    text = vehicle.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 국가 이모지 + 리얼리스틱 BR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = countryFlagEmoji(vehicle.country),
                        style = MaterialTheme.typography.bodySmall
                    )
                    vehicle.battleRatingRealistic?.let {
                        Text(
                            text = "BR $it",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 차량 타입 배지
                TypeBadge(vehicleType = vehicle.vehicleType)
            }
        }
    }
}

/**
 * 차량 타입 배지.
 * 타입별로 다른 색상을 반투명 배경에 표시한다.
 */
@Composable
fun TypeBadge(vehicleType: String, modifier: Modifier = Modifier) {
    val (label, color) = when (vehicleType.uppercase()) {
        "GROUND"     -> "지상" to TypeGround
        "AIR"        -> "항공" to TypeAir
        "NAVAL"      -> "함선" to TypeNaval
        "HELICOPTER" -> "헬기" to TypeHelicopter
        else         -> vehicleType to TextSecondary
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.2f),
        contentColor = color
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

/**
 * 국가 코드를 국기 이모지로 변환.
 * 백엔드 country 필드 값 기준으로 매핑한다.
 */
fun countryFlagEmoji(country: String): String = when (country.uppercase()) {
    "USSR", "RUSSIA"       -> "🇷🇺"
    "USA"                  -> "🇺🇸"
    "GERMANY"              -> "🇩🇪"
    "UK", "GREAT BRITAIN"  -> "🇬🇧"
    "JAPAN"                -> "🇯🇵"
    "CHINA"                -> "🇨🇳"
    "FRANCE"               -> "🇫🇷"
    "ITALY"                -> "🇮🇹"
    "SWEDEN"               -> "🇸🇪"
    "ISRAEL"               -> "🇮🇱"
    else                   -> "🏳️"
}
