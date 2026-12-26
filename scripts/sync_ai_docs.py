#!/usr/bin/env python3
from __future__ import annotations

import argparse
import difflib
import re
import sys
from dataclasses import dataclass, field
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC_ROOT = ROOT / "klick-ui" / "src" / "main" / "java" / "com" / "nanami" / "klickui"
LLMS_TXT = ROOT / "llms.txt"

START_MARKER = "<!-- AUTO-API:START -->"
END_MARKER = "<!-- AUTO-API:END -->"

MODULES: list[tuple[str, str, str, str]] = [
    ("theme", "theme", "com.nanami.klickui.theme", "docs/ai/theme.md"),
    ("icons", "icons", "com.nanami.klickui.icons", "docs/ai/icons.md"),
    ("foundation", "components/foundation", "com.nanami.klickui.components.foundation", "docs/ai/foundation.md"),
    ("controls", "components/controls", "com.nanami.klickui.components.controls", "docs/ai/controls.md"),
    ("display", "components/display", "com.nanami.klickui.components.display", "docs/ai/display.md"),
    ("lists", "components/lists", "com.nanami.klickui.components.lists", "docs/ai/lists.md"),
    ("navigation", "components/navigation", "com.nanami.klickui.components.navigation", "docs/ai/navigation.md"),
    ("overlays", "components/overlays", "com.nanami.klickui.components.overlays", "docs/ai/overlays.md"),
    ("preferences", "components/preferences", "com.nanami.klickui.components.preferences", "docs/ai/preferences.md"),
]

MODIFIERS = {
    "public",
    "private",
    "internal",
    "protected",
    "open",
    "abstract",
    "final",
    "sealed",
    "data",
    "enum",
    "annotation",
    "value",
    "inline",
    "noinline",
    "crossinline",
    "const",
    "lateinit",
    "override",
    "suspend",
    "operator",
    "infix",
    "tailrec",
    "external",
    "expect",
    "actual",
    "inner",
    "companion",
    "vararg",
}

NON_PUBLIC_VISIBILITY = {"private", "internal", "protected"}

DECL_KEYWORDS = {
    "fun",
    "val",
    "var",
    "class",
    "interface",
    "object",
    "typealias",
    "constructor",
    "init",
}

KEPT_ANNOTATIONS = {
    "Composable",
    "ReadOnlyComposable",
    "Immutable",
    "Stable",
    "DslMarker",
    "Deprecated",
}

CONTINUATION_PREV_TOKENS = {
    "=",
    "+",
    "-",
    "*",
    "/",
    "%",
    "||",
    "&&",
    "==",
    "!=",
    "<",
    "<=",
    ">",
    ">=",
    "?:",
    ".",
    "?.",
    "::",
    ",",
    ":",
    "->",
    "in",
    "!in",
    "is",
    "!is",
    "as",
    "as?",
    "to",
    "by",
    "(",
    "[",
    "{",
}

CONTINUATION_NEXT_TOKENS = {
    ".",
    "?.",
    "?:",
    "||",
    "&&",
    "+",
    "-",
    "*",
    "/",
    "%",
    "==",
    "!=",
    "in",
    "!in",
    "is",
    "!is",
    "as",
    "as?",
    "else",
    "catch",
    "finally",
    "{",
}


@dataclass(frozen=True)
class Token:
    kind: str
    text: str
    start: int
    end: int


@dataclass
class Decl:
    kind: str
    name: str
    code: str
    is_composable: bool = False


@dataclass
class FileApi:
    rel_path: str
    file_name: str
    file_stem: str
    declarations: list[Decl] = field(default_factory=list)


def tokenize_kotlin(src: str) -> list[Token]:
    tokens: list[Token] = []
    n = len(src)
    i = 0

    def scan_string(start_idx: int) -> int:
        j = start_idx + 1
        while j < n:
            ch = src[j]
            if ch == "\\":
                j += 2
                continue
            if ch == '"':
                return j + 1
            if ch == "$" and j + 1 < n and src[j + 1] == "{":
                j += 2
                depth = 1
                while j < n and depth > 0:
                    c2 = src[j]
                    if c2 == '"':
                        if src.startswith('"""', j):
                            j = scan_raw_string(j)
                        else:
                            j = scan_string(j)
                    elif c2 == "'":
                        j = scan_char(j)
                    elif c2 == "/" and j + 1 < n and src[j + 1] == "/":
                        j = src.find("\n", j)
                        j = n if j == -1 else j + 1
                    elif c2 == "/" and j + 1 < n and src[j + 1] == "*":
                        j = scan_block_comment(j)
                    elif c2 == "{":
                        depth += 1
                        j += 1
                    elif c2 == "}":
                        depth -= 1
                        j += 1
                    else:
                        j += 1
                continue
            j += 1
        return n

    def scan_raw_string(start_idx: int) -> int:
        j = start_idx + 3
        while j < n:
            if src.startswith('"""', j):
                j += 3
                while j < n and src[j] == '"':
                    j += 1
                return j
            j += 1
        return n

    def scan_char(start_idx: int) -> int:
        j = start_idx + 1
        while j < n:
            if src[j] == "\\":
                j += 2
                continue
            if src[j] == "'":
                return j + 1
            j += 1
        return n

    def scan_block_comment(start_idx: int) -> int:
        j = start_idx + 2
        depth = 1
        while j < n and depth > 0:
            if src[j] == "/" and j + 1 < n and src[j + 1] == "*":
                depth += 1
                j += 2
            elif src[j] == "*" and j + 1 < n and src[j + 1] == "/":
                depth -= 1
                j += 2
            else:
                j += 1
        return j

    multi_ops = ("?.", "?:", "->", "::", "..", "<=", ">=", "==", "!=", "&&", "||", "!in", "!is", "as?")

    while i < n:
        ch = src[i]
        if ch in " \t\r":
            i += 1
            continue
        if ch == "\n":
            tokens.append(Token("NL", "\n", i, i + 1))
            i += 1
            continue
        if ch == "/" and i + 1 < n and src[i + 1] == "/":
            nl = src.find("\n", i)
            i = n if nl == -1 else nl
            continue
        if ch == "/" and i + 1 < n and src[i + 1] == "*":
            i = scan_block_comment(i)
            continue
        if ch == '"':
            end = scan_raw_string(i) if src.startswith('"""', i) else scan_string(i)
            tokens.append(Token("STRING", src[i:end], i, end))
            i = end
            continue
        if ch == "'":
            end = scan_char(i)
            tokens.append(Token("CHAR", src[i:end], i, end))
            i = end
            continue
        if ch == "`":
            end = src.find("`", i + 1)
            end = n if end == -1 else end + 1
            tokens.append(Token("IDENT", src[i:end], i, end))
            i = end
            continue

        matched_op = None
        for op in multi_ops:
            if src.startswith(op, i):
                if op in ("!in", "!is", "as?") and i + len(op) < n and (src[i + len(op)].isalnum() or src[i + len(op)] == "_"):
                    continue
                matched_op = op
                break
        if matched_op:
            tokens.append(Token("OP", matched_op, i, i + len(matched_op)))
            i += len(matched_op)
            continue

        if ch.isalpha() or ch == "_":
            j = i + 1
            while j < n and (src[j].isalnum() or src[j] == "_"):
                j += 1
            tokens.append(Token("IDENT", src[i:j], i, j))
            i = j
            continue

        if ch.isdigit():
            j = i + 1
            while j < n and (src[j].isalnum() or src[j] in "_."):
                if src[j] == "." and (j + 1 >= n or not src[j + 1].isdigit()):
                    break
                j += 1
            tokens.append(Token("NUMBER", src[i:j], i, j))
            i = j
            continue

        tokens.append(Token("SYM", ch, i, i + 1))
        i += 1

    return tokens


