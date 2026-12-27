# KlickUI

[English](README.md) | 简体中文

基于 `androidx.compose.ui` 与 `androidx.compose.foundation` 构建的 Soft Neo-Brutalism 风格 Jetpack Compose UI 组件库。

## 简介与设计原则

- **无 Material 依赖**：`:klick-ui`（`com.nanami.klickui`）完全基于 Compose Foundation 构建，不依赖 Material 或 Material 3。
- **模块划分**：`:klick-ui` 提供组件库与主题引擎；`:sample` 为交互式组件示例应用。
- **实线描边与硬偏移阴影**：默认 `1.5.dp` 实线描边（`KlickTheme.elevation.borderWidth`）与硬偏移阴影（浅色 `2.dp` / 深色 `3.dp`，`KlickTheme.elevation.shadowOffset`），按压时同步执行位移动画（`pressTranslation`），不使用模糊阴影。
- **无水波纹反馈**：`KlickTheme` 内部通过无操作指示器覆盖 `LocalIndication`。
- **克制机械动效**：交互与转场动效统一由 `KlickMotion` 中的补间曲线（`StandardEasing`、`SnappyBrakeEasing`）驱动，不使用过冲弹簧或常驻呼吸动画。
- **多主题与揭示动画**：支持浅色、深色与纯黑 AMOLED 主题（`darkTheme`、`amoled`）、基于种子色生成的主题配置（`KlickThemeSpec`、`KlickAccentStyle`：`Standard` / `Soft` / `Monochrome`），以及圆形主题揭示转场（`KlickThemeRevealHost`、`rememberKlickThemeRevealState`、`klickRevealOrigin`）。
- **无脱糖兼容 API 24**：日期与时间选择器使用 `KlickCalendarModel.kt` 中的纯 Kotlin 模型，不在 `:klick-ui` 公开 API 中暴露 `java.time.*`。

## 环境要求

| 项目 | 版本 |
| :--- | :--- |
| `minSdk` | `24` |
| `compileSdk` | `37` |
| Android Gradle Plugin | `9.4.1` |
| Kotlin | `2.4.21` |
| Compose BOM | `2026.09.00` |
| Java | `21` |
| Gradle Wrapper | `9.6.0` |

## 接入方式

### 方式一：Gradle Composite Build

在消费方项目的 `settings.gradle.kts` 中引入构建：

```kotlin
includeBuild("../KlickUI")
```

在模块 `build.gradle.kts` 中声明依赖：

```kotlin
dependencies {
    implementation("com.nanami.klickui:klick-ui:0.1.0")
}
```

### 方式二：本地 Maven 仓库发布

在 KlickUI 根目录执行 release 产物发布（包含 AAR、sources JAR 与 javadoc JAR）：

```bash
./gradlew :klick-ui:publishReleasePublicationToStagingRepository
```

产物将输出到 `<KlickUI>/build/maven`。在消费方 `settings.gradle.kts` 中注册该目录：

```kotlin
dependencyResolutionManagement {
    repositories {
        maven { url = uri("../KlickUI/build/maven") }
        google()
        mavenCentral()
    }
}
```

在模块 `build.gradle.kts` 中添加依赖：

```kotlin
dependencies {
    implementation("com.nanami.klickui:klick-ui:0.1.0")
}
```

如需直接构建 `:sample` 示例 APK：

```bash
./gradlew :sample:assembleDebug
```

## 最小上手示例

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

## 组件清单

所有组件均位于 `com.nanami.klickui.components.<子包>` 下：

