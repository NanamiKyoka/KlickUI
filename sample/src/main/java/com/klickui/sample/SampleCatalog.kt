package com.klickui.sample

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Difference
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Transform
import androidx.compose.material.icons.outlined.ViewDay
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.klickui.theme.KlickColors

enum class AccentTone {
    Yellow,
    Coral,
    Mint,
    Blue,
    Purple,
    BlueOrElectricPurple,
}

fun AccentTone.resolveColor(colors: KlickColors): Color = when (this) {
    AccentTone.Yellow -> colors.accentYellow
    AccentTone.Coral -> colors.accentCoral
    AccentTone.Mint -> colors.accentMint
    AccentTone.Blue -> colors.accentBlue
    AccentTone.Purple -> if (colors.isDark) colors.accentElectricPurple else colors.accentPurple
    AccentTone.BlueOrElectricPurple -> if (colors.isDark) colors.accentElectricPurple else colors.accentBlue
}

@Immutable
data class UtilityTool(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val tone: AccentTone,
    val showArrow: Boolean = false,
)

@Immutable
data class ToolCategory(
    val title: String,
    val tools: List<UtilityTool>,
)

object SampleCatalog {
    val bentoTools: List<UtilityTool> = listOf(
        UtilityTool("calc", "计算器", Icons.Outlined.Calculate, AccentTone.Yellow, showArrow = true),
        UtilityTool("qr", "二维码扫描", Icons.Outlined.QrCodeScanner, AccentTone.Mint),
        UtilityTool("compress", "图片压缩", Icons.Outlined.Compress, AccentTone.Coral),
        UtilityTool("unit", "单位换算", Icons.Outlined.SwapHoriz, AccentTone.BlueOrElectricPurple, showArrow = true),
    )

    val categories: List<ToolCategory> = listOf(
        ToolCategory(
            title = "日常效率",
            tools = listOf(
                UtilityTool("pomodoro", "番茄专注", Icons.Outlined.Timer, AccentTone.Coral),
                UtilityTool("currency", "汇率换算", Icons.Outlined.CurrencyExchange, AccentTone.Blue),
                UtilityTool("date", "日期计算", Icons.Outlined.CalendarMonth, AccentTone.Mint),
                UtilityTool("random", "随机抽签", Icons.Outlined.Casino, AccentTone.Purple),
                UtilityTool("password", "密码生成", Icons.Outlined.Password, AccentTone.Blue),
                UtilityTool("diff", "文本对比", Icons.Outlined.Difference, AccentTone.Mint),
            ),
        ),
        ToolCategory(
            title = "图片与PDF",
            tools = listOf(
                UtilityTool("convert", "格式转换", Icons.Outlined.Transform, AccentTone.Purple),
                UtilityTool("stitch", "长图拼接", Icons.Outlined.ViewDay, AccentTone.Blue),
                UtilityTool("crop", "图片裁剪", Icons.Outlined.Crop, AccentTone.Coral),
                UtilityTool("pdf_merge", "PDF 合并", Icons.Outlined.PictureAsPdf, AccentTone.Mint),
                UtilityTool("pdf_img", "PDF 转图", Icons.Outlined.Image, AccentTone.Purple),
                UtilityTool("id_photo", "证件照", Icons.Outlined.Badge, AccentTone.Coral),
            ),
        ),
        ToolCategory(
            title = "设备与测量",
            tools = listOf(
                UtilityTool("ruler", "直尺测量", Icons.Outlined.Straighten, AccentTone.Mint),
                UtilityTool("level", "水平仪", Icons.Outlined.ScreenRotation, AccentTone.Blue),
                UtilityTool("decibel", "分贝仪", Icons.Outlined.GraphicEq, AccentTone.Coral),
                UtilityTool("compass", "指南针", Icons.Outlined.Explore, AccentTone.Purple),
                UtilityTool("speed", "网速测试", Icons.Outlined.Speed, AccentTone.Blue),
                UtilityTool("screen", "屏幕检测", Icons.Outlined.Smartphone, AccentTone.Mint),
            ),
        ),
    )

    val allTools: List<UtilityTool> = bentoTools + categories.flatMap { it.tools }

    val defaultRecentIds: List<String> = listOf("calc", "compress", "level")
    val defaultFavoriteIds: List<String> = listOf("calc", "qr", "compress", "pdf_merge", "level", "pomodoro")
}
