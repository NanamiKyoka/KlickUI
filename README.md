# KlickUI

English | [简体中文](README_ZH.md)

Soft Neo-Brutalist Jetpack Compose UI component library built solely on `androidx.compose.ui` and `androidx.compose.foundation`.

## Overview & Design Principles

- **Zero Material dependency**: `:klick-ui` (`com.nanami.klickui`) has no Material or Material 3 runtime dependency.
- **Modules**: `:klick-ui` contains the library components and theme engine; `:sample` is an interactive component gallery app.
- **Solid borders and hard offset shadows**: Default `1.5.dp` solid borders (`KlickTheme.elevation.borderWidth`) and hard offset shadows (`2.dp` light / `3.dp` dark, `KlickTheme.elevation.shadowOffset`) with matching mechanical press translation (`pressTranslation`), without blurred shadows.
- **No ripple indication**: `LocalIndication` is replaced with a no-op indication inside `KlickTheme`.
- **Deterministic tween motion**: Transitions and press feedback use fixed tween specs in `KlickMotion` (`StandardEasing`, `SnappyBrakeEasing`), without overshoot springs or idle animations.
- **Theming and circular reveal**: Supports Light, Dark, and pure-black AMOLED palettes (`darkTheme`, `amoled`), seed-driven color generation (`KlickThemeSpec`, `KlickAccentStyle`: `Standard`, `Soft`, `Monochrome`), and circular theme reveal via `KlickThemeRevealHost`, `rememberKlickThemeRevealState`, and `klickRevealOrigin`.
- **API 24 compatibility without desugaring**: Date and time pickers use pure-Kotlin models in `KlickCalendarModel.kt` rather than exposing `java.time.*` in `:klick-ui` public APIs.

## Requirements

| Item | Version |
| :--- | :--- |
| `minSdk` | `24` |
| `compileSdk` | `37` |
| Android Gradle Plugin | `9.4.1` |
| Kotlin | `2.4.21` |
| Compose BOM | `2026.09.00` |
| Java | `21` |
| Gradle Wrapper | `9.6.0` |

## Installation

### Option 1: Gradle Composite Build

Include KlickUI in your consumer `settings.gradle.kts`:

```kotlin
includeBuild("../KlickUI")
```

Add the library dependency in your module `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.nanami.klickui:klick-ui:0.1.0")
}
```

### Option 2: Local Staging Maven Repository

Publish the release publication (AAR, sources JAR, and javadoc JAR) from the KlickUI root directory:

```bash
./gradlew :klick-ui:publishReleasePublicationToStagingRepository
```

This writes artifacts to `<KlickUI>/build/maven`. Register the directory in your consumer `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        maven { url = uri("../KlickUI/build/maven") }
        google()
        mavenCentral()
    }
}
```

Add the dependency in your module `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.nanami.klickui:klick-ui:0.1.0")
}
```

To build the `:sample` gallery APK directly:

```bash
./gradlew :sample:assembleDebug
```

## Quick Start

```kotlin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.controls.KlickButton
import com.nanami.klickui.components.foundation.KlickSurface
import com.nanami.klickui.components.foundation.KlickText
import com.nanami.klickui.components.foundation.KlickTextStyle
import com.nanami.klickui.components.navigation.KlickScaffold
import com.nanami.klickui.components.navigation.KlickTopBar
import com.nanami.klickui.theme.KlickTheme

@Composable
fun SampleScreen() {
    var count by remember { mutableIntStateOf(0) }

    KlickTheme {
        val spacing = KlickTheme.spacing
        KlickScaffold(
            topBar = { KlickTopBar(title = "KlickUI") },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = spacing.pageMargin, vertical = spacing.gutterMd),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterMd),
            ) {
                KlickSurface(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.gutterSm)) {
                        KlickText(text = "Counter", style = KlickTextStyle.TitleMedium)
                        KlickText(text = "Clicked $count times", muted = true)
                    }
                }
                KlickButton(
                    text = "Increment",
                    onClick = { count++ },
                )
            }
        }
    }
}
```

## Components

All components live under `com.nanami.klickui.components.<package>`:

