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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.klickui.theme.KlickColors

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
    Surface("KlickSurface"),
    Buttons("KlickButton"),
    Cards("KlickCard"),
    SearchBar("KlickSearchBar"),
    BottomBar("KlickFloatingBottomBar"),
    SheetsAndDialogs("Modal & Dialog"),
    Typography("KlickText"),
}

enum class AccentToken(val label: String) {
    Yellow("电光黄"),
    Coral("珊瑚粉"),
    Mint("霓虹薄荷"),
    Blue("宝蓝"),
    Purple("香芋紫"),
    ElectricPurple("电光紫"),
}

fun AccentToken.resolve(colors: KlickColors): Color = when (this) {
    AccentToken.Yellow -> colors.accentYellow
    AccentToken.Coral -> colors.accentCoral
    AccentToken.Mint -> colors.accentMint
    AccentToken.Blue -> colors.accentBlue
    AccentToken.Purple -> colors.accentPurple
    AccentToken.ElectricPurple -> colors.accentElectricPurple
}

@Immutable
data class ComponentCatalogItem(
    val page: ComponentPage,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: AccentToken,
    val keywords: List<String>,
)

object ShowcaseCatalog {
    val featuredSurface = ComponentCatalogItem(
        page = ComponentPage.Surface,
        title = "KlickSurface 物理按压材质",
        subtitle = "1.5dp 描边 · 硬偏移投影 · 100ms 位移",
        icon = Icons.Outlined.TouchApp,
        accent = AccentToken.Yellow,
        keywords = listOf("surface", "modifier", "klickSurface", "shadow", "press", "物理", "按压", "描边", "投影"),
    )

    val items: List<ComponentCatalogItem> = listOf(
        ComponentCatalogItem(
            page = ComponentPage.Buttons,
            title = "KlickButton",
            subtitle = "主按钮、图标按钮与禁用态",
            icon = Icons.Outlined.SmartButton,
            accent = AccentToken.Coral,
            keywords = listOf("button", "icon", "primary", "accent", "destructive", "按钮"),
        ),
        ComponentCatalogItem(
            page = ComponentPage.Cards,
            title = "KlickCard",
            subtitle = "Bento 高亮卡与 3 列矩阵卡",
            icon = Icons.Outlined.Dashboard,
            accent = AccentToken.Mint,
            keywords = listOf("card", "bento", "tool", "action", "卡片"),
        ),
        ComponentCatalogItem(
            page = ComponentPage.SearchBar,
            title = "KlickSearchBar",
            subtitle = "聚焦微沉与建议下拉",
            icon = Icons.Outlined.Search,
            accent = AccentToken.Blue,
            keywords = listOf("search", "input", "suggestions", "搜索", "输入框"),
        ),
        ComponentCatalogItem(
            page = ComponentPage.BottomBar,
            title = "FloatingBottomBar",
            subtitle = "64dp 悬浮胶囊四标签导航",
            icon = Icons.Outlined.ViewCarousel,
            accent = AccentToken.Yellow,
            keywords = listOf("bottom", "bar", "navigation", "tab", "capsule", "底部", "导航栏", "胶囊"),
        ),
        ComponentCatalogItem(
            page = ComponentPage.SheetsAndDialogs,
            title = "Modal & Dialog",
            subtitle = "底部抽屉、标准与警示弹窗",
            icon = Icons.Outlined.ViewAgenda,
            accent = AccentToken.ElectricPurple,
            keywords = listOf("modal", "sheet", "dialog", "alert", "toast", "抽屉", "弹窗"),
        ),
        ComponentCatalogItem(
            page = ComponentPage.Typography,
            title = "KlickText",
            subtitle = "8 级无衬线粗体排版系统",
            icon = Icons.Outlined.TextFields,
            accent = AccentToken.Purple,
            keywords = listOf("text", "typography", "headline", "label", "body", "文字", "排版"),
        ),
    )

    val allSearchable: List<ComponentCatalogItem> = listOf(featuredSurface) + items
}
