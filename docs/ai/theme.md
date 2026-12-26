# KlickUI — Theme & Tokens (`com.nanami.klickui.theme`)

## Token Quick Reference

| Entry | Key Fields / Helpers | Default / Notes |
| :--- | :--- | :--- |
| `KlickTheme.colors` | `canvas`, `surface`, `surfaceSubtle`, `surfaceElevated`, `disabledContainer`, `onSurface`, `onSurfaceMuted`, `onSurfaceDisabled`, `primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`, `inverseSurface`, `onInverseSurface`, `outline`, `outlineStrong`, `outlineAccent`, `outlineFocus`, `outlineDisabled`, `divider`, `shadow`, `scrim`, `error`, `onError`, `accents`, `isDark`, `isAmoled`, `accentStyle` | OKLCH-derived; helpers: `accent(KlickAccent)`, `contentColorFor(bg)`, `badgeIconColorFor(bg)`, `borderColorFor(bg)`, `isAccentColor(color)` |
| `KlickTheme.colors.accents` | `yellow`, `coral`, `mint`, `blue`, `purple`, `electricPurple` | Use `mint`=success, `yellow`=warning, `blue`=info, `error`/`coral`=error (`KlickColors` has no `success`/`warning`/`info` fields) |
| `KlickTheme.typography` | `headlineLarge` (28sp), `headlineLargeMobile` (22sp), `headlineMedium` (17sp), `titleMedium` (15sp), `labelLarge` (14sp), `labelMedium` (13sp), `bodyMedium` (14sp), `labelSmall` (12sp) | Factory: `klickTypography(fontFamily)` |
| `KlickTheme.shapes` | `small` (10.dp), `medium` (14.dp), `large` (18.dp), `pill` (999.dp) | `CornerBasedShape` |
| `KlickTheme.spacing` | `gutterXs` (4), `gutterSm` (8), `gutterMd` (12), `gutterLg` (16), `gutterXl` (24), `pageMargin` (16), `section` (24) | All `Dp` |
| `KlickTheme.elevation` | `borderWidth` (1.5.dp), `shadowOffset`, `pressTranslation`, `searchFocusTranslation` | Light: `2.dp` offsets; Dark: `3.dp` offsets (`klickLightElevation()` / `klickDarkElevation()`) |
| `KlickTheme.spec` | `seed`, `brand`, `canvasTint`, `accentStyle`, `resolveColors(darkTheme, amoled)` | `KlickThemeSpec.Default` = brand `#FFE14D`, `canvasTint = null`, `Standard` |
| `KlickMotion` | `StandardEasing`, `SnappyBrakeEasing`, `*DurationMillis`, `*Spec()` | Mechanical tweens only (80–420ms), no overshoot springs |

### Disambiguation
- **`KlickAccentStyle`**: `Standard` (vivid Neo-Brutalist accents) vs `Soft` (desaturated pastel harmony) vs `Monochrome` (achromatic high-contrast ink).
- **`animateThemeChanges` vs `KlickThemeRevealHost`**:
  - Use `KlickTheme(animateThemeChanges = true)` (default) when switching theme/palette **without** `KlickThemeRevealHost` (smooth 220ms color/elevation crossfade).
  - Use `KlickTheme(animateThemeChanges = false)` **with** `KlickThemeRevealHost` so the new theme renders immediately behind the expanding circular snapshot mask.
- **`KlickAccent` vs `Color`**: Prefer `KlickAccent` (`Primary`, `Yellow`, `Coral`, `Mint`, `Blue`, `Purple`, `ElectricPurple`) on components accepting `accent`; call `accent.resolve(KlickTheme.colors)` when a raw `Color` is required (e.g., `KlickSlider.activeTrackColor`).

---

## Minimal Compilable Usage

