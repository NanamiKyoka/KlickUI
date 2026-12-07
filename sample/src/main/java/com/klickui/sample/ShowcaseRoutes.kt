package com.klickui.sample

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartButton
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
    Components("组件", "KlickUI", Icons.Outlined.Dashboard),
    Tokens("令牌", "设计令牌", Icons.Outlined.Layers),
    Search("搜索", "搜索组件", Icons.Outlined.Search),
    Settings("设置", "演示设置", Icons.Outlined.Settings),
}

enum class ComponentPage(val title: String) {
    Foundation("基础容器与图标"),
    Controls("交互按钮与表单"),
    CardsAndGrids("卡片与工具矩阵"),
    NavigationAndSearch("导航与检索"),
    OverlaysAndFeedback("弹窗与反馈"),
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
data class ComponentCatalogItem(
    val page: ComponentPage,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: KlickAccent,
    val keywords: List<String>,
)

@Immutable
data class ToolMatrixSpecimen(
    val title: String,
    val icon: ImageVector,
    val accent: KlickAccent,
    val targetPage: ComponentPage,
)

object ShowcaseCatalog {
    val bentoGroups: List<ComponentCatalogItem> = listOf(
        ComponentCatalogItem(
            page = ComponentPage.Foundation,
            title = "基础容器",
            subtitle = "KlickSurface · KlickIconBadge · KlickText",
            icon = Icons.Outlined.TouchApp,
            accent = KlickAccent.Yellow,
            keywords = listOf("surface", "badge", "text", "foundation", "容器", "图标", "排版"),
        ),
        ComponentCatalogItem(
            page = ComponentPage.Controls,
            title = "按钮与控件",
            subtitle = "Button · Switch · Chip · Field · Slider",
            icon = Icons.Outlined.SmartButton,
            accent = KlickAccent.Coral,
            keywords = listOf("button", "iconbutton", "switch", "chip", "textfield", "slider", "按钮", "开关", "滑块"),
        ),
        ComponentCatalogItem(
            page = ComponentPage.CardsAndGrids,
            title = "卡片矩阵",
            subtitle = "BentoCard · ToolGridCard · SectionHeader",
            icon = Icons.Outlined.Dashboard,
            accent = KlickAccent.Mint,
            keywords = listOf("bento", "card", "grid", "section", "卡片", "矩阵"),
        ),
        ComponentCatalogItem(
            page = ComponentPage.NavigationAndSearch,
            title = "导航检索",
            subtitle = "FloatingBottomBar · SearchBar · TopBar",
            icon = Icons.Outlined.ViewCarousel,
            accent = KlickAccent.ElectricPurple,
            keywords = listOf("bottombar", "topbar", "searchbar", "navigation", "导航", "搜索"),
        ),
    )

    val overlayGroup = ComponentCatalogItem(
        page = ComponentPage.OverlaysAndFeedback,
        title = "弹窗与反馈",
        subtitle = "ModalDialog · AlertDialog · BottomDrawer · ToastBanner",
        icon = Icons.Outlined.ViewAgenda,
        accent = KlickAccent.Blue,
        keywords = listOf("modal", "alert", "drawer", "toast", "dialog", "弹窗", "抽屉", "提示"),
    )

    val allGroups: List<ComponentCatalogItem> = bentoGroups + overlayGroup

    val toolSpecimens: List<ToolMatrixSpecimen> = listOf(
        ToolMatrixSpecimen("图片压缩", KlickIcons.Compress, KlickAccent.Coral, ComponentPage.CardsAndGrids),
        ToolMatrixSpecimen("格式转换", KlickIcons.SwapHoriz, KlickAccent.Blue, ComponentPage.Controls),
        ToolMatrixSpecimen("二维码", KlickIcons.QrCodeScanner, KlickAccent.Mint, ComponentPage.NavigationAndSearch),
        ToolMatrixSpecimen("水平仪", KlickIcons.Straighten, KlickAccent.Purple, ComponentPage.Foundation),
        ToolMatrixSpecimen("倒计时", KlickIcons.Timer, KlickAccent.ElectricPurple, ComponentPage.OverlaysAndFeedback),
        ToolMatrixSpecimen("计算器", KlickIcons.Calculate, KlickAccent.Yellow, ComponentPage.Foundation),
    )
}
