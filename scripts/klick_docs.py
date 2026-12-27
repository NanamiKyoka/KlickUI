#!/usr/bin/env python3
from __future__ import annotations

import argparse
import difflib
import re
import sys
from dataclasses import dataclass, field
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
START_MARKER = "<!-- AUTO-API:START -->"
END_MARKER = "<!-- AUTO-API:END -->"

MODULE_ORDER: tuple[tuple[str, str, str], ...] = (
    ("theme", "com.nanami.klickui.theme", "docs/ai/theme.md"),
    ("icons", "com.nanami.klickui.icons", "docs/ai/icons.md"),
    ("foundation", "com.nanami.klickui.components.foundation", "docs/ai/foundation.md"),
    ("controls", "com.nanami.klickui.components.controls", "docs/ai/controls.md"),
    ("display", "com.nanami.klickui.components.display", "docs/ai/display.md"),
    ("lists", "com.nanami.klickui.components.lists", "docs/ai/lists.md"),
    ("navigation", "com.nanami.klickui.components.navigation", "docs/ai/navigation.md"),
    ("overlays", "com.nanami.klickui.components.overlays", "docs/ai/overlays.md"),
    ("preferences", "com.nanami.klickui.components.preferences", "docs/ai/preferences.md"),
)

ICON_WHITELIST_REMINDER = (
    "> Note: Only the built-in `KlickIcons` listed in `docs/ai/icons.md` exist. "
    "For any other icon, provide a custom `ImageVector` / `Painter` — never invent `KlickIcons` property names."
)


def configure_stdio() -> None:
    for stream in (sys.stdout, sys.stderr):
        reconfigure = getattr(stream, "reconfigure", None)
        if callable(reconfigure):
            try:
                reconfigure(encoding="utf-8", errors="replace")
            except (OSError, ValueError):
                pass


@dataclass(frozen=True)
class TableRow:
    table_id: int
    subheading: str
    headers: tuple[str, ...]
    cells: tuple[str, ...]
    raw_line: str


@dataclass(frozen=True)
class PitfallItem:
    text: str


@dataclass(frozen=True)
class ExampleBlock:
    title: str
    content: str


@dataclass
class FileApiBlock:
    module: str
    doc_rel: str
    package: str
    file_name: str
    file_stem: str
    code: str
    symbols: list[str] = field(default_factory=list)
    composable_symbols: list[str] = field(default_factory=list)
    aliases: list[str] = field(default_factory=list)
    is_icons_table: bool = False


@dataclass
class ModuleDoc:
    key: str
    doc_rel: str
    package: str
    disambiguation_rows: list[TableRow] = field(default_factory=list)
    disambiguation_bullets: list[str] = field(default_factory=list)
    pitfalls: list[PitfallItem] = field(default_factory=list)
    examples: list[ExampleBlock] = field(default_factory=list)
    files: list[FileApiBlock] = field(default_factory=list)


@dataclass(frozen=True)
class RoutingEntry:
    scene: str
    symbols: tuple[str, ...]
    doc_rel: str


@dataclass(frozen=True)
class IconSubstitution:
    concept: str
    usage: str
    icons: tuple[str, ...]


@dataclass(frozen=True)
class IconIndex:
    total: int
    categories: tuple[tuple[str, tuple[str, ...]], ...]
    substitutions: tuple[IconSubstitution, ...]


@dataclass
class DocsIndex:
    root: Path
    modules: dict[str, ModuleDoc]
    routing: list[RoutingEntry]
    icons: IconIndex
    symbol_map: dict[str, tuple[str, FileApiBlock]]
    canonical_symbols: dict[str, str]


def split_h2_sections(text: str) -> dict[str, str]:
    sections: dict[str, list[str]] = {}
    current_heading: str | None = None
    in_fence = False

    for line in text.splitlines():
        stripped = line.strip()
        if stripped.startswith("```"):
            in_fence = not in_fence
        if not in_fence and line.startswith("## "):
            current_heading = line[3:].strip()
            sections.setdefault(current_heading, [])
            continue
        if current_heading is not None:
            sections[current_heading].append(line)

    return {heading: "\n".join(lines).strip() for heading, lines in sections.items()}


def split_table_cells(line: str) -> list[str]:
    text = line.strip()
    if text.startswith("|"):
        text = text[1:]
    if text.endswith("|"):
        text = text[:-1]
    cells: list[str] = []
    buf: list[str] = []
    in_code = False
    i = 0
    while i < len(text):
        ch = text[i]
        if ch == "\\" and i + 1 < len(text) and text[i + 1] == "|":
            buf.append("|")
            i += 2
            continue
        if ch == "`":
            in_code = not in_code
            buf.append(ch)
            i += 1
            continue
        if ch == "|" and not in_code:
            cells.append("".join(buf).strip())
            buf = []
            i += 1
            continue
        buf.append(ch)
        i += 1
    cells.append("".join(buf).strip())
    return cells


def is_table_separator(line: str) -> bool:
    stripped = line.strip()
    if "|" not in stripped:
        return False
    cells = split_table_cells(stripped)
    return bool(cells) and all(bool(re.fullmatch(r":?-{3,}:?", c.strip())) for c in cells)