### 1. Basic Root Theme + Custom Brand Seed
```kotlin
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.nanami.klickui.theme.KlickAccentStyle
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.KlickThemeSpec

@Composable
fun AppRoot(darkTheme: Boolean = isSystemInDarkTheme(), amoled: Boolean = false, content: @Composable () -> Unit) {
    val spec = remember {
        KlickThemeSpec(brand = Color(0xFF3A86FF), canvasTint = Color(0xFF3A86FF), accentStyle = KlickAccentStyle.Standard)
    }
    KlickTheme(spec = spec, darkTheme = darkTheme, amoled = amoled, content = content)
}
```

### 2. Circular Theme Reveal (`KlickThemeRevealHost` + `klickRevealOrigin`)
```kotlin
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.nanami.klickui.components.controls.KlickIconButton
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme
import com.nanami.klickui.theme.KlickThemeRevealHost
import com.nanami.klickui.theme.klickRevealOrigin
import com.nanami.klickui.theme.rememberKlickRevealOriginAnchor
import com.nanami.klickui.theme.rememberKlickThemeRevealState

@Composable
fun RevealThemeDemo() {
    var darkTheme by remember { mutableStateOf(false) }
    val revealState = rememberKlickThemeRevealState()
    val buttonOrigin = rememberKlickRevealOriginAnchor()

    KlickTheme(darkTheme = darkTheme, animateThemeChanges = false) {
        KlickThemeRevealHost(state = revealState) {
            KlickIconButton(
                icon = KlickIcons.Palette,
                contentDescription = "Toggle theme",
                modifier = Modifier.klickRevealOrigin(buttonOrigin),
                onClick = { revealState.toggleTheme(anchor = buttonOrigin) { darkTheme = !darkTheme } },
            )
        }
    }
}
```

---

## Do / Don't Pitfalls

- **DO** set `animateThemeChanges = false` on `KlickTheme` whenever wrapping content in `KlickThemeRevealHost`; otherwise colors slowly crossfade after the circular reveal finishes.
- **DO** use `revealState.isRevealing && !revealState.hasRevealReachedTop` to delay flipping system status-bar light/dark icon polarity until the reveal circle reaches the top edge (prevents early status-bar flicker).
- **DO** check `KlickTheme.colors.contentColorFor(bg)` and `KlickTheme.colors.borderColorFor(bg)` when coloring custom containers; `KlickColorEngine` computes contrast-safe ink for light, dark, and AMOLED themes.
- **DON'T** expect `amoled = true` to affect light mode — `isAmoled` is `darkTheme && amoled` (pure `#000000` canvas only in dark mode).
- **DON'T** write `KlickTheme.colors.success` / `.warning` / `.info` — those properties do not exist.
- **DON'T** trigger rapid concurrent `revealState.toggleTheme(...)` calls expecting queuing — calls while capturing or revealing are ignored until the current reveal finishes.
- **DON'T** forget `LocalKlickThemeRevealState.current` is `null` outside `KlickThemeRevealHost`; guard with `?.toggleTheme(...)` or pass a callback.

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.theme`)

### `KlickColors.kt`
```kotlin
enum class KlickAccentStyle { Standard, Soft, Monochrome }

@Immutable
data class KlickColorSeed(
    val brand: Color = DefaultBrand,
    val canvasTint: Color? = null,
    val accentStyle: KlickAccentStyle = KlickAccentStyle.Standard,
) {
    companion object {
        val DefaultBrand = Color(0xFFFFE14D)
        val Default = KlickColorSeed()
    }
}

@Immutable
data class KlickThemeSpec(
    val seed: KlickColorSeed = KlickColorSeed.Default,
) {
    constructor(
        brand: Color = KlickColorSeed.DefaultBrand,
        canvasTint: Color? = null,
        accentStyle: KlickAccentStyle = KlickAccentStyle.Standard,
    )

    val brand: Color
    val canvasTint: Color?
    val accentStyle: KlickAccentStyle

    fun resolveColors(
        darkTheme: Boolean = false,
        amoled: Boolean = false,
    ): KlickColors

    companion object {
        val Default = KlickThemeSpec()
    }
}