| Subpackage | Public Components |
| :--- | :--- |
| `foundation` | `KlickSurface`, `KlickBentoCard`, `KlickText`, `KlickIcon`, `KlickDivider`, `KlickSectionHeader`, `KlickTwoPanelBox`, `KlickShadowSafeAnimatedVisibility`, `KlickShadowSafeAnimatedContent` |
| `controls` | `KlickButton`, `KlickButtonGroup`, `KlickSplitButton`, `KlickIconButton`, `KlickFloatingActionButton`, `KlickFabMenu`, `KlickSwitch`, `KlickCheckbox`, `KlickTriStateCheckbox`, `KlickRadioButton`, `KlickChip`, `KlickSegmentedControl`, `KlickMultiSegmentedControl`, `KlickSlider`, `KlickLabeledSlider`, `KlickRangeSlider`, `KlickVerticalSlider`, `KlickTextField`, `KlickOtpInput`, `KlickDropdown`, `KlickAutoCompleteDropdown`, `KlickStepperInput`, `KlickUnitInputRow`, `KlickSwapButton`, `KlickWheelPicker`, `KlickColorPicker`, `KlickColorPickerDialog`, `KlickDatePicker`, `KlickDateRangePicker`, `KlickDatePickerDialog`, `KlickDateRangePickerDialog`, `KlickTimePicker`, `KlickTimePickerDialog` (with `KlickDate`, `KlickDateRange`, `KlickYearMonth`, `KlickTime`, `KlickDayPeriod` in `KlickCalendarModel`) |
| `navigation` | `KlickScaffold`, `KlickNavigationDrawer`, `KlickPermanentNavigationDrawer`, `KlickNavigationDrawerItem`, `KlickTopBar`, `KlickMediumTopBar`, `KlickLargeTopBar`, `KlickTopBarScrollBehavior`, `KlickSearchTopBar`, `KlickActionTopBar`, `KlickFloatingBottomBar`, `KlickNavigationRail`, `KlickNavBadge`, `KlickTabRow`, `KlickScrollableTabRow`, `KlickSearchBar`, `KlickSearchView`, `KlickSearchSuggestionItem`, `KlickFloatingToolbar`, `KlickToolbarActionButton`, `KlickDockedToolbar`, `KlickBottomActionMenu` |
| `lists` | `KlickGroupedList`, `KlickListItem`, `KlickSwipeActionItem`, `KlickReorderableList`, `KlickReorderableItem`, `KlickReorderDragHandle`, `KlickExpandableCard`, `KlickCollapsibleBox`, `KlickPullRefresh`, `KlickVerticalFastScroller` |
| `display` | `KlickAvatar`, `KlickAvatarGroup`, `KlickBadge`, `KlickBadgeBox`, `KlickBanner`, `KlickCarousel`, `KlickSkeletonBox`, `KlickSkeletonText`, `KlickSkeletonCircle`, `KlickSkeletonCard`, `KlickStatusBadge`, `KlickIconBadge`, `KlickKeyValueTable`, `KlickProgressBar`, `KlickLoadingIndicator`, `KlickEmptyState`, `KlickFileDropzone`, `KlickResultCard`, `KlickStatCard`, `KlickToolGridCard` |
| `overlays` | `KlickModalDialog`, `KlickFullScreenDialog`, `KlickAlertDialog`, `KlickTabbedDialog`, `KlickBottomDrawer`, `KlickAdaptiveSheet`, `KlickPersistentSheet`, `KlickPopupMenu`, `KlickPopupMenuContent`, `KlickTooltipBox`, `KlickPopover`, `KlickToastBanner`, `KlickToastHost` |
| `preferences` | `KlickSettingRow`, `KlickEditTextPreferenceRow`, `KlickListPreferenceRow`, `KlickMultiSelectPreferenceRow`, `KlickSliderPreferenceRow`, `KlickColorPreferenceRow`, `KlickThemePaletteRow` |

`com.nanami.klickui.theme` provides `KlickTheme`, `KlickThemeSpec`, `KlickThemeRevealHost`, and `KlickMotion`; `com.nanami.klickui.icons` provides built-in vector `KlickIcons`.

## Screenshots

| Catalog (Light) | Catalog (Dark) | Theme & Settings (AMOLED) | Forms & Controls |
| :---: | :---: | :---: | :---: |
| <img src="res/images/catalog-light.png" width="210" alt="Catalog Light" /> | <img src="res/images/catalog-dark.png" width="210" alt="Catalog Dark" /> | <img src="res/images/theme-amoled.png" width="210" alt="Theme AMOLED" /> | <img src="res/images/controls-light.png" width="210" alt="Forms and Controls" /> |

## Development & Verification

```bash
./gradlew :klick-ui:testDebugUnitTest :klick-ui:lintDebug :sample:assembleDebug
```

## License

Licensed under the [Apache License 2.0](LICENSE).
