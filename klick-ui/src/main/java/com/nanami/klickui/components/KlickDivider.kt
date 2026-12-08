package com.nanami.klickui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanami.klickui.theme.KlickTheme

enum class KlickDividerOrientation {
    Horizontal,
    Vertical,
}

@Composable
fun KlickDivider(
    modifier: Modifier = Modifier,
    orientation: KlickDividerOrientation = KlickDividerOrientation.Horizontal,
    thickness: Dp = KlickTheme.elevation.borderWidth,
    color: Color = KlickTheme.colors.outline,
) {
    val sizeModifier = when (orientation) {
        KlickDividerOrientation.Horizontal -> Modifier
            .fillMaxWidth()
            .height(thickness)
        KlickDividerOrientation.Vertical -> Modifier
            .fillMaxHeight()
            .width(thickness)
    }
    Box(
        modifier = modifier
            .then(sizeModifier)
            .background(color),
    )
}

@Preview(name = "KlickDivider Light", showBackground = true)
@Composable
private fun KlickDividerLightPreview() {
    KlickDividerPreviewContent(darkTheme = false)
}

@Preview(
    name = "KlickDivider Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun KlickDividerDarkPreview() {
    KlickDividerPreviewContent(darkTheme = true)
}

@Composable
private fun KlickDividerPreviewContent(darkTheme: Boolean) {
    KlickTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .background(KlickTheme.colors.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KlickDivider()
            KlickDivider(color = KlickTheme.colors.outline.copy(alpha = 0.25f), thickness = 1.dp)
            Row(
                modifier = Modifier.height(24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KlickText(text = "左列", style = KlickTextStyle.LabelMedium)
                KlickDivider(orientation = KlickDividerOrientation.Vertical)
                KlickText(text = "右列", style = KlickTextStyle.LabelMedium)
            }
        }
    }
}