def parse_markdown_tables(section_text: str) -> list[TableRow]:
    rows: list[TableRow] = []
    lines = section_text.splitlines()
    subheading = ""
    table_id = 0
    i = 0
    in_fence = False

    while i < len(lines):
        line = lines[i]
        stripped = line.strip()
        if stripped.startswith("```"):
            in_fence = not in_fence
            i += 1
            continue
        if in_fence:
            i += 1
            continue
        if stripped.startswith("### "):
            subheading = stripped[4:].strip()
            i += 1
            continue
        if stripped.startswith("|") and i + 1 < len(lines) and is_table_separator(lines[i + 1]):
            table_id += 1
            headers = tuple(split_table_cells(line))
            i += 2
            while i < len(lines) and lines[i].strip().startswith("|"):
                raw = lines[i].strip()
                cells = tuple(split_table_cells(raw))
                rows.append(
                    TableRow(
                        table_id=table_id,
                        subheading=subheading,
                        headers=headers,
                        cells=cells,
                        raw_line=raw,
                    )
                )
                i += 1
            continue
        i += 1
    return rows


def parse_disambiguation_bullets(section_text: str) -> list[str]:
    lines = section_text.splitlines()
    bullets: list[str] = []
    current: list[str] = []
    in_table = False

    def flush() -> None:
        nonlocal current
        if current:
            bullets.append("\n".join(current).strip())
            current = []

    i = 0
    while i < len(lines):
        line = lines[i]
        stripped = line.strip()
        if stripped.startswith("|"):
            flush()
            in_table = True
            i += 1
            continue
        if in_table and not stripped:
            in_table = False
            i += 1
            continue
        if stripped.startswith("### "):
            flush()
            in_table = False
            i += 1
            continue
        if not stripped or stripped == "---":
            flush()
            i += 1
            continue
        if re.match(r"^[-*]\s+", line):
            flush()
            current.append(line.rstrip())
        elif current and line.startswith((" ", "\t")):
            current.append(line.rstrip())
        elif stripped.startswith("**") and not in_table:
            flush()
            bullets.append(stripped)
        i += 1

    flush()
    return bullets


def parse_pitfalls(section_text: str) -> list[PitfallItem]:
    items: list[list[str]] = []
    for line in section_text.splitlines():
        stripped = line.strip()
        if stripped.startswith("<!--"):
            break
        if re.match(r"^[-*]\s+", line):
            items.append([line.rstrip()])
        elif items:
            if not stripped:
                continue
            if line.startswith((" ", "\t")):
                items[-1].append(line.rstrip())
            else:
                break
    return [PitfallItem(text="\n".join(lines)) for lines in items]


def parse_examples(section_text: str) -> list[ExampleBlock]:
    if not section_text.strip():
        return []
    blocks: list[ExampleBlock] = []
    current_title: str | None = None
    current_lines: list[str] = []
    in_fence = False

    for line in section_text.splitlines():
        stripped = line.strip()
        if stripped.startswith("```"):
            in_fence = not in_fence
        if not in_fence and line.startswith("### "):
            if current_title is not None or any(l.strip() for l in current_lines):
                content = "\n".join(current_lines).strip()
                if content:
                    blocks.append(ExampleBlock(title=current_title or "", content=content))
            current_title = line[4:].strip()
            current_lines = [line]
            continue
        current_lines.append(line)

    if current_title is not None or any(l.strip() for l in current_lines):
        content = "\n".join(current_lines).strip()
        if content:
            blocks.append(ExampleBlock(title=current_title or "", content=content))
    return blocks


def strip_kotlin_strings_and_comments(line: str) -> str:
    out: list[str] = []
    i = 0
    n = len(line)
    while i < n:
        ch = line[i]
        if ch == "/" and i + 1 < n and line[i + 1] == "/":
            break
        if ch in ('"', "'"):
            quote = ch
            i += 1
            while i < n:
                if line[i] == "\\":
                    i += 2
                    continue
                if line[i] == quote:
                    i += 1
                    break
                i += 1
            continue
        out.append(ch)
        i += 1
    return "".join(out)


