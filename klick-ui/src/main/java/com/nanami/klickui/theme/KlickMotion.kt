package com.nanami.klickui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween

object KlickMotion {
    const val StateSwitchDurationMillis = 80
    const val PressPulseDurationMillis = 70
    const val PressDownDurationMillis = 100
    const val PressReleaseDurationMillis = 100
    const val NavItemPressDurationMillis = 100
    const val SurfaceExitDurationMillis = 150
    const val ModalExitDurationMillis = 150
    const val TabSwitchDurationMillis = 160
    const val NavPillSlideDurationMillis = 180
    const val NavDockSlideDurationMillis = 180
    const val PageExitDurationMillis = 180
    const val SurfaceEnterDurationMillis = 200
    const val ModalEnterDurationMillis = 200
    const val ThemeTransitionDurationMillis = 220
    const val PageEnterDurationMillis = 240
    const val ThemeRevealDurationMillis = 420

    val StandardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val SnappyBrakeEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    fun <T> pressDownSpec(): TweenSpec<T> = tween(
        durationMillis = PressDownDurationMillis,
        easing = StandardEasing,
    )

    fun <T> pressReleaseSpec(): TweenSpec<T> = tween(
        durationMillis = PressReleaseDurationMillis,
        easing = SnappyBrakeEasing,
    )

    fun <T> pressSpec(pressed: Boolean): TweenSpec<T> =
        if (pressed) pressDownSpec() else pressReleaseSpec()

    fun <T> stateSwitchSpec(): TweenSpec<T> = tween(
        durationMillis = StateSwitchDurationMillis,
        easing = StandardEasing,
    )

    fun <T> surfaceEnterSpec(): TweenSpec<T> = tween(
        durationMillis = SurfaceEnterDurationMillis,
        easing = StandardEasing,
    )

    fun <T> surfaceExitSpec(): TweenSpec<T> = tween(
        durationMillis = SurfaceExitDurationMillis,
        easing = StandardEasing,
    )

    fun <T> modalEnterSpec(): TweenSpec<T> = tween(
        durationMillis = ModalEnterDurationMillis,
        easing = SnappyBrakeEasing,
    )

    fun <T> modalExitSpec(): TweenSpec<T> = tween(
        durationMillis = ModalExitDurationMillis,
        easing = StandardEasing,
    )

    fun <T> navPillSlideSpec(): TweenSpec<T> = tween(
        durationMillis = NavPillSlideDurationMillis,
        easing = SnappyBrakeEasing,
    )

    fun <T> navItemPressSpec(): TweenSpec<T> = tween(
        durationMillis = NavItemPressDurationMillis,
        easing = StandardEasing,
    )

    fun <T> navDockSlideSpec(): TweenSpec<T> = tween(
        durationMillis = NavDockSlideDurationMillis,
        easing = StandardEasing,
    )

    fun <T> pageEnterSpec(): TweenSpec<T> = tween(
        durationMillis = PageEnterDurationMillis,
        easing = SnappyBrakeEasing,
    )

    fun <T> pageExitSpec(): TweenSpec<T> = tween(
        durationMillis = PageExitDurationMillis,
        easing = StandardEasing,
    )

    fun <T> tabSwitchSpec(): TweenSpec<T> = tween(
        durationMillis = TabSwitchDurationMillis,
        easing = SnappyBrakeEasing,
    )

    fun <T> themeTransitionSpec(): TweenSpec<T> = tween(
        durationMillis = ThemeTransitionDurationMillis,
        easing = StandardEasing,
    )

    fun <T> themeRevealSpec(): TweenSpec<T> = tween(
        durationMillis = ThemeRevealDurationMillis,
        easing = SnappyBrakeEasing,
    )
}
