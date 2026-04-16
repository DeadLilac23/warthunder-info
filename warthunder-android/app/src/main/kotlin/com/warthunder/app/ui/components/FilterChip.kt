package com.warthunder.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.warthunder.app.ui.theme.DarkSurface
import com.warthunder.app.ui.theme.GoldAccent
import com.warthunder.app.ui.theme.TextSecondary

/**
 * 가로 스크롤 필터 칩 행.
 * 항상 "전체" 옵션을 첫 번째로 표시하며,
 * 선택된 항목은 골드 강조색으로 하이라이트된다.
 * 선택된 항목을 다시 클릭하면 선택이 해제된다.
 */
@Composable
fun FilterChipRow(
    options: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 전체 선택 칩
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text("전체") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = GoldAccent.copy(alpha = 0.2f),
                selectedLabelColor = GoldAccent,
                containerColor = DarkSurface,
                labelColor = TextSecondary
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected == null,
                selectedBorderColor = GoldAccent.copy(alpha = 0.5f),
                borderColor = TextSecondary.copy(alpha = 0.3f)
            )
        )

        // 옵션별 칩
        options.forEach { option ->
            val isSelected = selected == option
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(if (isSelected) null else option) },
                label = { Text(option) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldAccent.copy(alpha = 0.2f),
                    selectedLabelColor = GoldAccent,
                    containerColor = DarkSurface,
                    labelColor = TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    selectedBorderColor = GoldAccent.copy(alpha = 0.5f),
                    borderColor = TextSecondary.copy(alpha = 0.3f)
                )
            )
        }
    }
}