def extract_kotlin_symbols(code: str) -> tuple[list[str], list[str], list[str]]:
    symbols: list[str] = []
    composables: list[str] = []
    aliases: list[str] = []
    seen_symbols: set[str] = set()
    seen_composables: set[str] = set()
    seen_aliases: set[str] = set()

    def add_symbol(name: str) -> None:
        if name and name not in seen_symbols:
            seen_symbols.add(name)
            symbols.append(name)

    def add_composable(name: str) -> None:
        if name and name not in seen_composables:
            seen_composables.add(name)
            composables.append(name)

    def add_alias(name: str) -> None:
        if name and name not in seen_aliases:
            seen_aliases.add(name)
            aliases.append(name)

    brace_depth = 0
    paren_depth = 0
    pending_composable = False
    top_type_name: str | None = None

    fun_re = re.compile(
        r"^(?:(?:public|suspend|operator|infix|inline|override)\s+)*"
        r"fun\s+(?:<[^>]+>\s+)?(?:([A-Za-z0-9_?.<>]+)\.)?([A-Za-z0-9_]+)\s*\("
    )
    type_re = re.compile(
        r"^(?:(?:public|sealed|data|enum|annotation|value|open|abstract|inner|companion)\s+)*"
        r"(class|interface|object)\s+([A-Za-z0-9_]+)\b"
    )
    prop_re = re.compile(
        r"^(?:(?:public|const|override)\s+)*(?:val|var)\s+(?:([A-Za-z0-9_?.<>]+)\.)?([A-Za-z0-9_]+)\b"
    )
    alias_re = re.compile(r"^(?:public\s+)?typealias\s+([A-Za-z0-9_]+)\b")

    for raw_line in code.splitlines():
        stripped = raw_line.strip()
        if not stripped:
            continue

        is_top_indent = not raw_line.startswith((" ", "\t"))
        if brace_depth == 0 and paren_depth == 0 and is_top_indent:
            if stripped.startswith("@"):
                if stripped == "@Composable" or stripped.startswith("@Composable "):
                    pending_composable = True
            else:
                m_fun = fun_re.match(stripped)
                m_type = type_re.match(stripped)
                m_prop = prop_re.match(stripped)
                m_alias = alias_re.match(stripped)

                if m_fun:
                    receiver, name = m_fun.group(1), m_fun.group(2)
                    add_symbol(name)
                    if receiver:
                        add_alias(f"{receiver}.{name}")
                    if pending_composable:
                        add_composable(name)
                    pending_composable = False
                elif m_type:
                    name = m_type.group(2)
                    if not stripped.startswith("companion object"):
                        add_symbol(name)
                        top_type_name = name
                    pending_composable = False
                elif m_prop:
                    receiver, name = m_prop.group(1), m_prop.group(2)
                    add_symbol(name)
                    if receiver:
                        add_alias(f"{receiver}.{name}")
                    pending_composable = False
                elif m_alias:
                    add_symbol(m_alias.group(1))
                    pending_composable = False
                else:
                    pending_composable = False
        elif brace_depth == 1 and paren_depth == 0 and top_type_name:
            m_nested = type_re.match(stripped)
            if m_nested and not stripped.startswith("companion object"):
                nested_name = m_nested.group(2)
                add_alias(f"{top_type_name}.{nested_name}")

        cleaned = strip_kotlin_strings_and_comments(raw_line)
        brace_depth = max(0, brace_depth + cleaned.count("{") - cleaned.count("}"))
        paren_depth = max(0, paren_depth + cleaned.count("(") - cleaned.count(")"))
        if brace_depth == 0 and paren_depth == 0:
            top_type_name = None

    return symbols, composables, aliases


def extract_auto_api_block(doc_text: str) -> str:
    start = doc_text.find(START_MARKER)
    end = doc_text.find(END_MARKER)
    if start == -1 or end == -1 or end < start:
        return ""
    return doc_text[start + len(START_MARKER) : end].strip()


def parse_auto_api_files(
    module_key: str,
    doc_rel: str,
    package: str,
    auto_block: str,
) -> list[FileApiBlock]:
    if module_key == "icons":
        return [
            FileApiBlock(
                module=module_key,
                doc_rel=doc_rel,
                package=package,
                file_name="KlickIcons.kt",
                file_stem="KlickIcons",
                code=auto_block,
                symbols=["KlickIcons"],
                composable_symbols=[],
                aliases=[],
                is_icons_table=True,
            )
        ]

    files: list[FileApiBlock] = []
    pattern = re.compile(r"^### `([^`]+)`\s*\n```kotlin\n(.*?)\n```", flags=re.MULTILINE | re.DOTALL)
    for match in pattern.finditer(auto_block):
        file_name = match.group(1).strip()
        code = match.group(2).strip()
        file_stem = file_name[:-3] if file_name.endswith(".kt") else file_name
        symbols, composables, aliases = extract_kotlin_symbols(code)
        files.append(
            FileApiBlock(
                module=module_key,
                doc_rel=doc_rel,
                package=package,
                file_name=file_name,
                file_stem=file_stem,
                code=code,
                symbols=symbols,
                composable_symbols=composables,
                aliases=aliases,
            )
        )
    return files


def parse_routing_table(llms_text: str) -> list[RoutingEntry]:
    sections = split_h2_sections(llms_text)
    routing_text = ""
    for heading, body in sections.items():
        if "Component Routing Table" in heading:
            routing_text = body
            break
    if not routing_text:
        return []

    entries: list[RoutingEntry] = []
    for row in parse_markdown_tables(routing_text):
        if len(row.cells) < 3:
            continue
        scene = row.cells[0]
        raw_symbols = re.findall(r"`([^`]+)`", row.cells[1])
        doc_rel_matches = re.findall(r"`([^`]+)`", row.cells[2])
        doc_rel = doc_rel_matches[0] if doc_rel_matches else row.cells[2].strip()
        entries.append(RoutingEntry(scene=scene, symbols=tuple(raw_symbols), doc_rel=doc_rel))
    return entries


