package com.warthunder.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * 워 썬더 다크 컬러 스킴.
 * Material3 darkColorScheme을 기반으로 앱 고유 색상을 적용한다.
 */
private val WarthunderDarkColorScheme = darkColorScheme(
    primary          = GoldAccent,
    onPrimary        = DarkBackground,
    secondary        = GoldVariant,
    onSecondary      = DarkBackground,
    background       = DarkBackground,
    onBackground     = TextPrimary,
    surface          = DarkSurface,
    onSurface        = TextPrimary,
    surfaceVariant   = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error            = ErrorColor,
    onError          = TextPrimary
)

/**
 * 앱 전체 Compose 테마.
 * 시스템 다크/라이트 모드와 무관하게 항상 다크 테마를 적용한다.
 */
@Composable
fun WarthunderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarthunderDarkColorScheme,
        typography  = Typography,
        content     = content
    )
}