def strip_comments(text: str) -> str:
    out: list[str] = []
    n = len(text)
    i = 0
    while i < n:
        ch = text[i]
        if ch == '"':
            if text.startswith('"""', i):
                j = i + 3
                while j < n and not text.startswith('"""', j):
                    j += 1
                j = min(n, j + 3)
                while j < n and text[j] == '"':
                    j += 1
                out.append(text[i:j])
                i = j
                continue
            j = i + 1
            while j < n:
                if text[j] == "\\":
                    j += 2
                    continue
                if text[j] == '"':
                    j += 1
                    break
                j += 1
            out.append(text[i:j])
            i = j
            continue
        if ch == "'":
            j = i + 1
            while j < n:
                if text[j] == "\\":
                    j += 2
                    continue
                if text[j] == "'":
                    j += 1
                    break
                j += 1
            out.append(text[i:j])
            i = j
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "/":
            nl = text.find("\n", i)
            i = n if nl == -1 else nl
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "*":
            j = i + 2
            depth = 1
            while j < n and depth > 0:
                if text[j] == "/" and j + 1 < n and text[j + 1] == "*":
                    depth += 1
                    j += 2
                elif text[j] == "*" and j + 1 < n and text[j + 1] == "/":
                    depth -= 1
                    j += 2
                else:
                    j += 1
            i = j
            continue
        out.append(ch)
        i += 1
    return "".join(out)


def normalize_inline(text: str) -> str:
    cleaned = strip_comments(text)
    collapsed = re.sub(r"\s+", " ", cleaned).strip()
    collapsed = re.sub(r",\s*\)", ")", collapsed)
    collapsed = re.sub(r"\(\s+", "(", collapsed)
    collapsed = re.sub(r"\s+\)", ")", collapsed)
    collapsed = re.sub(r"\)\s+\.", ").", collapsed)
    return collapsed


def normalize_multiline_params(raw_parens: str, indent: str = "") -> str:
    cleaned = strip_comments(raw_parens).strip()
    if cleaned == "()":
        return "()"
    inner = cleaned[1:-1].strip()
    if not inner:
        return "()"
    params = split_top_level(inner, ",")
    params = [normalize_inline(p) for p in params if p.strip()]
    if not params:
        return "()"
    single = "(" + ", ".join(params) + ")"
    if len(params) <= 2 and len(single) <= 78 and "\n" not in raw_parens:
        return single
    child_indent = indent + "    "
    lines = ["("]
    for p in params:
        lines.append(f"{child_indent}{p},")
    lines.append(f"{indent})")
    return "\n".join(lines)


def split_top_level(text: str, sep: str) -> list[str]:
    parts: list[str] = []
    buf: list[str] = []
    paren = bracket = brace = angle = 0
    i = 0
    n = len(text)
    while i < n:
        ch = text[i]
        if ch == '"':
            if text.startswith('"""', i):
                j = i + 3
                while j < n and not text.startswith('"""', j):
                    j += 1
                j = min(n, j + 3)
                buf.append(text[i:j])
                i = j
                continue
            j = i + 1
            while j < n:
                if text[j] == "\\":
                    j += 2
                    continue
                if text[j] == '"':
                    j += 1
                    break
                j += 1
            buf.append(text[i:j])
            i = j
            continue
        if ch == "'":
            j = i + 1
            while j < n:
                if text[j] == "\\":
                    j += 2
                    continue
                if text[j] == "'":
                    j += 1
                    break
                j += 1
            buf.append(text[i:j])
            i = j
            continue
        if ch == "(":
            paren += 1
        elif ch == ")":
            paren = max(0, paren - 1)
        elif ch == "[":
            bracket += 1
        elif ch == "]":
            bracket = max(0, bracket - 1)
        elif ch == "{":
            brace += 1
        elif ch == "}":
            brace = max(0, brace - 1)
        elif ch == "<":
            if i + 1 < n and text[i + 1] not in ("=", " "):
                angle += 1
        elif ch == ">":
            if i > 0 and text[i - 1] == "-":
                pass
            elif angle > 0:
                angle -= 1
        elif ch == sep and paren == 0 and bracket == 0 and brace == 0 and angle == 0:
            parts.append("".join(buf))
            buf = []
            i += 1
            continue
        buf.append(ch)
        i += 1
    if buf:
        parts.append("".join(buf))
    return parts