def parse_icons_doc(doc_text: str) -> IconIndex:
    sections = split_h2_sections(doc_text)
    rules_text = sections.get("Rules & Usage", "")
    substitutions: list[IconSubstitution] = []
    for row in parse_markdown_tables(rules_text):
        if len(row.cells) < 2:
            continue
        concept = row.cells[0]
        usage = row.cells[1]
        icons = tuple(dict.fromkeys(re.findall(r"KlickIcons\.([A-Za-z0-9_]+)", usage)))
        substitutions.append(IconSubstitution(concept=concept, usage=usage, icons=icons))

    auto_block = extract_auto_api_block(doc_text)
    categories: list[tuple[str, tuple[str, ...]]] = []
    total = 0
    for row in parse_markdown_tables(auto_block):
        if len(row.cells) < 2:
            continue
        cat_label = re.sub(r"\s*\(\d+\)\s*$", "", row.cells[0]).strip()
        icons = tuple(re.findall(r"`([A-Za-z0-9_]+)`", row.cells[1]))
        if icons:
            categories.append((cat_label, icons))
            total += len(icons)

    return IconIndex(
        total=total,
        categories=tuple(categories),
        substitutions=tuple(substitutions),
    )


def load_docs_index(root: Path = ROOT) -> DocsIndex:
    llms_path = root / "llms.txt"
    llms_text = llms_path.read_text(encoding="utf-8") if llms_path.exists() else ""
    routing = parse_routing_table(llms_text)

    modules: dict[str, ModuleDoc] = {}
    symbol_map: dict[str, tuple[str, FileApiBlock]] = {}
    canonical_symbols: dict[str, str] = {}
    icons_index = IconIndex(total=0, categories=(), substitutions=())

    def register_symbol(name: str, block: FileApiBlock, overwrite: bool = False) -> None:
        key = name.lower()
        if overwrite or key not in symbol_map:
            symbol_map[key] = (name, block)
            canonical_symbols[key] = name

    for mod_key, default_pkg, doc_rel in MODULE_ORDER:
        doc_path = root / doc_rel
        if not doc_path.exists():
            continue
        text = doc_path.read_text(encoding="utf-8")
        pkg_match = re.search(r"## Public API \(`([^`]+)`\)", text)
        package = pkg_match.group(1) if pkg_match else default_pkg

        sections = split_h2_sections(text)
        disambig_rows: list[TableRow] = []
        disambig_bullets: list[str] = []
        for heading, body in sections.items():
            if heading in ("Disambiguation", "Token Quick Reference"):
                disambig_rows.extend(parse_markdown_tables(body))
                disambig_bullets.extend(parse_disambiguation_bullets(body))
            elif heading == "Rules & Usage":
                disambig_rows.extend(parse_markdown_tables(body))

        pitfalls = parse_pitfalls(sections.get("Do / Don't Pitfalls", ""))
        examples = parse_examples(sections.get("Minimal Compilable Usage", ""))
        auto_block = extract_auto_api_block(text)
        files = parse_auto_api_files(mod_key, doc_rel, package, auto_block)

        if mod_key == "icons":
            icons_index = parse_icons_doc(text)

        modules[mod_key] = ModuleDoc(
            key=mod_key,
            doc_rel=doc_rel,
            package=package,
            disambiguation_rows=disambig_rows,
            disambiguation_bullets=disambig_bullets,
            pitfalls=pitfalls,
            examples=examples,
            files=files,
        )

        for block in files:
            register_symbol(block.file_stem, block, overwrite=True)
            for sym in block.symbols:
                register_symbol(sym, block, overwrite=(sym == block.file_stem))
            for alias in block.aliases:
                register_symbol(alias, block, overwrite=False)

    return DocsIndex(
        root=root,
        modules=modules,
        routing=routing,
        icons=icons_index,
        symbol_map=symbol_map,
        canonical_symbols=canonical_symbols,
    )


def word_regex(term: str) -> re.Pattern[str]:
    return re.compile(rf"(?<![A-Za-z0-9_]){re.escape(term)}(?![A-Za-z0-9_])")


def matches_any_term(text: str, terms: list[str]) -> bool:
    return any(word_regex(term).search(text) is not None for term in terms)


def split_camel_tokens(name: str) -> list[str]:
    parts = re.findall(r"[A-Z]+(?=[A-Z][a-z]|\b)|[A-Z]?[a-z]+|\d+", name)
    return [p.lower() for p in parts if p]


def is_ascii_word(text: str) -> bool:
    return all(ord(ch) < 128 for ch in text)


def keyword_in_text(kw: str, text: str) -> bool:
    kw_l = kw.lower()
    text_l = text.lower()
    if not is_ascii_word(kw_l):
        return kw_l in text_l
    if re.search(rf"(?<![a-z0-9_]){re.escape(kw_l)}(?![a-z0-9_])", text_l):
        return True
    return len(kw_l) >= 3 and kw_l in text_l


def score_symbol_match(kw: str, sym: str, is_primary: bool) -> float:
    kw_l = kw.lower()
    sym_l = sym.lower()
    stripped = sym_l.removeprefix("klick")
    tokens = split_camel_tokens(sym)

    if kw_l == sym_l or (stripped and kw_l == stripped):
        return 140.0 if is_primary else 120.0
    if kw_l in tokens:
        return 105.0 if is_primary else 90.0
    if len(kw_l) >= 3 and any(tok.startswith(kw_l) for tok in tokens):
        return 55.0 if is_primary else 45.0
    if len(kw_l) >= 3 and kw_l in sym_l:
        return 35.0 if is_primary else 25.0
    return 0.0


