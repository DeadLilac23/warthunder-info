package com.warthunder.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.warthunder.app.ui.theme.DarkSurfaceVariant
import com.warthunder.app.ui.theme.GoldAccent
import com.warthunder.app.ui.theme.TextPrimary
import com.warthunder.app.ui.theme.TextSecondary

/**
 * 워 썬더 스타일 검색바.
 * 2자 이상 입력 시 HomeViewModel이 디바운스(300ms) 후 검색 API를 호출한다.
 * X 버튼으로 검색어를 초기화하면 일반 목록으로 복귀한다.
 */
@Composable
fun WarthunderSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(text = "차량 검색... (2자 이상)", color = TextSecondary)
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "검색",
                tint = GoldAccent
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "검색어 초기화",
                        tint = TextSecondary
                    )
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = GoldAccent,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor   = DarkSurfaceVariant,
            unfocusedContainerColor = DarkSurfaceVariant,
            cursorColor          = GoldAccent,
            focusedTextColor     = TextPrimary,
            unfocusedTextColor   = TextPrimary
        )
    )
}
