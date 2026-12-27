#!/usr/bin/env python3
from __future__ import annotations

import re
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parent
REPO_ROOT = SCRIPTS_DIR.parent
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import klick_docs  # noqa: E402


class TestFindCommand(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.index = klick_docs.load_docs_index(REPO_ROOT)

    def test_find_single_english_keyword(self) -> None:
        output, code = klick_docs.cmd_find(self.index, ["slider"], limit=8)
        self.assertEqual(code, 0)
        self.assertIn("KlickSlider", output)
        self.assertIn("KlickRangeSlider", output)
        self.assertIn("docs/ai/controls.md", output)
        self.assertIn("Disambiguation:", output)
        self.assertIn("scripts/klick_docs.py get", output)

    def test_find_multi_english_keywords_with_disambiguation(self) -> None:
        output, code = klick_docs.cmd_find(self.index, ["tab", "badge", "dialog"], limit=8)
        self.assertEqual(code, 0)
        self.assertIn("KlickTabbedDialog", output)
        self.assertIn("KlickBadge", output)
        self.assertIn("KlickTabRow", output)
        self.assertIn("Disambiguation:", output)

    def test_find_chinese_keywords(self) -> None:
        output, code = klick_docs.cmd_find(self.index, ["底部", "抽屉"], limit=5)
        self.assertEqual(code, 0)
        self.assertIn("1. **`KlickBottomDrawer`**", output)
        self.assertIn("docs/ai/overlays.md", output)
        self.assertIn("Disambiguation:", output)

    def test_find_mixed_chinese_english_and_limit(self) -> None:
        output, code = klick_docs.cmd_find(self.index, ["弹窗", "dialog"], limit=3)
        self.assertEqual(code, 0)
        self.assertIn("Component Matches (3/", output)
        numbered = re.findall(r"^\d+\.\s+\*\*`", output, flags=re.MULTILINE)
        self.assertEqual(len(numbered), 3)


class TestGetCommand(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.index = klick_docs.load_docs_index(REPO_ROOT)

    def test_get_single_component_and_examples_flag(self) -> None:
        compact_out, compact_code = klick_docs.cmd_get(self.index, ["KlickBadgeBox"], include_examples=False)
        self.assertEqual(compact_code, 0)
        self.assertIn("com.nanami.klickui.components.display", compact_out)
        self.assertIn("`KlickBadge.kt`", compact_out)
        self.assertIn("### Disambiguation", compact_out)
        self.assertIn("### Pitfalls", compact_out)
        self.assertIn("fun KlickBadgeBox(", compact_out)
        self.assertNotIn("### Minimal Compilable Usage", compact_out)
        self.assertIn("--examples", compact_out)

        with_examples, ex_code = klick_docs.cmd_get(self.index, ["KlickBadgeBox"], include_examples=True)
        self.assertEqual(ex_code, 0)
        self.assertIn("### Minimal Compilable Usage", with_examples)
        self.assertIn("InboxBadgeButton", with_examples)
        self.assertNotIn("pass `--examples`", with_examples)

    def test_get_batch_case_insensitive_and_dedup(self) -> None:
        output, code = klick_docs.cmd_get(
            self.index,
            ["klicktopbar", "KLICKTOPBAR", "KlickBadgeBox", "klickbadge"],
            include_examples=False,
        )
        self.assertEqual(code, 0)
        self.assertEqual(output.count("(`KlickTopBar.kt`)"), 1)
        self.assertEqual(output.count("(`KlickBadge.kt`)"), 1)
        self.assertLess(output.index("KlickTopBar.kt"), output.index("KlickBadge.kt"))

    def test_get_secondary_symbol_reverse_lookup(self) -> None:
        cases = [
            ("KlickBadgeBox", "KlickBadge.kt", "com.nanami.klickui.components.display"),
            ("KlickTriStateCheckbox", "KlickCheckbox.kt", "com.nanami.klickui.components.controls"),
            ("KlickPopover", "KlickTooltip.kt", "com.nanami.klickui.components.overlays"),
            ("KlickAvatarGroup", "KlickAvatar.kt", "com.nanami.klickui.components.display"),
            ("KlickDialogActions", "KlickModalDialog.kt", "com.nanami.klickui.components.overlays"),
            ("KlickPopupMenuEntry.Item", "KlickPopupMenu.kt", "com.nanami.klickui.components.overlays"),
            ("klickShadowSafeVerticalScroll", "KlickShadowOverflow.kt", "com.nanami.klickui.components.foundation"),
        ]
        for symbol, expected_file, expected_pkg in cases:
            with self.subTest(symbol=symbol):
                output, code = klick_docs.cmd_get(self.index, [symbol], include_examples=False)
                self.assertEqual(code, 0)
                self.assertIn(f"`{expected_file}`", output)
                self.assertIn(f"`{expected_pkg}`", output)

        popover_out, _ = klick_docs.cmd_get(self.index, ["KlickPopover"], include_examples=False)
        self.assertIn("KlickPopover", popover_out)
        self.assertNotIn("focusable hover", popover_out)

    def test_get_preserves_multiline_nested_pitfalls(self) -> None:
        popup_out, code = klick_docs.cmd_get(self.index, ["KlickPopupMenu"], include_examples=False)
        self.assertEqual(code, 0)
        self.assertIn("  - `highlighted = true`", popup_out)
        self.assertIn("  - `selected: Boolean?`", popup_out)
        self.assertIn("  - `trailingText: String?`", popup_out)

        avatar_out, code = klick_docs.cmd_get(self.index, ["KlickAvatarGroup"], include_examples=False)
        self.assertEqual(code, 0)
        self.assertIn("  - Fallback order is", avatar_out)
        self.assertIn("  - In `KlickAvatarGroup`, set `ringColor`", avatar_out)

    def test_get_unknown_symbols_suggestions_and_exit_code(self) -> None:
        miss_out, miss_code = klick_docs.cmd_get(self.index, ["KlickBadg"], include_examples=False)
        self.assertNotEqual(miss_code, 0)
        self.assertIn("## Not Found", miss_out)
        self.assertIn("`KlickBadg`", miss_out)
        self.assertIn("`KlickBadge`", miss_out)

        partial_out, partial_code = klick_docs.cmd_get(
            self.index,
            ["KlickBadg", "KlickTopBar"],
            include_examples=False,
        )
        self.assertEqual(partial_code, 0)
        self.assertIn("`KlickTopBar.kt`", partial_out)
        self.assertIn("## Not Found", partial_out)
        self.assertIn("`KlickBadge`", partial_out)


class TestIconsCommand(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.index = klick_docs.load_docs_index(REPO_ROOT)

    def test_icons_full_whitelist_matches_icons_doc(self) -> None:
        icons_doc = (REPO_ROOT / "docs" / "ai" / "icons.md").read_text(encoding="utf-8")
        count_match = re.search(r"`object KlickIcons`\s+—\s+`(\d+)`\s+icons", icons_doc)
        self.assertIsNotNone(count_match)
        expected_total = int(count_match.group(1))

        output, code = klick_docs.cmd_icons(self.index, [])
        self.assertEqual(code, 0)
        self.assertEqual(self.index.icons.total, expected_total)
        self.assertIn(f"({expected_total} built-in icons)", output)
        for cat in ("Navigation", "Actions", "Status", "Media"):
            self.assertIn(f"**{cat}", output)
        self.assertIn("ImageVector", output)
        self.assertIn("never invent", output)

    def test_icons_filter_keywords_and_substitutions(self) -> None:
        output, code = klick_docs.cmd_icons(self.index, ["copy", "sort", "filter", "back"])
        self.assertEqual(code, 0)
        self.assertIn("`KlickIcons.ContentCopy`", output)
        self.assertIn("`KlickIcons.Sort`", output)
        self.assertIn("`KlickIcons.FilterList`", output)
        self.assertIn("`KlickIcons.ArrowBack`", output)
        self.assertIn("Closest Built-in Substitutions", output)
        self.assertIn("never invent", output)

        alias_out, alias_code = klick_docs.cmd_icons(self.index, ["clock"])
        self.assertEqual(alias_code, 0)
        self.assertIn("`KlickIcons.Timer`", alias_out)
        self.assertIn("`KlickIcons.History`", alias_out)


class TestRulesCommand(unittest.TestCase):
    def test_rules_extracts_core_constraints_without_routing_table(self) -> None:
        output, code = klick_docs.cmd_rules(REPO_ROOT)
        self.assertEqual(code, 0)
        for expected in (
            "Theme Root",
            "Zero Material3",
            "Hard-Shadow Clipping Protection",
            "Pure-Kotlin Date / Time",
            "Icons Whitelist",
            "State Hoisting",
        ):
            self.assertIn(expected, output)
        self.assertNotIn("Component Routing Table", output)
        self.assertNotIn("Minimal Root Setup", output)


class TestCrossDirectoryExecution(unittest.TestCase):
    def test_cli_runs_from_external_working_directory(self) -> None:
        script_path = str(REPO_ROOT / "scripts" / "klick_docs.py")
        with tempfile.TemporaryDirectory() as tmp_dir:
            for args, expected_snippet in (
                (["rules"], "Hard-Shadow Clipping Protection"),
                (["find", "底部", "抽屉"], "KlickBottomDrawer"),
                (["get", "KlickTopBar", "KlickBadgeBox"], "com.nanami.klickui.components.navigation"),
                (["icons", "copy", "back"], "KlickIcons.ContentCopy"),
            ):
                with self.subTest(args=args):
                    proc = subprocess.run(
                        [sys.executable, script_path, *args],
                        cwd=tmp_dir,
                        capture_output=True,
                        text=True,
                        encoding="utf-8",
                    )
                    self.assertEqual(proc.returncode, 0, msg=proc.stderr)
                    self.assertIn(expected_snippet, proc.stdout)

            bad_proc = subprocess.run(
                [sys.executable, script_path, "get", "DefinitelyNotAKlickSymbol"],
                cwd=tmp_dir,
                capture_output=True,
                text=True,
                encoding="utf-8",
            )
            self.assertNotEqual(bad_proc.returncode, 0)
            self.assertIn("Not Found", bad_proc.stdout)


if __name__ == "__main__":
    unittest.main()