def primary_display_symbols(block: FileApiBlock) -> list[str]:
    if block.is_icons_table:
        return ["KlickIcons"]
    primary: list[str] = []
    if block.file_stem in block.symbols:
        primary.append(block.file_stem)
    for sym in block.composable_symbols:
        if not sym.startswith("remember") and sym not in primary:
            primary.append(sym)
    if not primary:
        primary.append(block.file_stem)
        upper_syms = [s for s in block.symbols if s[:1].isupper() and s != block.file_stem]
        lower_syms = [s for s in block.symbols if not s[:1].isupper() and s != block.file_stem]
        for sym in (upper_syms + lower_syms)[:3]:
            if sym not in primary:
                primary.append(sym)
    return primary


def build_block_match_terms(block: FileApiBlock, requested_symbols: list[str]) -> list[str]:
    terms: list[str] = []
    seen: set[str] = set()

    def add(name: str) -> None:
        if name and name not in seen:
            seen.add(name)
            terms.append(name)

    non_remember_composables = [s for s in block.composable_symbols if not s.startswith("remember")]
    single_main_composable = len(non_remember_composables) <= 1

    for sym in requested_symbols:
        add(sym)
        if sym == block.file_stem and sym not in block.symbols:
            for declared in block.symbols:
                add(declared)
            continue
        if single_main_composable and (sym == block.file_stem or sym in non_remember_composables):
            for declared in block.symbols:
                add(declared)
        else:
            for declared in block.symbols:
                if declared not in non_remember_composables and declared.startswith(sym):
                    add(declared)
    return terms


def fallback_block_terms(block: FileApiBlock) -> list[str]:
    terms: list[str] = [block.file_stem]
    for sym in block.composable_symbols:
        if sym not in terms and not sym.startswith("remember"):
            terms.append(sym)
    for sym in block.symbols:
        if sym not in terms:
            terms.append(sym)
    return terms


def format_disambiguation_row_brief(row: TableRow) -> str:
    pairs: list[str] = []
    for idx, cell in enumerate(row.cells):
        clean_cell = cell.strip()
        if not clean_cell:
            continue
        header = row.headers[idx].strip() if idx < len(row.headers) else ""
        if header:
            pairs.append(f"{header}: {clean_cell}")
        else:
            pairs.append(clean_cell)
    return " | ".join(pairs)


def render_matched_tables(rows: list[TableRow]) -> list[str]:
    lines: list[str] = []
    grouped: dict[int, list[TableRow]] = {}
    order: list[int] = []
    for row in rows:
        if row.table_id not in grouped:
            grouped[row.table_id] = []
            order.append(row.table_id)
        grouped[row.table_id].append(row)

    for idx, tid in enumerate(order):
        table_rows = grouped[tid]
        first = table_rows[0]
        if idx > 0:
            lines.append("")
        if first.subheading:
            lines.append(f"**{first.subheading}**")
        lines.append("| " + " | ".join(first.headers) + " |")
        lines.append("| " + " | ".join(":---" for _ in first.headers) + " |")
        for row in table_rows:
            lines.append(row.raw_line)
    return lines


