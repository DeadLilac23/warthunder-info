package com.warthunder.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.warthunder.app.ui.navigation.NavGraph
import com.warthunder.app.ui.theme.WarthunderTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 앱 진입점 Activity.
 * @AndroidEntryPoint로 Hilt 주입을 활성화하고,
 * enableEdgeToEdge()로 전체 화면 레이아웃을 설정한다.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WarthunderTheme {
                NavGraph()
            }
        }
    }
}