class KotlinParser:
    def __init__(self, src: str):
        self.src = src
        self.tokens = tokenize_kotlin(src)
        self.n = len(self.tokens)

    def skip_nl(self, idx: int) -> int:
        while idx < self.n and self.tokens[idx].kind == "NL":
            idx += 1
        return idx

    def skip_line(self, idx: int) -> int:
        while idx < self.n and self.tokens[idx].kind != "NL":
            idx += 1
        return idx

    def skip_balanced(self, idx: int, open_ch: str, close_ch: str) -> int:
        if idx >= self.n or self.tokens[idx].text != open_ch:
            return idx
        depth = 0
        while idx < self.n:
            t = self.tokens[idx].text
            if t == open_ch:
                depth += 1
            elif t == close_ch:
                depth -= 1
                if depth == 0:
                    return idx + 1
            idx += 1
        return idx

    def parse_annotations(self, idx: int) -> tuple[list[tuple[str, str]], int]:
        annotations: list[tuple[str, str]] = []
        while idx < self.n:
            j = self.skip_nl(idx)
            if j >= self.n or self.tokens[j].text != "@":
                return annotations, j
            start = self.tokens[j].start
            k = j + 1
            if k >= self.n:
                return annotations, k
            name = self.tokens[k].text
            k += 1
            if k < self.n and self.tokens[k].text == ":":
                k += 1
                if k < self.n:
                    name = f"{name}:{self.tokens[k].text}"
                    k += 1
            while k < self.n and self.tokens[k].text == ".":
                k += 1
                if k < self.n:
                    name = f"{name}.{self.tokens[k].text}"
                    k += 1
            if k < self.n and self.tokens[k].text == "(":
                k = self.skip_balanced(k, "(", ")")
            end = self.tokens[k - 1].end
            raw = normalize_inline(self.src[start:end])
            annotations.append((name, raw))
            idx = k
        return annotations, idx

    def parse_modifiers(self, idx: int) -> tuple[list[str], int]:
        mods: list[str] = []
        while idx < self.n:
            j = self.skip_nl(idx)
            if j >= self.n:
                return mods, j
            tok = self.tokens[j]
            if tok.kind == "IDENT" and tok.text in MODIFIERS:
                if tok.text == "companion":
                    nxt = self.skip_nl(j + 1)
                    if nxt < self.n and self.tokens[nxt].text == "object":
                        mods.append(tok.text)
                        idx = j + 1
                        continue
                    return mods, j
                if tok.text == "data":
                    nxt = self.skip_nl(j + 1)
                    if nxt < self.n and self.tokens[nxt].text in ("class", "object"):
                        mods.append(tok.text)
                        idx = j + 1
                        continue
                    return mods, j
                if tok.text == "value":
                    nxt = self.skip_nl(j + 1)
                    if nxt < self.n and self.tokens[nxt].text == "class":
                        mods.append(tok.text)
                        idx = j + 1
                        continue
                    return mods, j
                mods.append(tok.text)
                idx = j + 1
                continue
            return mods, j
        return mods, idx

    def looks_like_decl_start(self, idx: int) -> bool:
        idx = self.skip_nl(idx)
        if idx >= self.n:
            return True
        t = self.tokens[idx].text
        if t in ("}", ";"):
            return True
        if t == "@":
            return True
        if t in DECL_KEYWORDS:
            if t == "object":
                nxt = self.skip_nl(idx + 1)
                if nxt < self.n and self.tokens[nxt].text == ":":
                    return False
            return True
        if t in MODIFIERS:
            if t in ("value", "data", "companion", "inner", "open", "final", "abstract", "sealed", "enum", "inline", "operator", "infix", "tailrec", "external"):
                j = idx + 1
                while j < self.n:
                    j = self.skip_nl(j)
                    if j >= self.n:
                        return False
                    w = self.tokens[j].text
                    if w in MODIFIERS:
                        j += 1
                        continue
                    return w in DECL_KEYWORDS
            return True
        return False

    def skip_expression(self, idx: int) -> int:
        paren = bracket = brace = 0
        last_non_nl: str | None = None
        while idx < self.n:
            tok = self.tokens[idx]
            t = tok.text
            if tok.kind == "NL":
                if paren == 0 and bracket == 0 and brace == 0:
                    nxt = self.skip_nl(idx + 1)
                    if nxt >= self.n:
                        return nxt
                    nt = self.tokens[nxt].text
                    if nt == "}":
                        return nxt
                    if last_non_nl in CONTINUATION_PREV_TOKENS or nt in CONTINUATION_NEXT_TOKENS:
                        idx = nxt
                        continue
                    if self.looks_like_decl_start(nxt):
                        return nxt
                    if self.looks_like_property_accessor(nxt):
                        return nxt
                idx += 1
                continue
            if paren == 0 and bracket == 0 and brace == 0:
                if t == ";":
                    return idx + 1
                if t == "}":
                    return idx
            if t == "(":
                paren += 1
            elif t == ")":
                paren = max(0, paren - 1)
            elif t == "[":
                bracket += 1
            elif t == "]":
                bracket = max(0, bracket - 1)
            elif t == "{":
                brace += 1
            elif t == "}":
                brace = max(0, brace - 1)
            last_non_nl = t
            idx += 1
        return idx

    def looks_like_property_accessor(self, idx: int) -> bool:
        j = self.skip_nl(idx)
        _, j = self.parse_annotations(j)
        mods, j = self.parse_modifiers(j)
        j = self.skip_nl(j)
        if j >= self.n:
            return False
        t = self.tokens[j].text
        if t == "get":
            nxt = self.skip_nl(j + 1)
            return nxt < self.n and self.tokens[nxt].text == "("
        if t == "set":
            nxt = self.skip_nl(j + 1)
            if nxt >= self.n:
                return bool(mods)
            nt = self.tokens[nxt].text
            return nt == "(" or (bool(mods) and (self.tokens[j + 1].kind == "NL" or nt in (";", "}")))
        return False

    def parse_property_accessors(self, idx: int) -> tuple[list[tuple[str, str]], str | None, int]:
        getter_annos: list[tuple[str, str]] = []
        non_public_setter: str | None = None
        while idx < self.n:
            j = self.skip_nl(idx)
            if not self.looks_like_property_accessor(j):
                return getter_annos, non_public_setter, j
            annos, k = self.parse_annotations(j)
            mods, k = self.parse_modifiers(k)
            k = self.skip_nl(k)
            kind = self.tokens[k].text
            k += 1
            if kind == "get":
                getter_annos.extend(annos)
                k = self.skip_nl(k)
                if k < self.n and self.tokens[k].text == "(":
                    k = self.skip_balanced(k, "(", ")")
                k = self.skip_nl(k)
                if k < self.n and self.tokens[k].text == "=":
                    k = self.skip_expression(k + 1)
                elif k < self.n and self.tokens[k].text == "{":
                    k = self.skip_balanced(k, "{", "}")
            elif kind == "set":
                for m in mods:
                    if m in NON_PUBLIC_VISIBILITY:
                        non_public_setter = m
                        break
                k = self.skip_nl(k)
                if k < self.n and self.tokens[k].text == "(":
                    k = self.skip_balanced(k, "(", ")")
                    k = self.skip_nl(k)
                    if k < self.n and self.tokens[k].text == "=":
                        k = self.skip_expression(k + 1)
                    elif k < self.n and self.tokens[k].text == "{":
                        k = self.skip_balanced(k, "{", "}")
            idx = k
        return getter_annos, non_public_setter, idx

    def format_kept_annotations(self, annotations: list[tuple[str, str]], indent: str = "") -> list[str]:
        lines: list[str] = []
        for name, raw in annotations:
            short = name.split(".")[-1]
            if short in KEPT_ANNOTATIONS:
                lines.append(f"{indent}{raw}")
        return lines

    def parse_top_level(self) -> list[Decl]:
        idx = 0
        decls: list[Decl] = []
        while idx < self.n:
            idx = self.skip_nl(idx)
            if idx >= self.n:
                break
            t = self.tokens[idx].text
            if t in ("package", "import"):
                idx = self.skip_line(idx)
                continue
            if t == ";":
                idx += 1
                continue
            decl, idx = self.parse_declaration(idx, indent="", in_container=False)
            if decl is not None:
                decls.append(decl)
        return decls

    def parse_declaration(self, idx: int, indent: str, in_container: bool) -> tuple[Decl | None, int]:
        annotations, idx = self.parse_annotations(idx)
        while annotations and annotations[0][0].startswith("file:"):
            annotations.pop(0)
            more, idx = self.parse_annotations(idx)
            annotations.extend(more)

        mods, idx = self.parse_modifiers(idx)
        idx = self.skip_nl(idx)
        if idx >= self.n:
            return None, idx

        kw = self.tokens[idx].text
        is_public = not any(m in NON_PUBLIC_VISIBILITY for m in mods)
        is_preview = any(a[0].split(".")[-1] == "Preview" for a in annotations)

        if kw == "init":
            nxt = self.skip_nl(idx + 1)
            if nxt < self.n and self.tokens[nxt].text == "{":
                return None, self.skip_balanced(nxt, "{", "}")
            return None, idx + 1

        if kw == "fun":
            return self.parse_fun(idx, annotations, mods, is_public and not is_preview, indent)
        if kw in ("val", "var"):
            return self.parse_property(idx, annotations, mods, is_public, indent)
        if kw in ("class", "interface", "object"):
            return self.parse_type_decl(idx, annotations, mods, is_public, indent)
        if kw == "typealias":
            return self.parse_typealias(idx, annotations, mods, is_public, indent)
        if kw == "constructor":
            return self.parse_secondary_constructor(idx, annotations, mods, is_public, indent)

        return None, idx + 1

    def parse_fun(
        self,
        kw_idx: int,
        annotations: list[tuple[str, str]],
        mods: list[str],
        keep: bool,
        indent: str,
    ) -> tuple[Decl | None, int]:
        i = self.skip_nl(kw_idx + 1)
        type_params = ""
        if i < self.n and self.tokens[i].text == "<":
            t_start = self.tokens[i].start
            i = self.skip_balanced(i, "<", ">")
            type_params = normalize_inline(self.src[t_start : self.tokens[i - 1].end])
            i = self.skip_nl(i)

        name_start_idx = i
        paren_idx = i
        angle = 0
        while paren_idx < self.n:
            tt = self.tokens[paren_idx].text
            if tt == "<":
                angle += 1
            elif tt == ">":
                angle = max(0, angle - 1)
            elif tt == "(" and angle == 0:
                break
            paren_idx += 1

        if paren_idx >= self.n:
            return None, paren_idx

        name_raw = normalize_inline(self.src[self.tokens[name_start_idx].start : self.tokens[paren_idx - 1].end])
        short_name = name_raw.split(".")[-1]

        p_start = self.tokens[paren_idx].start
        after_params = self.skip_balanced(paren_idx, "(", ")")
        p_end = self.tokens[after_params - 1].end
        raw_params = self.src[p_start:p_end]

        i = self.skip_nl(after_params)
        return_type = ""
        if i < self.n and self.tokens[i].text == ":":
            i = self.skip_nl(i + 1)
            rt_start = self.tokens[i].start
            paren = bracket = angle = 0
            last_t = ""
            while i < self.n:
                tok = self.tokens[i]
                t = tok.text
                if tok.kind == "NL" and paren == 0 and bracket == 0 and angle == 0:
                    if last_t not in ("->", ".", "?", ",", "<", "("):
                        break
                if paren == 0 and bracket == 0 and angle == 0 and t in ("=", "{", "where", ";", "}"):
                    break
                if t == "(":
                    paren += 1
                elif t == ")":
                    paren = max(0, paren - 1)
                elif t == "[":
                    bracket += 1
                elif t == "]":
                    bracket = max(0, bracket - 1)
                elif t == "<":
                    angle += 1
                elif t == ">" and last_t != "-":
                    angle = max(0, angle - 1)
                if tok.kind != "NL":
                    last_t = t
                i += 1
            if i > 0:
                end_tok = i - 1
                while end_tok >= 0 and self.tokens[end_tok].kind == "NL":
                    end_tok -= 1
                return_type = normalize_inline(self.src[rt_start : self.tokens[end_tok].end])

        i = self.skip_nl(i)
        where_clause = ""
        if i < self.n and self.tokens[i].text == "where":
            w_start = self.tokens[i].start
            while i < self.n and self.tokens[i].text not in ("{", "=", ";", "}"):
                i += 1
            end_tok = i - 1
            while end_tok >= 0 and self.tokens[end_tok].kind == "NL":
                end_tok -= 1
            where_clause = " " + normalize_inline(self.src[w_start : self.tokens[end_tok].end])

        i = self.skip_nl(i)
        if i < self.n and self.tokens[i].text == "{":
            i = self.skip_balanced(i, "{", "}")
        elif i < self.n and self.tokens[i].text == "=":
            i = self.skip_expression(i + 1)

        if not keep or ("override" in mods and short_name in ("equals", "hashCode", "toString")):
            return None, i

        kept_mods = [m for m in mods if m in ("suspend", "operator", "infix", "inline", "override")]
        mod_prefix = (" ".join(kept_mods) + " ") if kept_mods else ""
        tp_part = f"{type_params} " if type_params else ""
        formatted_params = normalize_multiline_params(raw_params, indent=indent)
        rt_part = f": {return_type}" if return_type else ""

        lines = self.format_kept_annotations(annotations, indent=indent)
        sig = f"{indent}{mod_prefix}fun {tp_part}{name_raw}{formatted_params}{rt_part}{where_clause}"
        lines.append(sig)
        is_comp = any(a[0].split(".")[-1] == "Composable" for a in annotations)
        return Decl(kind="fun", name=short_name, code="\n".join(lines), is_composable=is_comp), i

    def parse_secondary_constructor(
        self,
        kw_idx: int,
        annotations: list[tuple[str, str]],
        mods: list[str],
        keep: bool,
        indent: str,
    ) -> tuple[Decl | None, int]:
        i = self.skip_nl(kw_idx + 1)
        if i >= self.n or self.tokens[i].text != "(":
            return None, i
        p_start = self.tokens[i].start
        after_params = self.skip_balanced(i, "(", ")")
        raw_params = self.src[p_start : self.tokens[after_params - 1].end]

        i = self.skip_nl(after_params)
        if i < self.n and self.tokens[i].text == ":":
            i = self.skip_nl(i + 1)
            if i < self.n and self.tokens[i].text in ("this", "super"):
                i = self.skip_nl(i + 1)
                if i < self.n and self.tokens[i].text == "(":
                    i = self.skip_balanced(i, "(", ")")
        i = self.skip_nl(i)
        if i < self.n and self.tokens[i].text == "{":
            i = self.skip_balanced(i, "{", "}")

        if not keep:
            return None, i
        formatted_params = normalize_multiline_params(raw_params, indent=indent)
        lines = self.format_kept_annotations(annotations, indent=indent)
        lines.append(f"{indent}constructor{formatted_params}")
        return Decl(kind="constructor", name="constructor", code="\n".join(lines)), i

    def parse_property(
        self,
        kw_idx: int,
        annotations: list[tuple[str, str]],
        mods: list[str],
        keep: bool,
        indent: str,
    ) -> tuple[Decl | None, int]:
        kw = self.tokens[kw_idx].text
        i = self.skip_nl(kw_idx + 1)
        name_start = i
        while i < self.n and self.tokens[i].text not in (":", "=", "by", ";", "}") and self.tokens[i].kind != "NL":
            i += 1
        if i <= name_start:
            return None, i
        name_raw = normalize_inline(self.src[self.tokens[name_start].start : self.tokens[i - 1].end])
        short_name = name_raw.split(".")[-1]

        prop_type = ""
        j = self.skip_nl(i)
        if j < self.n and self.tokens[j].text == ":":
            j = self.skip_nl(j + 1)
            t_start = self.tokens[j].start
            paren = bracket = angle = 0
            last_t = ""
            while j < self.n:
                tok = self.tokens[j]
                t = tok.text
                if tok.kind == "NL" and paren == 0 and bracket == 0 and angle == 0:
                    if last_t not in ("->", ".", "?", ",", "<", "("):
                        break
                if paren == 0 and bracket == 0 and angle == 0:
                    if t in ("=", "by", ";", "}"):
                        break
                    if t in ("get", "set") and j + 1 < self.n and self.tokens[j + 1].text == "(":
                        break
                    if t in NON_PUBLIC_VISIBILITY and j + 1 < self.n and self.tokens[j + 1].text == "set":
                        break
                if t == "(":
                    paren += 1
                elif t == ")":
                    paren = max(0, paren - 1)
                elif t == "[":
                    bracket += 1
                elif t == "]":
                    bracket = max(0, bracket - 1)
                elif t == "<":
                    angle += 1
                elif t == ">" and last_t != "-":
                    angle = max(0, angle - 1)
                if tok.kind != "NL":
                    last_t = t
                j += 1
            end_tok = j - 1
            while end_tok >= 0 and self.tokens[end_tok].kind == "NL":
                end_tok -= 1
            prop_type = normalize_inline(self.src[t_start : self.tokens[end_tok].end])

        init_expr = ""
        delegate_expr = ""
        k = self.skip_nl(j)
        if k < self.n and self.tokens[k].text == "=":
            expr_start = self.tokens[k + 1].start if k + 1 < self.n else self.tokens[k].end
            k = self.skip_expression(k + 1)
            end_tok = k - 1
            while end_tok >= 0 and self.tokens[end_tok].kind == "NL":
                end_tok -= 1
            if end_tok >= 0 and self.tokens[end_tok].end >= expr_start:
                init_expr = normalize_inline(self.src[expr_start : self.tokens[end_tok].end])
        elif k < self.n and self.tokens[k].text == "by":
            expr_start = self.tokens[k + 1].start if k + 1 < self.n else self.tokens[k].end
            k = self.skip_expression(k + 1)
            end_tok = k - 1
            while end_tok >= 0 and self.tokens[end_tok].kind == "NL":
                end_tok -= 1
            if end_tok >= 0 and self.tokens[end_tok].end >= expr_start:
                delegate_expr = normalize_inline(self.src[expr_start : self.tokens[end_tok].end])

        getter_annos, non_public_setter, k = self.parse_property_accessors(k)

        if not keep:
            return None, k

        all_annos = annotations + getter_annos
        lines = self.format_kept_annotations(all_annos, indent=indent)
        kept_mods = [m for m in mods if m in ("const", "override")]
        mod_prefix = (" ".join(kept_mods) + " ") if kept_mods else ""

        inferred_type = prop_type
        if not inferred_type and delegate_expr:
            m = re.match(r"mutableStateOf<(.+)>\(", delegate_expr)
            if m:
                inferred_type = m.group(1).strip()
            elif delegate_expr.startswith("mutableFloatStateOf("):
                inferred_type = "Float"
            elif delegate_expr.startswith("mutableIntStateOf("):
                inferred_type = "Int"
            elif delegate_expr.startswith("mutableStateOf("):
                inner_arg = delegate_expr[len("mutableStateOf(") : -1].strip()
                if inner_arg in ("true", "false"):
                    inferred_type = "Boolean"

        suffix = f" // {non_public_setter} set" if (kw == "var" and non_public_setter) else ""
        if "const" in mods and init_expr:
            type_part = f": {inferred_type}" if inferred_type else ""
            decl_line = f"{indent}{mod_prefix}{kw} {name_raw}{type_part} = {init_expr}"
        elif inferred_type:
            decl_line = f"{indent}{mod_prefix}{kw} {name_raw}: {inferred_type}{suffix}"
        elif init_expr:
            compact_init = init_expr if len(init_expr) <= 90 else init_expr[:87].rstrip() + "..."
            decl_line = f"{indent}{mod_prefix}{kw} {name_raw} = {compact_init}{suffix}"
        elif delegate_expr:
            compact_del = delegate_expr if len(delegate_expr) <= 80 else delegate_expr[:77].rstrip() + "..."
            decl_line = f"{indent}{mod_prefix}{kw} {name_raw} by {compact_del}{suffix}"
        else:
            decl_line = f"{indent}{mod_prefix}{kw} {name_raw}"

        lines.append(decl_line)
        return Decl(kind=kw, name=short_name, code="\n".join(lines)), k

    def parse_typealias(
        self,
        kw_idx: int,
        annotations: list[tuple[str, str]],
        mods: list[str],
        keep: bool,
        indent: str,
    ) -> tuple[Decl | None, int]:
        start = self.tokens[kw_idx].start
        i = self.skip_nl(kw_idx + 1)
        name = self.tokens[i].text if i < self.n else ""
        while i < self.n and self.tokens[i].text != "=":
            i += 1
        if i < self.n and self.tokens[i].text == "=":
            i = self.skip_expression(i + 1)
        end_tok = i - 1
        while end_tok >= 0 and self.tokens[end_tok].kind == "NL":
            end_tok -= 1
        if not keep:
            return None, i
        lines = self.format_kept_annotations(annotations, indent=indent)
        lines.append(f"{indent}{normalize_inline(self.src[start : self.tokens[end_tok].end])}")
        return Decl(kind="typealias", name=name, code="\n".join(lines)), i

    def parse_type_decl(
        self,
        kw_idx: int,
        annotations: list[tuple[str, str]],
        mods: list[str],
        keep: bool,
        indent: str,
    ) -> tuple[Decl | None, int]:
        kw = self.tokens[kw_idx].text
        is_companion = "companion" in mods and kw == "object"
        i = self.skip_nl(kw_idx + 1)

        name = ""
        if is_companion:
            if i < self.n and self.tokens[i].kind == "IDENT" and self.tokens[i].text not in ("{", ":"):
                name = self.tokens[i].text
                i = self.skip_nl(i + 1)
        else:
            if i < self.n and self.tokens[i].kind == "IDENT":
                name = self.tokens[i].text
                i = self.skip_nl(i + 1)

        type_params = ""
        if i < self.n and self.tokens[i].text == "<":
            tp_start = self.tokens[i].start
            i = self.skip_balanced(i, "<", ">")
            type_params = normalize_inline(self.src[tp_start : self.tokens[i - 1].end])
            i = self.skip_nl(i)

        ctor_annos, j = self.parse_annotations(i)
        ctor_mods, j = self.parse_modifiers(j)
        j = self.skip_nl(j)
        has_explicit_ctor = False
        if j < self.n and self.tokens[j].text == "constructor":
            has_explicit_ctor = True
            j = self.skip_nl(j + 1)
        elif ctor_annos or ctor_mods:
            j = i
            ctor_mods = []

        ctor_is_public = not any(m in NON_PUBLIC_VISIBILITY for m in ctor_mods)
        raw_ctor_params = ""
        if j < self.n and self.tokens[j].text == "(":
            p_start = self.tokens[j].start
            j = self.skip_balanced(j, "(", ")")
            if ctor_is_public:
                raw_ctor_params = self.src[p_start : self.tokens[j - 1].end]
            i = self.skip_nl(j)
        elif has_explicit_ctor:
            i = j

        supertypes = ""
        if i < self.n and self.tokens[i].text == ":":
            i = self.skip_nl(i + 1)
            st_start = self.tokens[i].start
            paren = angle = 0
            while i < self.n:
                tok = self.tokens[i]
                t = tok.text
                if paren == 0 and angle == 0:
                    if t in ("{", "where", ";", "}"):
                        break
                    if tok.kind == "NL":
                        nxt = self.skip_nl(i + 1)
                        if nxt < self.n and (self.tokens[nxt].text == "{" or self.looks_like_decl_start(nxt)):
                            break
                if t == "(":
                    paren += 1
                elif t == ")":
                    paren = max(0, paren - 1)
                elif t == "<":
                    angle += 1
                elif t == ">":
                    angle = max(0, angle - 1)
                i += 1
            end_tok = i - 1
            while end_tok >= 0 and self.tokens[end_tok].kind == "NL":
                end_tok -= 1
            if end_tok >= 0 and self.tokens[end_tok].end >= st_start:
                supertypes = normalize_inline(self.src[st_start : self.tokens[end_tok].end])

        i = self.skip_nl(i)
        body_start_idx = None
        body_end_idx = i
        if i < self.n and self.tokens[i].text == "{":
            body_start_idx = i
            body_end_idx = self.skip_balanced(i, "{", "}")

        if not keep:
            return None, body_end_idx

        kept_mods = [m for m in mods if m in ("sealed", "data", "enum", "annotation", "value", "open", "abstract", "companion", "inner")]
        header_parts = kept_mods + [kw]
        if name:
            header_parts.append(name + type_params)
        elif type_params:
            header_parts[-1] += type_params
        header = " ".join(header_parts)
        if raw_ctor_params:
            header += normalize_multiline_params(raw_ctor_params, indent=indent)
        if supertypes:
            header += f" : {supertypes}"

        lines = self.format_kept_annotations(annotations, indent=indent)

        if "enum" in mods and body_start_idx is not None:
            entries, member_decls = self.parse_enum_body(body_start_idx + 1, body_end_idx - 1, indent + "    ")
            if not member_decls and len(", ".join(entries)) <= 76:
                lines.append(f"{indent}{header} {{ {', '.join(entries)} }}")
            else:
                lines.append(f"{indent}{header} {{")
                for idx_e, e in enumerate(entries):
                    term = ";" if (member_decls and idx_e == len(entries) - 1) else ","
                    lines.append(f"{indent}    {e}{term}")
                if member_decls:
                    lines.append("")
                    for idx_m, m in enumerate(member_decls):
                        if idx_m > 0:
                            lines.append("")
                        lines.append(m.code)
                lines.append(f"{indent}}}")
            return Decl(kind="enum", name=name, code="\n".join(lines)), body_end_idx

        member_decls: list[Decl] = []
        if body_start_idx is not None:
            member_decls = self.parse_body_decls(body_start_idx + 1, body_end_idx - 1, indent + "    ")

        if not member_decls:
            lines.append(f"{indent}{header}")
        else:
            lines.append(f"{indent}{header} {{")
            for idx_m, m in enumerate(member_decls):
                if idx_m > 0 and (m.kind in ("class", "interface", "object", "enum") or "\n" in m.code or "\n" in member_decls[idx_m - 1].code):
                    lines.append("")
                lines.append(m.code)
            lines.append(f"{indent}}}")

        return Decl(kind=kw, name=name or "companion", code="\n".join(lines)), body_end_idx

    def parse_enum_body(self, start_idx: int, end_idx: int, indent: str) -> tuple[list[str], list[Decl]]:
        entries: list[str] = []
        i = start_idx
        while i < end_idx:
            i = self.skip_nl(i)
            if i >= end_idx:
                break
            if self.tokens[i].text == ";":
                i += 1
                break
            if self.tokens[i].text == ",":
                i += 1
                continue
            entry_start = self.tokens[i].start
            entry_name = self.tokens[i].text
            i += 1
            i = self.skip_nl(i)
            entry_end = self.tokens[i - 1].end
            if i < end_idx and self.tokens[i].text == "(":
                i = self.skip_balanced(i, "(", ")")
                entry_end = self.tokens[i - 1].end
                i = self.skip_nl(i)
            if i < end_idx and self.tokens[i].text == "{":
                i = self.skip_balanced(i, "{", "}")
            entry_text = normalize_inline(self.src[entry_start:entry_end])
            entries.append(entry_text if entry_text else entry_name)
            if i < end_idx and self.tokens[i].text == ",":
                i += 1
        members = self.parse_body_decls(i, end_idx, indent)
        return entries, members

    def parse_body_decls(self, start_idx: int, end_idx: int, indent: str) -> list[Decl]:
        decls: list[Decl] = []
        i = start_idx
        while i < end_idx:
            i = self.skip_nl(i)
            if i >= end_idx:
                break
            if self.tokens[i].text == ";":
                i += 1
                continue
            decl, next_i = self.parse_declaration(i, indent=indent, in_container=True)
            if next_i <= i:
                i += 1
                continue
            i = min(next_i, end_idx)
            if decl is not None:
                decls.append(decl)
        return decls