def cmd_find(index: DocsIndex, keywords: list[str], limit: int) -> tuple[str, int]:
    cleaned_kws = [kw.strip() for kw in keywords if kw.strip()]
    if not cleaned_kws:
        return "Provide at least one search keyword.", 1

    routing_by_doc: dict[str, list[RoutingEntry]] = {}
    for entry in index.routing:
        routing_by_doc.setdefault(entry.doc_rel, []).append(entry)

    @dataclass
    class FindCandidate:
        block: FileApiBlock
        primary: list[str]
        purpose: str
        total_score: float
        per_kw: dict[str, float]
        matched_rows: list[TableRow]
        module_rank: int

    module_rank_map = {key: idx for idx, (key, _, _) in enumerate(MODULE_ORDER)}
    candidates: list[FindCandidate] = []

    for mod_key, mod in index.modules.items():
        mod_routing = routing_by_doc.get(mod.doc_rel, [])
        for block in mod.files:
            primary = primary_display_symbols(block)
            all_syms = list(dict.fromkeys([block.file_stem, *block.symbols, *block.aliases]))
            secondary = [s for s in all_syms if s not in primary]

            block_routing = [
                entry
                for entry in mod_routing
                if any(sym in entry.symbols for sym in all_syms)
            ]
            purpose = "; ".join(dict.fromkeys(e.scene for e in block_routing)) if block_routing else mod.package

            primary_disambig = [
                row
                for row in mod.disambiguation_rows
                if matches_any_term(" | ".join(row.cells[:2]), primary)
            ]
            block_disambig = primary_disambig or [
                row
                for row in mod.disambiguation_rows
                if matches_any_term(row.raw_line, primary)
            ]

            per_kw: dict[str, float] = {}
            strong_kws: set[str] = set()
            matched_rows_map: dict[str, TableRow] = {}

            for kw in cleaned_kws:
                stem_score = score_symbol_match(kw, block.file_stem, is_primary=True)
                sym_score = stem_score + (10.0 if stem_score >= 55.0 else 0.0)
                for sym in primary:
                    sym_score = max(sym_score, score_symbol_match(kw, sym, is_primary=True))
                for sym in secondary:
                    sym_score = max(sym_score, score_symbol_match(kw, sym, is_primary=False))

                disambig_hit = False
                for row in block_disambig:
                    if keyword_in_text(kw, row.raw_line):
                        disambig_hit = True
                        matched_rows_map[row.raw_line] = row

                scene_score = 0.0
                for entry in block_routing:
                    if keyword_in_text(kw, entry.scene):
                        cand_scene = 22.0 if (is_ascii_word(kw) and len(entry.symbols) > 2) else 35.0
                        scene_score = max(scene_score, cand_scene)

                best = sym_score
                if disambig_hit:
                    best = max(best, 35.0)
                    if sym_score >= 55.0:
                        best += 8.0
                best = max(best, scene_score)
                if kw.lower() == mod_key:
                    best = max(best, 15.0)

                if best > 0.0:
                    per_kw[kw] = best
                    if sym_score >= 55.0 or (not is_ascii_word(kw) and scene_score >= 35.0):
                        strong_kws.add(kw)

            if not per_kw:
                continue

            if not matched_rows_map and primary_disambig:
                matched_rows_map[primary_disambig[0].raw_line] = primary_disambig[0]

            strong_score = sum(per_kw[k] for k in strong_kws)
            weak_score = sum(per_kw[k] * 0.35 for k in per_kw if k not in strong_kws) if strong_kws else sum(per_kw.values())
            multi_bonus = max(0, len(strong_kws) - 1) * 45.0
            conciseness = min(len(s) for s in primary) * 0.1
            total_score = strong_score + weak_score + multi_bonus - conciseness

            candidates.append(
                FindCandidate(
                    block=block,
                    primary=primary,
                    purpose=purpose,
                    total_score=total_score,
                    per_kw=per_kw,
                    matched_rows=list(matched_rows_map.values()),
                    module_rank=module_rank_map.get(mod_key, 99),
                )
            )

    if not candidates:
        return f"No components matched: {' '.join(cleaned_kws)}", 0

    candidates.sort(key=lambda c: (-c.total_score, c.module_rank, c.block.file_name))

    effective_limit = max(1, limit)
    selected = candidates[:effective_limit]

    if len(cleaned_kws) > 1 and len(candidates) > effective_limit:
        covered = {kw for cand in selected for kw in cand.per_kw}
        for kw in cleaned_kws:
            if kw in covered:
                continue
            kw_best = max(
                (c for c in candidates if kw in c.per_kw),
                key=lambda c: (c.per_kw[kw], c.total_score),
                default=None,
            )
            if kw_best is None or kw_best in selected:
                continue
            replace_idx: int | None = None
            for idx in range(len(selected) - 1, -1, -1):
                cand = selected[idx]
                others = selected[:idx] + selected[idx + 1 :]
                other_covered = {k for o in others for k in o.per_kw}
                if all(k in other_covered for k in cand.per_kw):
                    replace_idx = idx
                    break
            if replace_idx is not None:
                selected[replace_idx] = kw_best
                covered.update(kw_best.per_kw)
        selected.sort(key=lambda c: (-c.total_score, c.module_rank, c.block.file_name))

    lines = [f"# Component Matches ({len(selected)}/{len(candidates)}) — `{' '.join(cleaned_kws)}`", ""]
    next_symbols: list[str] = []
    for rank, cand in enumerate(selected, start=1):
        head = cand.primary[0]
        if len(next_symbols) < 3 and head not in next_symbols:
            next_symbols.append(head)
        extras = [s for s in cand.primary[1:4]]
        sym_display = f"**`{head}`**"
        if extras:
            sym_display += " (" + ", ".join(f"`{s}`" for s in extras) + ")"
        lines.append(f"{rank}. {sym_display} — `{cand.block.doc_rel}`")
        lines.append(f"   - Purpose: {cand.purpose}")
        for row in cand.matched_rows[:2]:
            lines.append(f"   - Disambiguation: {format_disambiguation_row_brief(row)}")

    if next_symbols:
        lines.append("")
        lines.append(
            f"> Next: run `python3 scripts/klick_docs.py get {' '.join(next_symbols)}` for exact signatures & pitfalls."
        )
    return "\n".join(lines), 0


def find_close_symbol_suggestions(index: DocsIndex, query: str, limit: int = 5) -> list[str]:
    q_low = query.lower().removesuffix(".kt")
    keys = list(index.canonical_symbols.keys())
    close = difflib.get_close_matches(q_low, keys, n=limit, cutoff=0.5)
    suggestions = [index.canonical_symbols[k] for k in close]
    if len(suggestions) < limit and len(q_low) >= 3:
        for k in sorted(keys, key=len):
            if q_low in k:
                canon = index.canonical_symbols[k]
                if canon not in suggestions:
                    suggestions.append(canon)
                    if len(suggestions) >= limit:
                        break
    return suggestions


