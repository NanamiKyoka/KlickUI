# KlickUI — Foundation (`com.nanami.klickui.components.foundation`)

## Disambiguation

| Need | Use | Instead of | Key Difference |
| :--- | :--- | :--- | :--- |
| Generic Neo-Brutalist card / clickable container | `KlickSurface` | `Box` + manual border/shadow | Built-in hard shadow, press translation (no ripple), focus ring (`2.dp` `outlineFocus`), `LocalKlickContentColor` |
| Full-accent dashboard/category hero card | `KlickBentoCard` | `KlickToolGridCard` (`display`) | `KlickBentoCard` fills entire card with accent color + inverted 36.dp icon box top-left (`minHeight = 104.dp`); `KlickToolGridCard` is a neutral `surface` card with centered `40.dp` icon badge |
| Structural section separator vs subtle list divider | `KlickDivider` | `HorizontalDivider` (M3) | Default `KlickDivider()` is heavy structural `1.5.dp` `colors.outline`; for subtle hairline dividers pass `thickness = 1.dp, color = KlickTheme.colors.divider` |
| Animated visibility / state switch with shadowed children | `KlickShadowSafeAnimatedVisibility` / `KlickShadowSafeAnimatedContent` | Raw `AnimatedVisibility` / `AnimatedContent` | Automatically reserves `shadowOffset` on physical right & bottom edges so hard shadows never clip |
| Scrollable non-lazy `Column`/`Row` with shadowed children | `Modifier.klickShadowSafeVerticalScroll` / `klickShadowSafeHorizontalScroll` | Raw `Modifier.verticalScroll` / `horizontalScroll` | Expands scroll clip bounds by `shadowOffset` without shrinking content width or changing outer size |

---

## Minimal Compilable Usage

### 1. `KlickSurface` + `KlickText` + `KlickIcon`
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.*
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme

@Composable
fun InteractiveCard(onClick: () -> Unit) {
    KlickSurface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(KlickTheme.spacing.gutterLg),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(KlickTheme.spacing.gutterXs)) {
            KlickText(text = "Card Title", style = KlickTextStyle.TitleMedium)
            KlickText(text = "Supporting copy", style = KlickTextStyle.BodyMedium, muted = true)
        }
    }
}
```

### 2. Shadow-Safe Scroll & Animated Visibility
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nanami.klickui.components.foundation.KlickShadowSafeAnimatedVisibility
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.klickShadowSafeVerticalScroll
import com.nanami.klickui.theme.KlickTheme

@Composable
fun ShadowSafeContainer(showExtra: Boolean) {
    val scrollState = rememberScrollState()
    val shadowOffset = KlickTheme.elevation.shadowOffset
    Column(
        modifier = Modifier
            .fillMaxSize()
            .klickShadowSafeVerticalScroll(state = scrollState, shadowOffset = shadowOffset),
        verticalArrangement = Arrangement.spacedBy(KlickTheme.spacing.gutterMd),
    ) {
        KlickShadowSafeAnimatedVisibility(visible = showExtra) {
            KlickSurface(modifier = Modifier.fillMaxWidth()) { /* ... */ }
        }
    }
}
```

### 3. `KlickTwoPanelBox` (Responsive Single/Two Column)
```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickTwoPanelBox

@Composable
fun MasterDetailPanels() {
    KlickTwoPanelBox(
        breakpoint = 600.dp,
        primaryWeight = 0.45f,
        showDivider = true,
        matchPanelHeight = true,
        primaryContent = { KlickSurface(Modifier.fillMaxWidth().fillMaxHeight()) { /* Master */ } },
        secondaryContent = { KlickSurface(Modifier.fillMaxWidth().fillMaxHeight()) { /* Detail */ } },
    )
}
```

---

## Do / Don't Pitfalls

- **DON'T** pass `Modifier.clip(...)` or `Modifier.background(...)` in `KlickSurface(modifier = ...)`: they execute before `KlickSurface`'s `graphicsLayer` and `drawBehind`, cropping the hard shadow or leaving an unmoving background behind during press translation.
- **DO** supply disabled colors explicitly when setting `KlickSurface(enabled = false)` (`backgroundColor = colors.disabledContainer`, `contentColor = colors.onSurfaceDisabled`, `borderColor = colors.outlineDisabled`); `enabled = false` automatically removes shadow/translation, **not** colors.
- **DON'T** put `LazyColumn`, `LazyRow`, `HorizontalPager`, or nested `BoxWithConstraints` inside `KlickTwoPanelBox` when **`matchPanelHeight = true` OR `showDivider = true`**: both apply `Modifier.height(IntrinsicSize.Min)` in two-column mode and will throw `IllegalStateException` on wide screens.
- **DO** add `Modifier.fillMaxHeight()` on each panel's root composable when using `KlickTwoPanelBox(matchPanelHeight = true)` (the wrapper `Box` does not propagate min constraints).
- **DON'T** call `Modifier.klickHardShadowOverflow(offset)` without pairing it with inner `Modifier.absolutePadding(right = offset, bottom = offset)` — otherwise child content itself measures oversized by `offset`. Prefer `klickShadowSafeVerticalScroll` / `klickShadowSafeHorizontalScroll` / `KlickShadowSafeAnimated*`.
- **DO** remember `klickShadowSafeVerticalScroll` / `klickShadowSafeHorizontalScroll` are non-`@Composable` `Modifier` extensions: read `val shadowOffset = KlickTheme.elevation.shadowOffset` in composition and pass it explicitly.
- **DON'T** combine `KlickText(color = customColor, muted = true)` expecting muted color — explicit `color != Color.Unspecified` always wins over `muted = true`. Also note `muted = true` hardcodes `colors.onSurfaceMuted` (ignores `LocalKlickContentColor`), so avoid `muted = true` on bright accent or `inverseSurface` backgrounds.
- **DO** give an explicit height (or bounded parent) when using `KlickDivider(orientation = KlickDividerOrientation.Vertical)` since it calls `Modifier.fillMaxHeight()`.
- **DO** add start padding to `trailingContent` in `KlickSectionHeader` if long titles may ellipsize (no built-in gap between weighted title and trailing slot).

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.components.foundation`)

### `KlickBentoCard.kt`
```kotlin
@Composable
fun KlickBentoCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: KlickAccent = KlickAccent.Primary,
    backgroundColor: Color = accent.resolve(KlickTheme.colors),
    titleStyle: KlickTextStyle = KlickTextStyle.TitleMedium,
    minHeight: Dp = 104.dp,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
)
```

### `KlickDivider.kt`
```kotlin
enum class KlickDividerOrientation { Horizontal, Vertical }