def parse_kotlin_file(path: Path) -> FileApi:
    src = path.read_text(encoding="utf-8")
    parser = KotlinParser(src)
    decls = parser.parse_top_level()
    rel = path.relative_to(SRC_ROOT).as_posix()
    return FileApi(
        rel_path=rel,
        file_name=path.name,
        file_stem=path.stem,
        declarations=decls,
    )


def render_icons_block() -> str:
    icons_dir = SRC_ROOT / "icons"
    main_file = icons_dir / "KlickIcons.kt"
    src = main_file.read_text(encoding="utf-8")

    builder_to_category: dict[str, str] = {}
    category_order: list[str] = []
    for path in sorted(icons_dir.glob("KlickIcons*.kt")):
        if path.name == "KlickIcons.kt":
            continue
        cat = path.stem.removeprefix("KlickIcons")
        if cat not in category_order:
            category_order.append(cat)
        text = path.read_text(encoding="utf-8")
        for m in re.finditer(r"\bfun\s+(build[A-Za-z0-9_]+)\s*\(", text):
            builder_to_category[m.group(1)] = cat

    grouped: dict[str, list[str]] = {}
    total = 0
    for m in re.finditer(
        r"^\s*val\s+([A-Za-z0-9_]+)\s*:\s*ImageVector\b[^\n]*?\b(build[A-Za-z0-9_]+)\s*\(",
        src,
        flags=re.MULTILINE,
    ):
        icon_name, builder_name = m.group(1), m.group(2)
        cat = builder_to_category.get(builder_name, "Other")
        grouped.setdefault(cat, []).append(icon_name)
        total += 1

    ordered_cats = [c for c in ("Navigation", "Actions", "Status", "Media") if c in grouped]
    for c in sorted(grouped.keys()):
        if c not in ordered_cats:
            ordered_cats.append(c)

    lines = [
        "## Public API (`com.nanami.klickui.icons`)",
        "",
        f"`object KlickIcons` — `{total}` icons (`ImageVector`):",
        "",
        "| Category | Icons |",
        "| :--- | :--- |",
    ]
    for cat in ordered_cats:
        icons = grouped[cat]
        icon_list = ", ".join(f"`{name}`" for name in icons)
        lines.append(f"| {cat} ({len(icons)}) | {icon_list} |")
    return "\n".join(lines)


