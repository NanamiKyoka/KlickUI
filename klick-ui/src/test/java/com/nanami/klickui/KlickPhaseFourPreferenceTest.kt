package com.nanami.klickui

import androidx.compose.ui.graphics.Color
import com.nanami.klickui.components.preferences.KlickThemePaletteDefaults
import com.nanami.klickui.components.preferences.KlickThemePalettePreset
import com.nanami.klickui.components.preferences.canConfirmKlickMultiSelect
import com.nanami.klickui.components.preferences.formatKlickMultiSelectSummary
import com.nanami.klickui.components.preferences.resolveKlickEditTextSubmitValue
import com.nanami.klickui.components.preferences.resolveKlickEditTextSummary
import com.nanami.klickui.components.preferences.resolveKlickEditTextValidation
import com.nanami.klickui.components.preferences.resolveKlickListPreferenceSummary
import com.nanami.klickui.components.preferences.resolveKlickSelectedPaletteIndex
import com.nanami.klickui.components.preferences.resolveKlickSelectedPaletteIndexById
import com.nanami.klickui.components.preferences.toggleKlickMultiSelectOption
import com.nanami.klickui.theme.KlickAccentStyle
import com.nanami.klickui.theme.KlickColorSeed
import com.nanami.klickui.theme.KlickThemeSpec
import com.nanami.klickui.theme.contrastRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KlickPhaseFourPreferenceTest {
    @Test
    fun listPreferenceSummaryResolvesSelectedLabelFormatterAndPlaceholder() {
        val options = listOf("png", "webp", "jpeg")
        val labels = mapOf("png" to "PNG 无损", "webp" to "WebP 高效", "jpeg" to "JPEG 标准")

        assertEquals(
            "WebP 高效",
            resolveKlickListPreferenceSummary(
                options = options,
                selectedOption = "webp",
                optionLabel = { labels[it].orEmpty() },
                placeholder = "请选择",
            ),
        )
        assertEquals(
            "当前：PNG 无损",
            resolveKlickListPreferenceSummary(
                options = options,
                selectedOption = "png",
                optionLabel = { labels[it].orEmpty() },
                summaryFormatter = { "当前：${labels[it]}" },
                placeholder = "请选择",
            ),
        )
        assertEquals(
            "请选择",
            resolveKlickListPreferenceSummary(
                options = options,
                selectedOption = "avif",
                optionLabel = { labels[it].orEmpty() },
                placeholder = "请选择",
            ),
        )
        assertNull(
            resolveKlickListPreferenceSummary(
                options = emptyList(),
                selectedOption = "png",
                optionLabel = { it },
                placeholder = "  ",
            ),
        )
    }

    @Test
    fun multiSelectHelpersPreserveOrderFormatAndToggleCorrectly() {
        val options = listOf("A", "B", "C", "D")
        val unorderedSelection = linkedSetOf("C", "A")

        assertEquals(
            "A, C",
            formatKlickMultiSelectSummary(
                options = options,
                selectedOptions = unorderedSelection,
                optionLabel = { it },
                emptySummary = "未选择",
            ),
        )
        assertEquals(
            "A、C",
            formatKlickMultiSelectSummary(
                options = options,
                selectedOptions = unorderedSelection,
                optionLabel = { it },
                emptySummary = "未选择",
                separator = "、",
            ),
        )
        assertEquals(
            "已选 2 项 (A, C)",
            formatKlickMultiSelectSummary(
                options = options,
                selectedOptions = unorderedSelection,
                optionLabel = { it },
                emptySummary = "未选择",
                summaryFormatter = { list -> "已选 ${list.size} 项 (${list.joinToString(", ")})" },
            ),
        )
        assertEquals(
            "未选择",
            formatKlickMultiSelectSummary(
                options = options,
                selectedOptions = setOf("Z"),
                optionLabel = { it },
                emptySummary = "未选择",
            ),
        )

        val toggledAdd = toggleKlickMultiSelectOption(unorderedSelection, "B")
        assertEquals(setOf("A", "B", "C"), toggledAdd)
        val toggledRemove = toggleKlickMultiSelectOption(toggledAdd, "A")
        assertEquals(setOf("B", "C"), toggledRemove)

        assertTrue(canConfirmKlickMultiSelect(toggledRemove, minSelectedCount = 2))
        assertFalse(canConfirmKlickMultiSelect(toggledRemove, minSelectedCount = 3))
        assertTrue(canConfirmKlickMultiSelect(emptySet<String>(), minSelectedCount = -1))
    }

    @Test
    fun editTextHelpersValidateSummarizeAndTrimInput() {
        val validator: (String) -> String? = { input ->
            when {
                input.isBlank() -> "不能为空"
                input.length < 3 -> "至少 3 个字符"
                else -> null
            }
        }

        val blankResult = resolveKlickEditTextValidation("   ", validator)
        assertFalse(blankResult.isValid)
        assertEquals("不能为空", blankResult.errorMessage)

        val shortResult = resolveKlickEditTextValidation("ab", validator)
        assertFalse(shortResult.isValid)
        assertEquals("至少 3 个字符", shortResult.errorMessage)

        val validResult = resolveKlickEditTextValidation("klick_ui", validator)
        assertTrue(validResult.isValid)
        assertNull(validResult.errorMessage)

        val noValidatorResult = resolveKlickEditTextValidation("", null)
        assertTrue(noValidatorResult.isValid)
        assertNull(noValidatorResult.errorMessage)

        assertEquals("未设置", resolveKlickEditTextSummary("", emptySummary = "未设置"))
        assertEquals("90%", resolveKlickEditTextSummary("90", emptySummary = "未设置", summaryFormatter = { "$it%" }))
        assertEquals("klick", resolveKlickEditTextSubmitValue("  klick  ", trimOnConfirm = true))
        assertEquals("  klick  ", resolveKlickEditTextSubmitValue("  klick  ", trimOnConfirm = false))
    }

    @Test
    fun themePalettePresetsConnectToColorEngineAndResolveSelection() {
        val presets = KlickThemePaletteDefaults.presets
        assertTrue(presets.size >= 5)
        assertEquals(presets.size, presets.map { it.id }.distinct().size)
        presets.forEach { preset ->
            assertTrue("Missing labelRes for ${preset.id}", preset.labelRes != null)
        }

        presets.forEach { preset ->
            listOf(
                false to false,
                true to false,
                true to true,
            ).forEach { (dark, amoled) ->
                val resolved = preset.spec.resolveColors(darkTheme = dark, amoled = amoled)
                assertTrue(
                    "onPrimary contrast failed for ${preset.id}",
                    contrastRatio(resolved.onPrimary, resolved.primary) >= 4.5f,
                )
                assertTrue(
                    "onPrimaryContainer contrast failed for ${preset.id}",
                    contrastRatio(resolved.onPrimaryContainer, resolved.primaryContainer) >= 4.5f,
                )
            }
        }

        assertEquals(0, resolveKlickSelectedPaletteIndex(presets, KlickThemeSpec.Default))

        val tintedYellow = KlickThemeSpec(
            brand = KlickColorSeed.DefaultBrand,
            canvasTint = KlickColorSeed.DefaultBrand,
            accentStyle = KlickAccentStyle.Standard,
        )
        assertEquals(0, resolveKlickSelectedPaletteIndex(presets, tintedYellow))

        val softSageIndex = resolveKlickSelectedPaletteIndexById(presets, "soft_sage")
        assertTrue(softSageIndex > 0)
        assertEquals(softSageIndex, resolveKlickSelectedPaletteIndex(presets, presets[softSageIndex].spec))

        val unmatched = KlickThemePalettePreset(
            id = "custom",
            label = "Custom",
            brand = Color(0xFF123456),
        )
        assertEquals(-1, resolveKlickSelectedPaletteIndex(presets, unmatched.spec))
        assertEquals(-1, resolveKlickSelectedPaletteIndexById(presets, "missing"))
    }
}