@Composable
fun KlickDivider(
    modifier: Modifier = Modifier,
    orientation: KlickDividerOrientation = KlickDividerOrientation.Horizontal,
    thickness: Dp = KlickTheme.elevation.borderWidth,
    color: Color = KlickTheme.colors.outline,
)
```

### `KlickIcon.kt`
```kotlin
@Composable
fun KlickIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalKlickContentColor.current,
)

@Composable
fun KlickIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalKlickContentColor.current,
)
```

### `KlickSectionHeader.kt`
```kotlin
@Composable
fun KlickSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
)
```

### `KlickShadowOverflow.kt`
```kotlin
fun Modifier.klickHardShadowOverflow(shadowOffset: Dp): Modifier

fun Modifier.klickShadowSafeVerticalScroll(
    state: ScrollState,
    shadowOffset: Dp,
    enabled: Boolean = true,
    flingBehavior: FlingBehavior? = null,
    reverseScrolling: Boolean = false,
): Modifier

fun Modifier.klickShadowSafeHorizontalScroll(
    state: ScrollState,
    shadowOffset: Dp,
    enabled: Boolean = true,
    flingBehavior: FlingBehavior? = null,
    reverseScrolling: Boolean = false,
): Modifier

@Composable
fun KlickShadowSafeAnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = KlickTheme.elevation.shadowOffset,
    enter: EnterTransition = fadeIn() + expandIn(),
    exit: ExitTransition = shrinkOut() + fadeOut(),
    label: String = "KlickShadowSafeAnimatedVisibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
)

@Composable
fun <S> KlickShadowSafeAnimatedContent(
    targetState: S,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = KlickTheme.elevation.shadowOffset,
    transitionSpec: AnimatedContentTransitionScope<S>.() -> ContentTransform = { (fadeIn(animationSpec = tween(220, delayMillis = 90)) + scaleIn(initialScale = 0.92f, animationSpec = tween(220, delayMillis = 90))).togetherWith(fadeOut(animationSpec = tween(90))) },
    contentAlignment: Alignment = Alignment.TopStart,
    label: String = "KlickShadowSafeAnimatedContent",
    contentKey: (targetState: S) -> Any? = { it },
    content: @Composable AnimatedContentScope.(targetState: S) -> Unit,
)
```

### `KlickSurface.kt`
```kotlin
@Immutable
data class KlickPressMetrics(
    val translation: Dp,
    val shadowOffset: Dp,
)

fun resolveKlickPressMetrics(
    pressProgress: Float,
    shadowOffset: Dp,
    pressTranslation: Dp,
    enabled: Boolean = true,
    shadowEnabled: Boolean = true,
): KlickPressMetrics

@Composable
fun KlickSurface(
    modifier: Modifier = Modifier,
    shape: Shape = KlickTheme.shapes.medium,
    backgroundColor: Color = KlickTheme.colors.surface,
    contentColor: Color = KlickTheme.colors.contentColorFor(backgroundColor),
    borderColor: Color = KlickTheme.colors.borderColorFor(backgroundColor),
    borderWidth: Dp = KlickTheme.elevation.borderWidth,
    shadowEnabled: Boolean = true,
    shadowColor: Color = KlickTheme.colors.shadow,
    shadowOffset: Dp = KlickTheme.elevation.shadowOffset,
    pressTranslation: Dp = KlickTheme.elevation.pressTranslation,
    pressed: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    role: Role? = null,
    interactionSource: MutableInteractionSource? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
)
```

### `KlickText.kt`
```kotlin
enum class KlickTextStyle {
    HeadlineLarge,
    HeadlineLargeMobile,
    HeadlineMedium,
    TitleMedium,
    LabelLarge,
    LabelMedium,
    BodyMedium,
    LabelSmall,
}

@Composable
fun KlickText(
    text: String,
    modifier: Modifier = Modifier,
    style: KlickTextStyle = KlickTextStyle.BodyMedium,
    color: Color = Color.Unspecified,
    muted: Boolean = false,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    textDecoration: TextDecoration? = null,
    fontFamily: FontFamily? = null,
    fontFeatureSettings: String? = null,
)
```

### `KlickTwoPanelBox.kt`
```kotlin
enum class KlickTwoPanelLayoutMode { SingleColumn, TwoColumn }

@Composable
fun KlickTwoPanelBox(
    primaryContent: @Composable () -> Unit,
    secondaryContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    breakpoint: Dp = 600.dp,
    primaryWeight: Float = 0.5f,
    horizontalSpacing: Dp = KlickTheme.spacing.gutterLg,
    verticalSpacing: Dp = KlickTheme.spacing.gutterMd,
    showDivider: Boolean = false,
    matchPanelHeight: Boolean = false,
)
```
<!-- AUTO-API:END -->
