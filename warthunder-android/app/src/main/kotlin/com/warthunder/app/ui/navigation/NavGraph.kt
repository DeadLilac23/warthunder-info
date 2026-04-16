package com.warthunder.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.warthunder.app.ui.detail.DetailScreen
import com.warthunder.app.ui.home.HomeScreen

/**
 * 앱 내 화면 경로 정의.
 * sealed class로 타입 안전한 라우팅을 보장한다.
 */
sealed class Screen(val route: String) {
    /** 홈 화면 — 차량 목록 */
    object Home : Screen("home")

    /** 상세 화면 — vehicleId를 경로 파라미터로 전달 */
    object Detail : Screen("detail/{vehicleId}") {
        fun createRoute(vehicleId: Long) = "detail/$vehicleId"
    }
}

/**
 * 앱 전체 네비게이션 그래프.
 * Home → Detail 단방향 흐름으로 구성된다.
 */
@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        // 홈 화면 (차량 목록 + 검색 + 필터)
        composable(Screen.Home.route) {
            HomeScreen(
                onVehicleClick = { vehicleId ->
                    navController.navigate(Screen.Detail.createRoute(vehicleId))
                }
            )
        }

        // 상세 화면 (차량 전체 스펙)
        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("vehicleId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getLong("vehicleId") ?: return@composable
            DetailScreen(
                vehicleId = vehicleId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