| 子包 | 公开组件 |
| :--- | :--- |
| `foundation` | `KlickSurface`、`KlickBentoCard`、`KlickText`、`KlickIcon`、`KlickDivider`、`KlickSectionHeader`、`KlickTwoPanelBox`、`KlickShadowSafeAnimatedVisibility`、`KlickShadowSafeAnimatedContent` |
| `controls` | `KlickButton`、`KlickButtonGroup`、`KlickSplitButton`、`KlickIconButton`、`KlickFloatingActionButton`、`KlickFabMenu`、`KlickSwitch`、`KlickCheckbox`、`KlickTriStateCheckbox`、`KlickRadioButton`、`KlickChip`、`KlickSegmentedControl`、`KlickMultiSegmentedControl`、`KlickSlider`、`KlickLabeledSlider`、`KlickRangeSlider`、`KlickVerticalSlider`、`KlickTextField`、`KlickOtpInput`、`KlickDropdown`、`KlickAutoCompleteDropdown`、`KlickStepperInput`、`KlickUnitInputRow`、`KlickSwapButton`、`KlickWheelPicker`、`KlickColorPicker`、`KlickColorPickerDialog`、`KlickDatePicker`、`KlickDateRangePicker`、`KlickDatePickerDialog`、`KlickDateRangePickerDialog`、`KlickTimePicker`、`KlickTimePickerDialog`（`KlickCalendarModel` 中另含 `KlickDate`、`KlickDateRange`、`KlickYearMonth`、`KlickTime`、`KlickDayPeriod`） |
| `navigation` | `KlickScaffold`、`KlickNavigationDrawer`、`KlickPermanentNavigationDrawer`、`KlickNavigationDrawerItem`、`KlickTopBar`、`KlickMediumTopBar`、`KlickLargeTopBar`、`KlickTopBarScrollBehavior`、`KlickSearchTopBar`、`KlickActionTopBar`、`KlickFloatingBottomBar`、`KlickNavigationRail`、`KlickNavBadge`、`KlickTabRow`、`KlickScrollableTabRow`、`KlickSearchBar`、`KlickSearchView`、`KlickSearchSuggestionItem`、`KlickFloatingToolbar`、`KlickToolbarActionButton`、`KlickDockedToolbar`、`KlickBottomActionMenu` |
| `lists` | `KlickGroupedList`、`KlickListItem`、`KlickSwipeActionItem`、`KlickReorderableList`、`KlickReorderableItem`、`KlickReorderDragHandle`、`KlickExpandableCard`、`KlickCollapsibleBox`、`KlickPullRefresh`、`KlickVerticalFastScroller` |
| `display` | `KlickAvatar`、`KlickAvatarGroup`、`KlickBadge`、`KlickBadgeBox`、`KlickBanner`、`KlickCarousel`、`KlickSkeletonBox`、`KlickSkeletonText`、`KlickSkeletonCircle`、`KlickSkeletonCard`、`KlickStatusBadge`、`KlickIconBadge`、`KlickKeyValueTable`、`KlickProgressBar`、`KlickLoadingIndicator`、`KlickEmptyState`、`KlickFileDropzone`、`KlickResultCard`、`KlickStatCard`、`KlickToolGridCard` |
| `overlays` | `KlickModalDialog`、`KlickFullScreenDialog`、`KlickAlertDialog`、`KlickTabbedDialog`、`KlickBottomDrawer`、`KlickAdaptiveSheet`、`KlickPersistentSheet`、`KlickPopupMenu`、`KlickPopupMenuContent`、`KlickTooltipBox`、`KlickPopover`、`KlickToastBanner`、`KlickToastHost` |
| `preferences` | `KlickSettingRow`、`KlickEditTextPreferenceRow`、`KlickListPreferenceRow`、`KlickMultiSelectPreferenceRow`、`KlickSliderPreferenceRow`、`KlickColorPreferenceRow`、`KlickThemePaletteRow` |

`com.nanami.klickui.theme` 提供 `KlickTheme`、`KlickThemeSpec`、`KlickThemeRevealHost` 与 `KlickMotion`；`com.nanami.klickui.icons` 提供内置矢量图标 `KlickIcons`。

## 预览图

| 组件目录（浅色） | 组件目录（深色） | 主题与设置（AMOLED） | 表单与控件 |
| :---: | :---: | :---: | :---: |
| <img src="res/images/catalog-light.png" width="210" alt="组件目录 浅色" /> | <img src="res/images/catalog-dark.png" width="210" alt="组件目录 深色" /> | <img src="res/images/theme-amoled.png" width="210" alt="主题与设置 AMOLED" /> | <img src="res/images/controls-light.png" width="210" alt="表单与控件" /> |

## 开发与验证

```bash
./gradlew :klick-ui:testDebugUnitTest :klick-ui:lintDebug :sample:assembleDebug
```

## 开源协议

基于 [Apache License 2.0](LICENSE) 协议开源。