def cmd_get(index: DocsIndex, symbols: list[str], include_examples: bool) -> tuple[str, int]:
    resolved_order: list[tuple[str, str]] = []
    resolved_blocks: dict[tuple[str, str], FileApiBlock] = {}
    resolved_queries: dict[tuple[str, str], list[str]] = {}
    missed: list[str] = []

    for raw in symbols:
        cleaned = raw.strip()
        if not cleaned:
            continue
        lookup_key = cleaned[:-3].lower() if cleaned.lower().endswith(".kt") else cleaned.lower()
        hit = index.symbol_map.get(lookup_key)
        if hit is None:
            if cleaned not in missed:
                missed.append(cleaned)
            continue
        canonical, block = hit
        block_key = (block.module, block.file_name)
        if block_key not in resolved_blocks:
            resolved_order.append(block_key)
            resolved_blocks[block_key] = block
            resolved_queries[block_key] = [canonical]
        elif canonical not in resolved_queries[block_key]:
            resolved_queries[block_key].append(canonical)

    output_sections: list[str] = []
    examples_available_for: list[str] = []

    for block_key in resolved_order:
        block = resolved_blocks[block_key]
        mod = index.modules[block.module]
        req_syms = resolved_queries[block_key]
        terms = build_block_match_terms(block, req_syms)
        fallback_terms = fallback_block_terms(block)

        if block.is_icons_table:
            matched_rows = list(mod.disambiguation_rows)
            matched_bullets: list[str] = []
            matched_pitfalls = list(mod.pitfalls)
            matched_examples = list(mod.examples)
        else:
            matched_rows = [r for r in mod.disambiguation_rows if matches_any_term(r.raw_line, terms)]
            matched_bullets = [b for b in mod.disambiguation_bullets if matches_any_term(b, terms)]
            if not matched_rows and not matched_bullets:
                matched_rows = [r for r in mod.disambiguation_rows if matches_any_term(r.raw_line, fallback_terms)]
                matched_bullets = [b for b in mod.disambiguation_bullets if matches_any_term(b, fallback_terms)]

            matched_pitfalls = [p for p in mod.pitfalls if matches_any_term(p.text, terms)]
            if not matched_pitfalls:
                matched_pitfalls = [p for p in mod.pitfalls if matches_any_term(p.text, fallback_terms)]

            title_examples = [e for e in mod.examples if e.title and matches_any_term(e.title, terms)]
            if title_examples:
                matched_examples = title_examples
            else:
                body_examples = [e for e in mod.examples if matches_any_term(e.content, terms)]
                if body_examples:
                    matched_examples = body_examples
                else:
                    matched_examples = [e for e in mod.examples if matches_any_term(e.title or e.content, fallback_terms)]

        label = ", ".join(req_syms)
        sec_lines = [
            f"## {label} (`{block.file_name}`)",
            f"- **Package**: `{block.package}` (`{block.doc_rel}`)",
        ]

        if matched_rows or matched_bullets:
            sec_lines.append("")
            sec_lines.append("### Disambiguation")
            if matched_rows:
                sec_lines.extend(render_matched_tables(matched_rows))
            if matched_bullets:
                if matched_rows:
                    sec_lines.append("")
                sec_lines.extend(matched_bullets)

        if matched_pitfalls:
            sec_lines.append("")
            sec_lines.append("### Pitfalls")
            for item in matched_pitfalls:
                sec_lines.append(item.text)

        sec_lines.append("")
        sec_lines.append("### Public API")
        if block.is_icons_table:
            sec_lines.append(block.code)
        else:
            sec_lines.append("```kotlin")
            sec_lines.append(block.code)
            sec_lines.append("```")

        if matched_examples:
            if include_examples:
                sec_lines.append("")
                sec_lines.append("### Minimal Compilable Usage")
                for idx, ex in enumerate(matched_examples):
                    if idx > 0:
                        sec_lines.append("")
                    sec_lines.append(ex.content)
            else:
                examples_available_for.append(req_syms[0])

        output_sections.append("\n".join(sec_lines))

    if missed:
        miss_lines = ["## Not Found"]
        for query in missed:
            suggestions = find_close_symbol_suggestions(index, query)
            if suggestions:
                cand_str = ", ".join(f"`{s}`" for s in suggestions)
                miss_lines.append(f"- `{query}` — did you mean: {cand_str}?")
            else:
                miss_lines.append(f"- `{query}` — no matching symbol found.")
        output_sections.append("\n".join(miss_lines))

    if not include_examples and examples_available_for:
        syms_preview = ", ".join(examples_available_for)
        output_sections.append(
            f"> Tip: Minimal compilable examples exist for {syms_preview}; pass `--examples` to include them."
        )

    exit_code = 1 if not resolved_order else 0
    return "\n\n---\n\n".join(output_sections), exit_code