enum class KlickAccent {
    Primary,
    Yellow,
    Coral,
    Mint,
    Blue,
    Purple,
    ElectricPurple;

    fun resolve(colors: KlickColors): Color
}

@Immutable
data class KlickAccentPalette(
    val yellow: Color,
    val coral: Color,
    val mint: Color,
    val blue: Color,
    val purple: Color,
    val electricPurple: Color,
)

@Immutable
data class KlickColors(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val accentStyle: KlickAccentStyle,
    val canvas: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val surfaceElevated: Color,
    val disabledContainer: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val onSurfaceDisabled: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val inverseSurface: Color,
    val onInverseSurface: Color,
    val outline: Color,
    val outlineStrong: Color,
    val outlineAccent: Color,
    val outlineFocus: Color,
    val outlineDisabled: Color,
    val divider: Color,
    val shadow: Color,
    val scrim: Color,
    val error: Color,
    val onError: Color,
    val accents: KlickAccentPalette,
) {
    fun accent(accent: KlickAccent): Color
    fun isAccentColor(color: Color): Boolean
    fun contentColorFor(backgroundColor: Color): Color
    fun badgeIconColorFor(backgroundColor: Color): Color
    fun borderColorFor(backgroundColor: Color): Color
}

fun generateKlickColors(
    spec: KlickThemeSpec = KlickThemeSpec.Default,
    darkTheme: Boolean = false,
    amoled: Boolean = false,
): KlickColors

val LocalKlickColors = compositionLocalOf { generateKlickColors() }

val LocalKlickThemeSpec = compositionLocalOf { KlickThemeSpec.Default }
```

### `KlickElevation.kt`
```kotlin
@Immutable
data class KlickElevation(
    val borderWidth: Dp = 1.5.dp,
    val shadowOffset: Dp,
    val pressTranslation: Dp,
    val searchFocusTranslation: Dp,
)

fun klickLightElevation(): KlickElevation

fun klickDarkElevation(): KlickElevation

val LocalKlickElevation = compositionLocalOf { klickLightElevation() }
```

### `KlickMotion.kt`
```kotlin
object KlickMotion {
    const val StateSwitchDurationMillis = 80
    const val PressPulseDurationMillis = 32
    const val PressDownDurationMillis = 100
    const val PressReleaseDurationMillis = 80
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
    fun <T> pressDownSpec(): TweenSpec<T>
    fun <T> pressReleaseSpec(): TweenSpec<T>
    fun <T> pressSpec(pressed: Boolean): TweenSpec<T>
    fun <T> stateSwitchSpec(): TweenSpec<T>
    fun <T> surfaceEnterSpec(): TweenSpec<T>
    fun <T> surfaceExitSpec(): TweenSpec<T>
    fun <T> modalEnterSpec(): TweenSpec<T>
    fun <T> modalExitSpec(): TweenSpec<T>
    fun <T> navPillSlideSpec(): TweenSpec<T>
    fun <T> navItemPressSpec(): TweenSpec<T>
    fun <T> navDockSlideSpec(): TweenSpec<T>
    fun <T> pageEnterSpec(): TweenSpec<T>
    fun <T> pageExitSpec(): TweenSpec<T>
    fun <T> tabSwitchSpec(): TweenSpec<T>
    fun <T> themeTransitionSpec(): TweenSpec<T>
    fun <T> themeRevealSpec(): TweenSpec<T>
}
```

### `KlickShapes.kt`
```kotlin
@Immutable
data class KlickShapes(
    val small: CornerBasedShape = RoundedCornerShape(10.dp),
    val medium: CornerBasedShape = RoundedCornerShape(14.dp),
    val large: CornerBasedShape = RoundedCornerShape(18.dp),
    val pill: CornerBasedShape = RoundedCornerShape(999.dp),
)

