package com.nanami.klickui

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.dp
import com.nanami.klickui.icons.KlickIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickIconsTest {

    @Test
    fun allBuiltInIconsBuildWithConsistentViewportAndPaths() {
        val icons: List<Pair<String, ImageVector>> = listOf(
            "Search" to KlickIcons.Search,
            "Close" to KlickIcons.Close,
            "ArrowOutward" to KlickIcons.ArrowOutward,
            "ArrowForward" to KlickIcons.ArrowForward,
            "ArrowBack" to KlickIcons.ArrowBack,
            "ChevronRight" to KlickIcons.ChevronRight,
            "KeyboardArrowDown" to KlickIcons.KeyboardArrowDown,
            "MoreVert" to KlickIcons.MoreVert,
            "DragHandle" to KlickIcons.DragHandle,
            "History" to KlickIcons.History,
            "Menu" to KlickIcons.Menu,
            "Home" to KlickIcons.Home,
            "Add" to KlickIcons.Add,
            "Remove" to KlickIcons.Remove,
            "Edit" to KlickIcons.Edit,
            "Delete" to KlickIcons.Delete,
            "ContentCopy" to KlickIcons.ContentCopy,
            "Share" to KlickIcons.Share,
            "Download" to KlickIcons.Download,
            "UploadFile" to KlickIcons.UploadFile,
            "SelectAll" to KlickIcons.SelectAll,
            "Flip" to KlickIcons.Flip,
            "SwapHoriz" to KlickIcons.SwapHoriz,
            "Tune" to KlickIcons.Tune,
            "Settings" to KlickIcons.Settings,
            "Refresh" to KlickIcons.Refresh,
            "FilterList" to KlickIcons.FilterList,
            "Sort" to KlickIcons.Sort,
            "Check" to KlickIcons.Check,
            "Warning" to KlickIcons.Warning,
            "Info" to KlickIcons.Info,
            "Star" to KlickIcons.Star,
            "Bookmark" to KlickIcons.Bookmark,
            "Bolt" to KlickIcons.Bolt,
            "Person" to KlickIcons.Person,
            "TouchApp" to KlickIcons.TouchApp,
            "Inbox" to KlickIcons.Inbox,
            "Timer" to KlickIcons.Timer,
            "Visibility" to KlickIcons.Visibility,
            "VisibilityOff" to KlickIcons.VisibilityOff,
            "GridView" to KlickIcons.GridView,
            "Layers" to KlickIcons.Layers,
            "Widgets" to KlickIcons.Widgets,
            "Calculate" to KlickIcons.Calculate,
            "QrCodeScanner" to KlickIcons.QrCodeScanner,
            "Compress" to KlickIcons.Compress,
            "Straighten" to KlickIcons.Straighten,
            "Description" to KlickIcons.Description,
            "Palette" to KlickIcons.Palette,
            "Folder" to KlickIcons.Folder,
            "Image" to KlickIcons.Image,
        )

        assertEquals(51, icons.size)
        val uniqueNames = mutableSetOf<String>()
        icons.forEach { (expectedName, vector) ->
            assertEquals("Klick.$expectedName", vector.name)
            assertTrue("Duplicate icon name: ${vector.name}", uniqueNames.add(vector.name))
            assertEquals(24.dp, vector.defaultWidth)
            assertEquals(24.dp, vector.defaultHeight)
            assertEquals(24f, vector.viewportWidth, 0.001f)
            assertEquals(24f, vector.viewportHeight, 0.001f)
            assertTrue("Icon $expectedName should contain path nodes", vector.root.size > 0)
            val firstPath = vector.root[0] as? VectorPath
            assertTrue(
                "Icon $expectedName should have non-empty path data",
                firstPath != null && firstPath.pathData.isNotEmpty(),
            )
        }
    }
}
