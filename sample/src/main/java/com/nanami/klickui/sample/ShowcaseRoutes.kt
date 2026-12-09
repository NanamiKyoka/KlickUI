package com.nanami.klickui.sample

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickAccent
import com.nanami.klickui.theme.KlickAccentStyle
import com.nanami.klickui.theme.KlickColorSeed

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
    LongLists("长列表与批量操作"),
    Overlays("弹窗、抽屉与反馈"),
    AdaptiveAndSheets("自适应与选择器"),
    PreferenceSettings("设置页示例"),
    Typography("字体与排版比例尺"),
    Progress("进度与状态指示"),
    DataDisplay("数据与统计展示"),
}

enum class SampleBrandPreset(
    val label: String,
    val brand: Color,
) {
    KlickYellow("电光黄", KlickColorSeed.DefaultBrand),
    CobaltBlue("宝蓝", Color(0xFF3A86FF)),
    NeonMint("薄荷绿", Color(0xFF2EC4B6)),
    CoralPop("珊瑚红", Color(0xFFFF6B6B)),
    ElectricViolet("电光紫", Color(0xFF9B5DE5)),
    InkMono("极简墨", Color(0xFF1E1E1E)),
}

fun KlickAccentStyle.displayLabel(): String = when (this) {
    KlickAccentStyle.Standard -> "标准"
    KlickAccentStyle.Soft -> "柔和"
    KlickAccentStyle.Monochrome -> "单色"
}

fun KlickAccent.displayLabel(): String = when (this) {
    KlickAccent.Primary -> "主题主色"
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
        subtitle = "硬投影、按压与徽章",
        icon = Icons.Outlined.TouchApp,
        accent = KlickAccent.Primary,
        keywords = listOf("surface", "badge", "shadow", "press", "foundation", "klicksurface", "klickiconbadge", "容器", "材质", "硬投影"),
    )

    val categories: List<CatalogCategoryEntry> = listOf(
        CatalogCategoryEntry(
            category = ComponentCategory.Buttons,
            title = "按钮与操作",
            subtitle = "主次按钮与悬浮操作",
            icon = Icons.Outlined.SmartButton,
            accent = KlickAccent.Coral,
            keywords = listOf("button", "ghost", "iconbutton", "swap", "fab", "floating", "loading", "primary", "destructive", "按钮", "轻量", "悬浮"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Controls,
            title = "基础控件",
            subtitle = "开关、选择与滑块",
            icon = KlickIcons.Tune,
            accent = KlickAccent.Mint,
            keywords = listOf("switch", "chip", "checkbox", "tristate", "tri-state", "radio", "slider", "rangeslider", "segmented", "labeledslider", "开关", "复选", "三态", "单选", "滑块"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Inputs,
            title = "表单与导入",
            subtitle = "输入、步进与导入",
            icon = KlickIcons.UploadFile,
            accent = KlickAccent.Blue,
            keywords = listOf("textfield", "stepper", "unit", "dropzone", "input", "输入", "步进", "导入"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Menus,
            title = "浮层菜单",
            subtitle = "下拉与弹出菜单",
            icon = KlickIcons.KeyboardArrowDown,
            accent = KlickAccent.Yellow,
            keywords = listOf("dropdown", "menu", "popup", "popupmenu", "select", "下拉", "菜单", "弹出菜单", "选择器"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.CardsAndRows,
            title = "卡片与行",
            subtitle = "卡片与列表行",
            icon = Icons.Outlined.Dashboard,
            accent = KlickAccent.Purple,
            keywords = listOf("expandable", "expandablecard", "listitem", "resultcard", "settingrow", "bento", "gridcard", "section", "卡片", "折叠", "列表行", "设置行"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Navigation,
            title = "导航骨架",
            subtitle = "导航与页面骨架",
            icon = Icons.Outlined.ViewCarousel,
            accent = KlickAccent.ElectricPurple,
            keywords = listOf("scaffold", "topbar", "searchtopbar", "actiontopbar", "actionmode", "bottombar", "rail", "navigationrail", "tabrow", "searchbar", "navigation", "骨架", "导航", "多选", "标签", "搜索"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.LongLists,
            title = "列表与批量",
            subtitle = "下拉刷新、快滚与批量栏",
            icon = KlickIcons.DragHandle,
            accent = KlickAccent.Yellow,
            keywords = listOf("pullrefresh", "pull", "refresh", "fastscroller", "scroller", "bottomactionmenu", "actionmenu", "batch", "multiselect", "lazycolumn", "lazygrid", "下拉刷新", "快速滚动", "滑块", "长列表", "多选", "批量操作"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Overlays,
            title = "弹窗反馈",
            subtitle = "弹窗、抽屉与提示",
            icon = Icons.Outlined.ViewAgenda,
            accent = KlickAccent.Coral,
            keywords = listOf("modal", "alert", "drawer", "toast", "toasthost", "snackbar", "undo", "retry", "dialog", "弹窗", "抽屉", "提示", "撤销", "重试", "倒计时"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.AdaptiveAndSheets,
            title = "自适应与选择器",
            subtitle = "自适应弹窗、常驻面板与滚轮",
            icon = KlickIcons.Flip,
            accent = KlickAccent.Blue,
            keywords = listOf(
                "adaptive",
                "adaptivesheet",
                "persistent",
                "persistentsheet",
                "tabbed",
                "tabbeddialog",
                "wheel",
                "wheelpicker",
                "picker",
                "twopanel",
                "twopanelbox",
                "collapsible",
                "collapsiblebox",
                "tablet",
                "自适应",
                "常驻面板",
                "多页签弹窗",
                "滚轮",
                "选择器",
                "双栏",
                "折叠",
                "平板",
            ),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.PreferenceSettings,
            title = "设置页示例",
            subtitle = "单选、多选、输入与主题色板",
            icon = KlickIcons.Palette,
            accent = KlickAccent.Yellow,
            keywords = listOf(
                "settings",
                "preference",
                "listpreference",
                "multiselect",
                "edittext",
                "palette",
                "themepalette",
                "settingrow",
                "klicklistpreferencerow",
                "klickmultiselectpreferencerow",
                "klickedittextpreferencerow",
                "klickthemepaletterow",
                "设置页",
                "偏好",
                "单选",
                "多选",
                "输入",
                "主题色板",
            ),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Typography,
            title = "字体排版",
            subtitle = "字体与排版比例尺",
            icon = Icons.Outlined.TextFields,
            accent = KlickAccent.Mint,
            keywords = listOf("text", "typography", "headline", "label", "body", "排版", "字体"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.Progress,
            title = "进度状态",
            subtitle = "进度与状态徽章",
            icon = KlickIcons.Bolt,
            accent = KlickAccent.Blue,
            keywords = listOf("progress", "progressbar", "loading", "indicator", "badge", "statusbadge", "进度", "加载", "状态", "徽章"),
            implemented = true,
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.DataDisplay,
            title = "数据展示",
            subtitle = "指标卡与键值表",
            icon = KlickIcons.Layers,
            accent = KlickAccent.Purple,
            keywords = listOf("stat", "statcard", "table", "keyvalue", "empty", "emptystate", "divider", "data", "数据", "指标", "表格", "空状态", "分割线"),
            implemented = true,
        ),
    )

    val allCategories: List<CatalogCategoryEntry> = listOf(featuredSurfaces) + categories

    fun findEntry(category: ComponentCategory): CatalogCategoryEntry =
        allCategories.first { it.category == category }
}
