package com.klickui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween

object KlickMotion {
    const val PressDownDurationMillis = 100
    const val SurfaceEnterDurationMillis = 200

    val PressDownEasing = CubicBezierEasing(0f, 0f, 0.58f, 1f)
    val SurfaceEnterEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    fun <T> pressSpec(): TweenSpec<T> = tween(
        durationMillis = PressDownDurationMillis,
        easing = PressDownEasing,
    )

    fun <T> surfaceEnterSpec(): TweenSpec<T> = tween(
        durationMillis = SurfaceEnterDurationMillis,
        easing = SurfaceEnterEasing,
    )
}
