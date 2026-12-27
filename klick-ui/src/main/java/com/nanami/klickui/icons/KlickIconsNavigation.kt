package com.nanami.klickui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

internal fun klickVectorIcon(
    name: String,
    pathFillType: PathFillType = PathFillType.NonZero,
    block: PathBuilder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = "Klick.$name",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(
        fill = SolidColor(Color.Black),
        pathFillType = pathFillType,
        pathBuilder = block,
    )
}.build()

internal fun buildSearchIcon(): ImageVector = klickVectorIcon("Search") {
    moveTo(15.5f, 14f)
    horizontalLineToRelative(-0.79f)
    lineToRelative(-0.28f, -0.27f)
    curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
    curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
    reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
    reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
    curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
    lineToRelative(0.27f, 0.28f)
    verticalLineToRelative(0.79f)
    lineToRelative(5f, 4.99f)
    lineTo(20.49f, 19f)
    lineToRelative(-4.99f, -5f)
    close()
    moveTo(9.5f, 14f)
    curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
    reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
    reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
    reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
    close()
}

internal fun buildCloseIcon(): ImageVector = klickVectorIcon("Close") {
    moveTo(19f, 6.41f)
    lineTo(17.59f, 5f)
    lineTo(12f, 10.59f)
    lineTo(6.41f, 5f)
    lineTo(5f, 6.41f)
    lineTo(10.59f, 12f)
    lineTo(5f, 17.59f)
    lineTo(6.41f, 19f)
    lineTo(12f, 13.41f)
    lineTo(17.59f, 19f)
    lineTo(19f, 17.59f)
    lineTo(13.41f, 12f)
    close()
}

internal fun buildArrowOutwardIcon(): ImageVector = klickVectorIcon("ArrowOutward") {
    moveTo(6f, 6f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(8.59f)
    lineTo(5f, 17.59f)
    lineTo(6.41f, 19f)
    lineTo(16f, 9.41f)
    verticalLineTo(18f)
    horizontalLineToRelative(2f)
    verticalLineTo(6f)
    close()
}

internal fun buildArrowForwardIcon(): ImageVector = klickVectorIcon("ArrowForward") {
    moveTo(12f, 4f)
    lineToRelative(-1.41f, 1.41f)
    lineTo(16.17f, 11f)
    horizontalLineTo(4f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(12.17f)
    lineToRelative(-5.58f, 5.59f)
    lineTo(12f, 20f)
    lineToRelative(8f, -8f)
    close()
}

internal fun buildArrowBackIcon(): ImageVector = klickVectorIcon("ArrowBack") {
    moveTo(20f, 11f)
    horizontalLineTo(7.83f)
    lineToRelative(5.59f, -5.59f)
    lineTo(12f, 4f)
    lineToRelative(-8f, 8f)
    lineToRelative(8f, 8f)
    lineToRelative(1.41f, -1.41f)
    lineTo(7.83f, 13f)
    horizontalLineTo(20f)
    verticalLineToRelative(-2f)
    close()
}

internal fun buildChevronRightIcon(): ImageVector = klickVectorIcon("ChevronRight") {
    moveTo(10f, 6f)
    lineTo(8.59f, 7.41f)
    lineTo(13.17f, 12f)
    lineToRelative(-4.58f, 4.59f)
    lineTo(10f, 18f)
    lineToRelative(6f, -6f)
    close()
}

internal fun buildKeyboardArrowDownIcon(): ImageVector = klickVectorIcon("KeyboardArrowDown") {
    moveTo(7.41f, 8.59f)
    lineTo(12f, 13.17f)
    lineToRelative(4.59f, -4.58f)
    lineTo(18f, 10f)
    lineToRelative(-6f, 6f)
    lineToRelative(-6f, -6f)
    close()
}

internal fun buildMoreVertIcon(): ImageVector = klickVectorIcon("MoreVert") {
    moveTo(12f, 8f)
    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
    reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
    reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
    reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
    close()
    moveTo(12f, 10f)
    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
    reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
    reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
    reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
    close()
    moveTo(12f, 16f)
    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
    reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
    reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
    reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
    close()
}

internal fun buildDragHandleIcon(): ImageVector = klickVectorIcon("DragHandle") {
    moveTo(20f, 9f)
    horizontalLineTo(4f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(16f)
    verticalLineTo(9f)
    close()
    moveTo(4f, 15f)
    horizontalLineToRelative(16f)
    verticalLineToRelative(-2f)
    horizontalLineTo(4f)
    verticalLineToRelative(2f)
    close()
}

internal fun buildHistoryIcon(): ImageVector = klickVectorIcon("History") {
    moveTo(13f, 3f)
    curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
    horizontalLineTo(1f)
    lineToRelative(3.89f, 3.89f)
    lineToRelative(0.07f, 0.14f)
    lineTo(9f, 12f)
    horizontalLineTo(6f)
    curveToRelative(0f, -3.87f, 3.13f, -7f, 7f, -7f)
    reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
    reflectiveCurveToRelative(-3.13f, 7f, -7f, 7f)
    curveToRelative(-1.93f, 0f, -3.68f, -0.79f, -4.94f, -2.06f)
    lineToRelative(-1.42f, 1.42f)
    curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
    curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
    reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
    close()
    moveTo(12f, 8f)
    verticalLineToRelative(5f)
    lineToRelative(4.28f, 2.54f)
    lineToRelative(0.72f, -1.21f)
    lineToRelative(-3.5f, -2.08f)
    verticalLineTo(8f)
    horizontalLineTo(12f)
    close()
}

internal fun buildMenuIcon(): ImageVector = klickVectorIcon("Menu") {
    moveTo(3f, 18f)
    horizontalLineToRelative(18f)
    verticalLineToRelative(-2f)
    horizontalLineTo(3f)
    verticalLineToRelative(2f)
    close()
    moveTo(3f, 13f)
    horizontalLineToRelative(18f)
    verticalLineToRelative(-2f)
    horizontalLineTo(3f)
    verticalLineToRelative(2f)
    close()
    moveTo(3f, 6f)
    verticalLineToRelative(2f)
    horizontalLineToRelative(18f)
    verticalLineTo(6f)
    horizontalLineTo(3f)
    close()
}

internal fun buildHomeIcon(): ImageVector = klickVectorIcon("Home") {
    moveTo(12f, 5.69f)
    lineToRelative(5f, 4.5f)
    verticalLineTo(18f)
    horizontalLineToRelative(-2f)
    verticalLineToRelative(-6f)
    horizontalLineTo(9f)
    verticalLineToRelative(6f)
    horizontalLineTo(7f)
    verticalLineToRelative(-7.81f)
    lineToRelative(5f, -4.5f)
    close()
    moveTo(12f, 3f)
    lineTo(2f, 12f)
    horizontalLineToRelative(3f)
    verticalLineToRelative(8f)
    horizontalLineToRelative(6f)
    verticalLineToRelative(-6f)
    horizontalLineToRelative(2f)
    verticalLineToRelative(6f)
    horizontalLineToRelative(6f)
    verticalLineToRelative(-8f)
    horizontalLineToRelative(3f)
    lineTo(12f, 3f)
    close()
}
