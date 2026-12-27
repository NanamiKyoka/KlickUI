package com.nanami.klickui.sample

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SmartButton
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
    Catalog("组件", "KlickUI", Icons.Outlined.Dashboard),
    Settings("主题与设置", "主题与设置", Icons.Outlined.Palette),
}

enum class ComponentCategory(val title: String) {
    BasicsAndButtons("基础与按钮"),
    FormsAndControls("表单与控件"),
    NavigationAndLists("导航与列表"),
    OverlaysAndDialogs("弹窗与浮层"),
    LayoutAndCards("布局与卡片"),
    DataAndStatus("数据与状态"),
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
)

object ShowcaseCatalog {
    val categories: List<CatalogCategoryEntry> = listOf(
        CatalogCategoryEntry(
            category = ComponentCategory.BasicsAndButtons,
            title = "基础与按钮",
            subtitle = "Surface、Button、按钮组与 FAB 菜单",
            icon = Icons.Outlined.SmartButton,
            accent = KlickAccent.Yellow,
            keywords = listOf("surface", "button", "buttongroup", "connected", "overflow", "splitbutton", "split", "iconbutton", "swap", "fab", "extendedfab", "fabmenu", "speeddial", "typography", "text", "iconbadge", "icons", "klickicons", "基础", "按钮", "按钮组", "连接按钮组", "溢出菜单", "分裂按钮", "下拉按钮", "悬浮菜单", "展开菜单", "折叠", "排版", "徽章", "图标"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.FormsAndControls,
            title = "表单与控件",
            subtitle = "开关、选择、滑块与双模日期时间",
            icon = KlickIcons.Tune,
            accent = KlickAccent.Mint,
            keywords = listOf("switch", "checkbox", "tristate", "radio", "chip", "inputchip", "segmented", "multisegmented", "slider", "verticalslider", "rangeslider", "textfield", "autocomplete", "autocompletedropdown", "searchable", "dropdown", "stepper", "unit", "dropzone", "datepicker", "daterangepicker", "dateinput", "timepicker", "timeinput", "表单", "开关", "复选", "多选分段", "滑块", "垂直滑块", "输入", "自动补全", "可搜索下拉", "过滤下拉", "日期", "日期输入", "时间", "时间输入", "双模切换"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.NavigationAndLists,
            title = "导航与列表",
            subtitle = "折叠顶栏、常驻侧栏、可展开 Rail 与列表",
            icon = Icons.Outlined.ViewCarousel,
            accent = KlickAccent.Blue,
            keywords = listOf("topbar", "mediumtopbar", "largetopbar", "collapsingtopbar", "scrollbehavior", "tabrow", "scrollabletabrow", "navbadge", "bottombar", "navigationrail", "expandedrail", "searchbar", "searchview", "floatingtoolbar", "dockedtoolbar", "toolbar", "pullrefresh", "fastscroller", "bottomactionmenu", "scaffold", "navigationdrawer", "permanentdrawer", "permanentnavigationdrawer", "sidesheet", "drawer", "reorder", "reorderable", "drag", "swipe", "groupedlist", "导航", "顶栏", "折叠顶栏", "大标题顶栏", "滚动联动", "角标", "可滚动页签", "侧边栏", "常驻侧栏", "展开导航栏", "抽屉", "侧边抽屉", "工具栏", "悬浮工具栏", "停靠工具栏", "展开搜索", "全屏搜索", "拖拽", "排序", "侧滑", "刷新", "快滚", "批量", "分组列表"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.OverlaysAndDialogs,
            title = "弹窗与浮层",
            subtitle = "弹窗、全屏表单、抽屉与级联菜单",
            icon = Icons.Outlined.ViewAgenda,
            accent = KlickAccent.Coral,
            keywords = listOf("alertdialog", "modaldialog", "fullscreendialog", "fullscreen", "bottomdrawer", "adaptivesheet", "persistentsheet", "tabbeddialog", "dropdown", "popupmenu", "submenu", "cascading", "toast", "弹窗", "全屏弹窗", "全屏表单", "抽屉", "菜单", "级联菜单", "子菜单", "勾选菜单", "提示"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.LayoutAndCards,
            title = "布局与卡片",
            subtitle = "Bento、轮播、列表行与滚轮",
            icon = Icons.Outlined.Dashboard,
            accent = KlickAccent.Purple,
            keywords = listOf("bento", "toolgrid", "carousel", "hero", "multibrowse", "pager", "listitem", "expandable", "collapsible", "twopanel", "wheelpicker", "布局", "卡片", "轮播", "横滑", "画廊", "列表行", "折叠", "双栏", "滚轮"),
        ),
        CatalogCategoryEntry(
            category = ComponentCategory.DataAndStatus,
            title = "数据与状态",
            subtitle = "进度、指标卡、键值表与空态",
            icon = KlickIcons.Bolt,
            accent = KlickAccent.ElectricPurple,
            keywords = listOf("progress", "circularprogress", "loading", "statusbadge", "badge", "badgebox", "avatar", "avatargroup", "banner", "skeleton", "statcard", "keyvaluetable", "resultcard", "emptystate", "divider", "进度", "环形进度", "加载", "角标", "红点", "头像", "头像组", "横幅", "骨架屏", "指标", "表格", "空状态", "分割线"),
        ),
    )
}
