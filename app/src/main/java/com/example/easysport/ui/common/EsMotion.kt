package com.example.easysport.ui.common

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry

/**
 * Hệ thống chuyển động thống nhất cho EasySport:
 * - Đường cong gia tốc mềm mại (Emphasized / FastOutSlowIn) kết hợp spring vật lý không nảy giật.
 * - Chuyển tab đồng cấp: cross-fade mượt giữ thanh điều hướng dưới đáy đứng yên ổn định.
 * - Đẩy sang màn hình chi tiết / quay lại: trượt ngang toàn khung có parallax êm mượt.
 */
object EsMotion {
    val SmoothEasing = CubicBezierEasing(0.22f, 0.0f, 0.0f, 1.0f)
    const val TAB_DURATION_MS = 240
    const val PUSH_DURATION_MS = 360
    const val POP_DURATION_MS = 320

    private val pushOffsetSpring = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 380f,
    )

    private val popOffsetSpring = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 400f,
    )

    private val TAB_ROUTE_PREFIXES = listOf("home", "map", "news", "account")

    fun isTabRoute(route: String?): Boolean {
        if (route == null) return false
        return TAB_ROUTE_PREFIXES.any { prefix ->
            route == prefix || route.startsWith("$prefix?")
        }
    }

    fun isBottomTabTransition(
        initialRoute: String?,
        targetRoute: String?,
    ): Boolean = isTabRoute(initialRoute) && isTabRoute(targetRoute)

    fun tabEnter(): EnterTransition =
        fadeIn(tween(TAB_DURATION_MS, easing = FastOutSlowInEasing))

    fun tabExit(): ExitTransition =
        fadeOut(tween(180, easing = FastOutSlowInEasing))

    fun pushEnter(): EnterTransition =
        slideInHorizontally(
            animationSpec = pushOffsetSpring,
            initialOffsetX = { fullWidth -> (fullWidth * 0.92f).toInt() }
        ) + fadeIn(tween(240, easing = SmoothEasing), initialAlpha = 0.65f)

    fun pushExit(): ExitTransition =
        slideOutHorizontally(
            animationSpec = pushOffsetSpring,
            targetOffsetX = { fullWidth -> -(fullWidth * 0.22f).toInt() }
        ) + fadeOut(tween(280, easing = SmoothEasing), targetAlpha = 0.92f)

    fun popEnter(): EnterTransition =
        slideInHorizontally(
            animationSpec = popOffsetSpring,
            initialOffsetX = { fullWidth -> -(fullWidth * 0.22f).toInt() }
        ) + fadeIn(tween(240, easing = SmoothEasing), initialAlpha = 0.92f)

    fun popExit(): ExitTransition =
        slideOutHorizontally(
            animationSpec = popOffsetSpring,
            targetOffsetX = { fullWidth -> fullWidth }
        ) + fadeOut(tween(260, delayMillis = 40, easing = FastOutSlowInEasing))

    fun navEnter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition {
        return if (isBottomTabTransition(scope.initialState.destination.route, scope.targetState.destination.route)) {
            tabEnter()
        } else {
            pushEnter()
        }
    }

    fun navExit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition {
        return if (isBottomTabTransition(scope.initialState.destination.route, scope.targetState.destination.route)) {
            tabExit()
        } else {
            pushExit()
        }
    }

    fun navPopEnter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition {
        return if (isBottomTabTransition(scope.initialState.destination.route, scope.targetState.destination.route)) {
            tabEnter()
        } else {
            popEnter()
        }
    }

    fun navPopExit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition {
        return if (isBottomTabTransition(scope.initialState.destination.route, scope.targetState.destination.route)) {
            tabExit()
        } else {
            popExit()
        }
    }

    fun <T> directionalSlide(forward: Boolean): ContentTransform {
        val slideSpec = spring<IntOffset>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 420f,
        )
        val enter = slideInHorizontally(
            animationSpec = slideSpec,
            initialOffsetX = { w -> if (forward) (w * 0.24f).toInt() else -(w * 0.24f).toInt() }
        ) + fadeIn(tween(220, easing = FastOutSlowInEasing))
        val exit = slideOutHorizontally(
            animationSpec = slideSpec,
            targetOffsetX = { w -> if (forward) -(w * 0.14f).toInt() else (w * 0.14f).toInt() }
        ) + fadeOut(tween(180, easing = FastOutSlowInEasing))
        return enter togetherWith exit
    }

    fun crossFadeTransform(): ContentTransform =
        fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith
            fadeOut(tween(170, easing = FastOutSlowInEasing))

    val badgeSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
}