val LocalKlickShapes = staticCompositionLocalOf { KlickShapes() }
```

### `KlickSpacing.kt`
```kotlin
@Immutable
data class KlickSpacing(
    val gutterXs: Dp = 4.dp,
    val gutterSm: Dp = 8.dp,
    val gutterMd: Dp = 12.dp,
    val gutterLg: Dp = 16.dp,
    val gutterXl: Dp = 24.dp,
    val pageMargin: Dp = 16.dp,
    val section: Dp = 24.dp,
)

val LocalKlickSpacing = staticCompositionLocalOf { KlickSpacing() }
```

### `KlickTheme.kt`
```kotlin
val LocalKlickContentColor = compositionLocalOf { Color.Black }

@Composable
fun KlickTheme(
    spec: KlickThemeSpec = KlickThemeSpec.Default,
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoled: Boolean = false,
    typography: KlickTypography = klickTypography(),
    shapes: KlickShapes = KlickShapes(),
    spacing: KlickSpacing = KlickSpacing(),
    elevation: KlickElevation = if (darkTheme) klickDarkElevation() else klickLightElevation(),
    animateThemeChanges: Boolean = true,
    content: @Composable () -> Unit,
)

object KlickTheme {
    @Composable
    @ReadOnlyComposable
    val spec: KlickThemeSpec

    @Composable
    @ReadOnlyComposable
    val colors: KlickColors

    @Composable
    @ReadOnlyComposable
    val typography: KlickTypography

    @Composable
    @ReadOnlyComposable
    val shapes: KlickShapes

    @Composable
    @ReadOnlyComposable
    val spacing: KlickSpacing

    @Composable
    @ReadOnlyComposable
    val elevation: KlickElevation
}
```

### `KlickThemeReveal.kt`
```kotlin
fun resolveKlickRevealMaxRadius(
    origin: Offset,
    width: Float,
    height: Float,
): Float

fun hasKlickRevealReachedTop(
    revealRadius: Float,
    revealOriginY: Float,
    topEdgeY: Float = 0f,
): Boolean

@Stable
class KlickRevealOriginAnchor {
    var centerInRoot: Offset? // internal set
}

@Composable
fun rememberKlickRevealOriginAnchor(): KlickRevealOriginAnchor

fun Modifier.klickRevealOrigin(anchor: KlickRevealOriginAnchor): Modifier

fun Modifier.onKlickRevealOriginChanged(onOriginChanged: (Offset) -> Unit): Modifier

@Stable
class KlickThemeRevealState {
    val isRevealing: Boolean
    val hasRevealReachedTop: Boolean

    fun toggleTheme(
        anchor: KlickRevealOriginAnchor,
        onCommitTheme: () -> Unit,
    )

    fun toggleTheme(
        originInRoot: Offset? = null,
        onCommitTheme: () -> Unit,
    )
}

val LocalKlickThemeRevealState = staticCompositionLocalOf<KlickThemeRevealState?> { null }

@Composable
fun rememberKlickThemeRevealState(
    animationSpec: AnimationSpec<Float> = KlickMotion.themeRevealSpec(),
): KlickThemeRevealState

@Composable
fun KlickThemeRevealHost(
    modifier: Modifier = Modifier,
    state: KlickThemeRevealState = rememberKlickThemeRevealState(),
    showRevealRing: Boolean = true,
    revealRingColor: Color? = null,
    content: @Composable () -> Unit,
)
```

### `KlickTypography.kt`
```kotlin
@Immutable
data class KlickTypography(
    val headlineLarge: TextStyle,
    val headlineLargeMobile: TextStyle,
    val headlineMedium: TextStyle,
    val titleMedium: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val bodyMedium: TextStyle,
    val labelSmall: TextStyle,
)

fun klickTypography(fontFamily: FontFamily = FontFamily.SansSerif): KlickTypography

val LocalKlickTypography = staticCompositionLocalOf { klickTypography() }
```
<!-- AUTO-API:END -->