def render_module_block(module_key: str, subdir: str, package_name: str) -> tuple[str, list[FileApi]]:
    if module_key == "icons":
        icon_file = parse_kotlin_file(SRC_ROOT / "icons" / "KlickIcons.kt")
        return render_icons_block(), [icon_file]

    target_dir = SRC_ROOT / subdir
    files = sorted(target_dir.glob("*.kt"), key=lambda p: p.name)
    parsed_files: list[FileApi] = []
    lines = [f"## Public API (`{package_name}`)", ""]

    for path in files:
        api = parse_kotlin_file(path)
        parsed_files.append(api)
        if not api.declarations:
            continue
        lines.append(f"### `{api.file_name}`")
        lines.append("```kotlin")
        for idx, decl in enumerate(api.declarations):
            if idx > 0:
                lines.append("")
            lines.append(decl.code)
        lines.append("```")
        lines.append("")

    return "\n".join(lines).rstrip(), parsed_files


def replace_auto_block(content: str, generated_body: str) -> str:
    start_idx = content.find(START_MARKER)
    end_idx = content.find(END_MARKER)
    if start_idx == -1 or end_idx == -1 or end_idx < start_idx:
        raise ValueError(f"Missing or invalid {START_MARKER} ... {END_MARKER} markers")
    before = content[: start_idx + len(START_MARKER)]
    after = content[end_idx:]
    return f"{before}\n{generated_body}\n{after}"


