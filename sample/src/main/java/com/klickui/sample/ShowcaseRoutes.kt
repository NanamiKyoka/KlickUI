package com.klickui.sample

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartButton
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.klickui.icons.KlickIcons
import com.klickui.theme.KlickAccent

enum class ShowcaseTab(
    val label: String,
    val title: String,
    val icon: ImageVector,
) {
    Catalog("目录", "KlickUI", Icons.Outlined.Dashboard),
    Tokens("令牌", "材质与令牌", Icons.Outlined.Layers),
    Search("搜索", "搜索组件", Icons.Outlined.Search),
    Settings("设置", "演示设置", Icons.Outlined.Settings),
}

enum class ComponentCategory(val title: String) {
    Surfaces("基础材质与容器"),
    Buttons("按钮与操作"),
    Controls("开关、分段与滑块"),
    Inputs("输入、步进与导入"),
    Menus("下拉与弹出菜单"),
    CardsAndRows("卡片与设置行"),
    Navigation("导航与检索栏"),
    Overlays("弹窗、抽屉与反馈"),
    Typography("字体与排版比例尺"),
    Progress("进度与状态指示"),
    DataDisplay("数据与统计展示"),
}

fun KlickAccent.displayLabel(): String = when (this) {
    KlickAccent.Yellow -> "电光黄"
    KlickAccent.Coral -> "珊瑚粉"
    KlickAccent.Mint -> "霓虹薄荷"
    KlickAccent.Blue -> "宝蓝"
    KlickAccent.Purple -> "香芋紫"
    KlickAccent.ElectricPurple -> "电光紫"
}

@Immutable
data class CatalogCategoryEntry(
    val category: ComponentCategory,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: KlickAccent,
    val keywords: List<String>,
    val implemented: Boolean = true,
    val plannedComponents: List<String> = emptyList(),
)

object ShowcaseCatalog {
    val featuredSurfaces = CatalogCategoryEntry(
        category = ComponentCategory.Surfaces,
        title = "基础材质与容器",
        subtitle = "KlickSurface · KlickIconBadge · 双模式硬投影",
        icon = Icons.Outlined.TouchApp,
        accent = KlickAccent.Yellow,
        keywords = listOf("surface", "badge", "shadow", "press", "foundation", "容器", "材质", "硬投影"),
    )

    val categories: List<CatalogCategoryEntry> = listOf(
        CatalogCategoryEntry(
            category = ComponentCategory.Buttons,
            title = "按钮与操作",
            subtitle = "Button · IconButton · SwapButton",
            icon = Icons.Outlined.SmartButton,
            accent = KlickAccent.Coral,
            keywords = listOf("button", "iconbutton", "swap", "primary", "destructive", "按钮"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Controls,
            title = "开关、分段与滑块",
            subtitle = "Switch · Chip · Segmented · LabeledSlider",
            icon = KlickIcons.Tune,
            accent = KlickAccent.Mint,
            keywords = listOf("switch", "chip", "slider", "segmented", "labeledslider", "开关", "分段", "滑块"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Inputs,
            title = "输入、步进与导入",
            subtitle = "TextField · Stepper · UnitInput · Dropzone",
            icon = KlickIcons.UploadFile,
            accent = KlickAccent.Blue,
            keywords = listOf("textfield", "stepper", "unit", "dropzone", "input", "输入", "步进", "导入"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Menus,
            title = "下拉与弹出菜单",
            subtitle = "KlickDropdown · 150/200ms 浮层",
            icon = KlickIcons.KeyboardArrowDown,
            accent = KlickAccent.Yellow,
            keywords = listOf("dropdown", "menu", "popup", "select", "下拉", "菜单", "选择器"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.CardsAndRows,
            title = "卡片与设置行",
            subtitle = "ResultCard · SettingRow · Bento · GridCard",
            icon = Icons.Outlined.Dashboard,
            accent = KlickAccent.Purple,
            keywords = listOf("resultcard", "settingrow", "bento", "gridcard", "section", "卡片", "设置行"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Navigation,
            title = "导航与检索栏",
            subtitle = "TopBar · FloatingBottomBar · SearchBar",
            icon = Icons.Outlined.ViewCarousel,
            accent = KlickAccent.ElectricPurple,
            keywords = listOf("topbar", "bottombar", "searchbar", "navigation", "导航", "搜索"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Overlays,
            title = "弹窗、抽屉与反馈",
            subtitle = "ModalDialog · Alert · Drawer · Toast",
            icon = Icons.Outlined.ViewAgenda,
            accent = KlickAccent.Coral,
            keywords = listOf("modal", "alert", "drawer", "toast", "dialog", "弹窗", "抽屉", "提示"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Typography,
            title = "字体与排版比例尺",
            subtitle = "KlickText · 8 级无衬线粗体规范",
            icon = Icons.Outlined.TextFields,
            accent = KlickAccent.Mint,
            keywords = listOf("text", "typography", "headline", "label", "body", "排版", "字体"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Progress,
            title = "进度与状态指示",
            subtitle = "ProgressBar · StepIndicator · Badge",
            icon = KlickIcons.Bolt,
            accent = KlickAccent.Blue,
            keywords = listOf("progress", "step", "badge", "indicator", "进度", "状态"),
            implemented = false,
            plannedComponents = listOf(
                "KlickProgressBar — 硬描边分段与连续进度条",
                "KlickStepIndicator — 多步骤状态指示器",
                "KlickStatusBadge — 状态标签与计数徽章",
            ),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.DataDisplay,
            title = "数据与统计展示",
            subtitle = "StatCard · KeyValueTable · BarChart",
            icon = KlickIcons.Layers,
            accent = KlickAccent.Purple,
            keywords = listOf("stat", "table", "chart", "data", "数据", "图表", "表格"),
            implemented = false,
            plannedComponents = listOf(
                "KlickStatCard — 高对比度数据指标卡",
                "KlickKeyValueTable — 硬描边键值参数表",
                "KlickBarChart — 粗野主义硬边缘柱状图",
            ),
        ),
    )

    val allCategories: List<CatalogCategoryEntry> = listOf(featuredSurfaces) + categories

    fun findEntry(category: ComponentCategory): CatalogCategoryEntry =
        allCategories.first { it.category == category }
}