def cmd_icons(index: DocsIndex, keywords: list[str]) -> tuple[str, int]:
    icons = index.icons
    cleaned_kws = [kw.strip() for kw in keywords if kw.strip()]

    if not cleaned_kws:
        lines = [
            f"# KlickIcons Whitelist ({icons.total} built-in icons)",
            "- **Package**: `com.nanami.klickui.icons.KlickIcons` (`docs/ai/icons.md`)",
            "",
        ]
        for cat, names in icons.categories:
            icon_list = ", ".join(f"`{n}`" for n in names)
            lines.append(f"- **{cat} ({len(names)})**: {icon_list}")
        lines.append("")
        lines.append(ICON_WHITELIST_REMINDER)
        return "\n".join(lines), 0

    icon_to_cat: dict[str, str] = {}
    all_icons: list[str] = []
    for cat, names in icons.categories:
        for name in names:
            icon_to_cat[name] = cat
            all_icons.append(name)

    matched_icons: dict[str, tuple[float, list[str]]] = {}
    matched_subs: list[IconSubstitution] = []
    seen_subs: set[str] = set()
    unmatched_kws: list[str] = []

    for kw in cleaned_kws:
        kw_l = kw.lower()
        direct_hits: list[tuple[str, float]] = []
        for name in all_icons:
            name_l = name.lower()
            tokens = split_camel_tokens(name)
            if kw_l == name_l:
                direct_hits.append((name, 100.0))
            elif kw_l in tokens:
                direct_hits.append((name, 80.0))
            elif len(kw_l) >= 2 and kw_l in name_l:
                direct_hits.append((name, 60.0))

        sub_hits: list[IconSubstitution] = []
        for sub in icons.substitutions:
            if keyword_in_text(kw, sub.concept) or keyword_in_text(kw, sub.usage):
                sub_hits.append(sub)
                if sub.concept not in seen_subs:
                    seen_subs.add(sub.concept)
                    matched_subs.append(sub)

        if not direct_hits and not sub_hits:
            unmatched_kws.append(kw)
            continue

        if direct_hits:
            for name, score in direct_hits:
                prev_score, prev_kws = matched_icons.get(name, (0.0, []))
                if kw not in prev_kws:
                    prev_kws.append(kw)
                matched_icons[name] = (max(prev_score, score), prev_kws)
        else:
            for sub in sub_hits:
                for name in sub.icons:
                    if name in icon_to_cat:
                        prev_score, prev_kws = matched_icons.get(name, (0.0, []))
                        if kw not in prev_kws:
                            prev_kws.append(kw)
                        matched_icons[name] = (max(prev_score, 45.0), prev_kws)

    lines = [f"# KlickIcons Search — `{' '.join(cleaned_kws)}` (`{icons.total}` built-in total)", ""]
    if matched_icons:
        ordered = sorted(
            matched_icons.items(),
            key=lambda kv: (-kv[1][0], all_icons.index(kv[0])),
        )
        lines.append("## Matched Icons")
        for name, (_, hit_kws) in ordered:
            cat = icon_to_cat[name]
            lines.append(f"- `KlickIcons.{name}` ({cat}) — matched: {', '.join(hit_kws)}")
    else:
        lines.append("No built-in `KlickIcons` matched the given keywords.")

    if matched_subs:
        lines.append("")
        lines.append("## Closest Built-in Substitutions")
        lines.append("| Common Concept | Use in `KlickIcons` |")
        lines.append("| :--- | :--- |")
        for sub in matched_subs:
            lines.append(f"| {sub.concept} | {sub.usage} |")

    if unmatched_kws:
        lines.append("")
        lines.append(f"No built-in match for: {', '.join(f'`{k}`' for k in unmatched_kws)}")

    lines.append("")
    lines.append(ICON_WHITELIST_REMINDER)
    return "\n".join(lines), 0


def cmd_rules(root: Path = ROOT) -> tuple[str, int]:
    llms_path = root / "llms.txt"
    if not llms_path.exists():
        return f"Missing {llms_path}", 1
    llms_text = llms_path.read_text(encoding="utf-8")
    sections = split_h2_sections(llms_text)
    for heading, body in sections.items():
        if "Global Rules" in heading:
            cleaned = re.sub(r"\n+---\s*$", "", body.strip())
            return f"# KlickUI — {heading}\n\n{cleaned}", 0
    return "Global Rules section not found in llms.txt.", 1


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="klick_docs.py",
        description="On-demand slicer for KlickUI AI docs (llms.txt + docs/ai/*.md).",
    )
    sub = parser.add_subparsers(dest="command", required=True)

    p_find = sub.add_parser("find", help="Search components by scenario or keywords.")
    p_find.add_argument("keywords", nargs="+", help="One or more Chinese/English keywords.")
    p_find.add_argument("--limit", type=int, default=8, help="Max results to display (default: 8).")

    p_get = sub.add_parser("get", help="Fetch package, disambiguation, pitfalls, and API for symbols.")
    p_get.add_argument("symbols", nargs="+", help="Component or public symbol names.")
    p_get.add_argument("--examples", action="store_true", help="Include minimal compilable usage examples.")

    p_icons = sub.add_parser("icons", help="List or search the built-in KlickIcons whitelist.")
    p_icons.add_argument("keywords", nargs="*", help="Optional icon name or concept keywords.")

    sub.add_parser("rules", help="Print global hard constraints from llms.txt.")
    return parser


def run_cli(argv: list[str] | None = None, root: Path = ROOT) -> tuple[str, int]:
    parser = build_parser()
    args = parser.parse_args(argv)

    if args.command == "rules":
        return cmd_rules(root=root)

    index = load_docs_index(root=root)
    if args.command == "find":
        return cmd_find(index, args.keywords, limit=args.limit)
    if args.command == "get":
        return cmd_get(index, args.symbols, include_examples=args.examples)
    if args.command == "icons":
        return cmd_icons(index, args.keywords)
    return "Unknown command.", 2


def main(argv: list[str] | None = None) -> int:
    configure_stdio()
    output, code = run_cli(argv=argv, root=ROOT)
    print(output)
    return code


if __name__ == "__main__":
    raise SystemExit(main())