def check_llms_registration(all_parsed: dict[str, list[FileApi]]) -> list[str]:
    errors: list[str] = []
    if not LLMS_TXT.exists():
        return [f"Missing root entry file: {LLMS_TXT.relative_to(ROOT).as_posix()}"]

    llms_text = LLMS_TXT.read_text(encoding="utf-8")

    for _, _, _, doc_rel in MODULES:
        if doc_rel not in llms_text:
            errors.append(f"llms.txt does not reference module doc: {doc_rel}")

    configured_dirs = {subdir for _, subdir, _, _ in MODULES}
    for kt_file in sorted(SRC_ROOT.rglob("*.kt")):
        rel_dir = kt_file.parent.relative_to(SRC_ROOT).as_posix()
        if rel_dir not in configured_dirs:
            api = parse_kotlin_file(kt_file)
            if api.declarations:
                errors.append(
                    f"Unmapped source directory with public API: {kt_file.relative_to(SRC_ROOT).as_posix()}"
                )

    for module_key, subdir, _, _ in MODULES:
        if not subdir.startswith("components/"):
            continue
        for api in all_parsed.get(module_key, []):
            if not api.declarations:
                continue
            declared_names = [d.name for d in api.declarations]
            if api.file_stem in declared_names:
                pattern = rf"(?<![A-Za-z0-9_]){re.escape(api.file_stem)}(?![A-Za-z0-9_])"
                if not re.search(pattern, llms_text):
                    errors.append(
                        f"Public component file not registered in llms.txt: {api.rel_path} (expected `{api.file_stem}`)"
                    )
            else:
                candidates = [api.file_stem] + declared_names
                matched = any(
                    re.search(rf"(?<![A-Za-z0-9_]){re.escape(name)}(?![A-Za-z0-9_])", llms_text)
                    for name in candidates
                )
                if not matched:
                    preview = ", ".join(declared_names[:4])
                    errors.append(
                        f"Public component file not registered in llms.txt: {api.rel_path} (symbols: {preview})"
                    )
    return errors


