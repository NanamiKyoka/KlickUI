# KlickUI — Icons (`com.nanami.klickui.icons`)

## Rules & Usage

- `KlickIcons` (`com.nanami.klickui.icons.KlickIcons`) exposes **only** the 41 `ImageVector` properties listed in the `AUTO-API` table below.
- **Never invent icon names** (common hallucinated names that do **NOT** exist in `KlickIcons`: `Home`, `Settings`, `DarkMode`, `LightMode`, `Visibility`, `VisibilityOff`, `Calendar`, `Schedule`, `Clock`, `Folder`, `Image`, `Copy`, `Refresh`, `Sync`, `Menu`, `Back`, `Filter`, `Sort`, `Error`, `Notification`, `Mail`, `Lock`, `Key`).
- Need an icon not in the 41 built-ins? Provide your own `ImageVector` / `Painter` (e.g., Android drawable `painterResource(...)` or a project-defined icon set) and render it through `KlickIcon`.

### Closest Built-in Substitutions
| Common Concept | Use in `KlickIcons` |
| :--- | :--- |
| Copy | `KlickIcons.ContentCopy` (not `Copy`) |
| Back / Forward / External | `KlickIcons.ArrowBack`, `KlickIcons.ArrowForward`, `KlickIcons.ArrowOutward` |
| Expand / Next chevron | `KlickIcons.KeyboardArrowDown`, `KlickIcons.ChevronRight` |
| Overflow / More | `KlickIcons.MoreVert` |
| Settings / Adjust / Filter | `KlickIcons.Tune` |
| File / Document | `KlickIcons.Description`, `KlickIcons.UploadFile` |
| Time / Clock / History | `KlickIcons.Timer`, `KlickIcons.History` |
| Success / Confirm | `KlickIcons.Check` |
| Swap / Invert | `KlickIcons.SwapHoriz`, `KlickIcons.Flip` |

---

## Minimal Compilable Usage

```kotlin
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanami.klickui.components.foundation.KlickIcon
import com.nanami.klickui.icons.KlickIcons
import com.nanami.klickui.theme.KlickTheme

@Composable
fun IconSample() {
    KlickIcon(
        imageVector = KlickIcons.ContentCopy,
        contentDescription = "Copy",
        tint = KlickTheme.colors.onSurface,
        modifier = Modifier.size(20.dp),
    )
}
```

---

## Do / Don't Pitfalls

- **DO** always verify every `KlickIcons.<Name>` against the table below before emitting code.
- **DO** pass `contentDescription = null` on decorative icons inside buttons/rows that already carry a text label, and a meaningful string on standalone icon buttons.
- **DON'T** pass `tint` as default `LocalKlickContentColor.current` when rendering a multi-color `Painter` with `KlickIcon(painter = ...)` — pass `tint = Color.Unspecified` to preserve original colors.

<!-- AUTO-API:START -->
## Public API (`com.nanami.klickui.icons`)

`object KlickIcons` — `41` icons (`ImageVector`):

| Category | Icons |
| :--- | :--- |
| Navigation (10) | `Search`, `Close`, `ArrowOutward`, `ArrowForward`, `ArrowBack`, `ChevronRight`, `KeyboardArrowDown`, `MoreVert`, `DragHandle`, `History` |
| Actions (12) | `Add`, `Remove`, `Edit`, `Delete`, `ContentCopy`, `Share`, `Download`, `UploadFile`, `SelectAll`, `Flip`, `SwapHoriz`, `Tune` |
| Status (10) | `Check`, `Warning`, `Info`, `Star`, `Bookmark`, `Bolt`, `Person`, `TouchApp`, `Inbox`, `Timer` |
| Media (9) | `GridView`, `Layers`, `Widgets`, `Calculate`, `QrCodeScanner`, `Compress`, `Straighten`, `Description`, `Palette` |
<!-- AUTO-API:END -->