def print_stats(all_parsed: dict[str, list[FileApi]]) -> None:
    total_files = 0
    total_decls = 0
    total_composables = 0
    for module_key, subdir, _, _ in MODULES:
        apis = all_parsed[module_key]
        pub_files = [a for a in apis if a.declarations]
        decls = sum(len(a.declarations) for a in apis)
        comps = sum(1 for a in apis for d in a.declarations if d.is_composable)
        total_files += len(pub_files)
        total_decls += decls
        total_composables += comps
        print(f"  {module_key:<12} ({subdir:<22}): {len(pub_files):2d} files, {decls:3d} decls, {comps:2d} composables")
    print(f"  TOTAL: {total_files} public files, {total_decls} top-level public decls, {total_composables} @Composable funcs")


def main() -> int:
    parser = argparse.ArgumentParser(description="Sync and verify KlickUI AI agent documentation.")
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument("--write", action="store_true", help="Refresh AUTO-API blocks in docs/ai/*.md")
    mode.add_argument("--check", action="store_true", help="Verify docs/ai/*.md and llms.txt are in sync")
    mode.add_argument("--dump", metavar="MODULE", help="Dump generated AUTO-API block for a module (or 'all')")
    args = parser.parse_args()

    rendered: dict[str, str] = {}
    all_parsed: dict[str, list[FileApi]] = {}
    for module_key, subdir, package_name, _ in MODULES:
        block, parsed = render_module_block(module_key, subdir, package_name)
        rendered[module_key] = block
        all_parsed[module_key] = parsed

    if args.dump:
        targets = [m[0] for m in MODULES] if args.dump == "all" else [args.dump]
        for key in targets:
            if key not in rendered:
                print(f"Unknown module: {key}", file=sys.stderr)
                return 2
            print(f"=== {key} ===")
            print(rendered[key])
            print()
        print("=== STATS ===")
        print_stats(all_parsed)
        return 0

    if args.write:
        updated = 0
        for module_key, _, _, doc_rel in MODULES:
            doc_path = ROOT / doc_rel
            if not doc_path.exists():
                print(f"ERROR: Missing doc file {doc_rel}", file=sys.stderr)
                return 1
            original = doc_path.read_text(encoding="utf-8")
            refreshed = replace_auto_block(original, rendered[module_key])
            if refreshed != original:
                doc_path.write_text(refreshed, encoding="utf-8", newline="\n")
                updated += 1
                print(f"Updated {doc_rel}")
            else:
                print(f"Up-to-date {doc_rel}")
        print(f"\nSynced {len(MODULES)} docs ({updated} modified).")
        print_stats(all_parsed)
        return 0

    errors: list[str] = []
    for module_key, _, _, doc_rel in MODULES:
        doc_path = ROOT / doc_rel
        if not doc_path.exists():
            errors.append(f"Missing doc file: {doc_rel}")
            continue
        original = doc_path.read_text(encoding="utf-8")
        try:
            expected = replace_auto_block(original, rendered[module_key])
        except ValueError as exc:
            errors.append(f"{doc_rel}: {exc}")
            continue
        if original != expected:
            diff = "".join(
                difflib.unified_diff(
                    original.splitlines(keepends=True),
                    expected.splitlines(keepends=True),
                    fromfile=f"{doc_rel} (current)",
                    tofile=f"{doc_rel} (expected)",
                    n=2,
                )
            )
            errors.append(f"AUTO-API drift in {doc_rel}:\n{diff}")

    errors.extend(check_llms_registration(all_parsed))

    if errors:
        print("AI docs check FAILED:\n", file=sys.stderr)
        for err in errors:
            print(err, file=sys.stderr)
            print(file=sys.stderr)
        return 1

    print("AI docs check PASSED.")
    print_stats(all_parsed)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
