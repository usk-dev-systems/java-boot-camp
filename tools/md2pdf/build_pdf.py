"""教材の Markdown を1つの PDF にまとめる。

Docker コンテナの中で run.sh から実行する前提（markdown と weasyprint はコンテナ内にだけ入れる）。
使い方: python build_pdf.py <出力PDF> <表紙のタイトル> <Markdownファイル>...
"""

import datetime
import html as html_lib
import re
import unicodedata
import sys
from pathlib import Path

import markdown
from markdown.extensions.toc import slugify_unicode
from weasyprint import HTML

# コードの欄は、コピーしたコマンドが壊れないよう折り返さない。標準の文字の大きさ（8pt）で1行に収まるのは、この幅（半角の文字数）まで
MAX_CODE_LINE = 120
# 長い行がある欄は、1行に収まるよう文字を小さくする。ただし、これより小さくすると読めないので、それでも収まらない行は警告する
BASE_CODE_PT = 8.0
MIN_CODE_PT = 4.5

# PDF のフォントには絵文字がないため、意味の分かる文字に置き換える
EMOJI = {
    "✅": "【成功】",
    "❌": "【失敗】",
    "⚠️": "【注意】",
    "💡": "【ヒント】",
}

# コードの欄の英数字と罫線（─│├ など）は DejaVu Sans Mono で描く。日本語のフォントは罫線を全角の幅で描くため、
# ツリーなどの図が崩れる。日本語の文字だけが、次の Noto Sans Mono CJK JP で描かれる
CSS = """
@page {
  size: A4;
  margin: 18mm 16mm 18mm 16mm;
  @bottom-center { content: counter(page) " / " counter(pages); font-size: 8.5pt; color: #555; }
}
body { font-family: "Noto Sans CJK JP", sans-serif; font-size: 10pt; line-height: 1.7; color: #222; }
h1 { font-size: 17pt; color: #1f4e79; border-bottom: 2px solid #1f4e79; padding-bottom: 4px; margin-top: 0; }
h2 { font-size: 13pt; color: #1f4e79; margin-top: 18px; border-bottom: 1px solid #bbb; }
h3 { font-size: 11pt; margin-top: 14px; }
section.doc { page-break-before: always; }
table { border-collapse: collapse; width: 100%; margin: 8px 0; font-size: 9pt; page-break-inside: auto; }
tr { page-break-inside: avoid; }
th, td { border: 1px solid #bbb; padding: 4px 6px; vertical-align: top; }
th { background: #eef2f6; }
code { font-family: "DejaVu Sans Mono", "Noto Sans Mono CJK JP", monospace; background: #f3f3f3; padding: 0 2px; font-size: 9pt; }
pre { background: #f3f3f3; border: 1px solid #bbb; padding: 6px 8px; white-space: pre; font-size: 8pt; page-break-inside: avoid; }
pre code { font-size: 8pt; }
pre code { padding: 0; background: none; }
blockquote { border-left: 3px solid #bbb; margin: 8px 0; padding: 2px 10px; color: #444; }
a { color: #1f4e79; text-decoration: none; }
.cover { text-align: center; padding-top: 70mm; }
.cover h1 { border: none; font-size: 22pt; }
.cover p { color: #555; }
.toc { margin: 20mm auto 0; width: 70%; text-align: left; }
"""


def display_width(line: str) -> int:
    # 全角の文字は、半角の2文字分の幅として数える
    return sum(2 if unicodedata.east_asian_width(ch) in ("W", "F") else 1 for ch in line)


def file_id(path: Path) -> str:
    return "file-" + path.stem


def convert(path: Path, known_files: set[str]) -> str:
    text = path.read_text(encoding="utf-8")
    for emoji, word in EMOJI.items():
        text = text.replace(emoji, word)
    md = markdown.Markdown(
        extensions=["tables", "fenced_code", "toc", "sane_lists"],
        extension_configs={"toc": {"slugify": slugify_unicode}},
    )
    html = md.convert(text)

    def shrink(match: re.Match) -> str:
        attrs, content = match.group(1), match.group(2)
        width = max((display_width(line) for line in html_lib.unescape(content).splitlines()), default=0)
        if width <= MAX_CODE_LINE:
            return match.group(0)
        size = BASE_CODE_PT * MAX_CODE_LINE / width
        if size < MIN_CODE_PT:
            print(f"警告: {path.name} のコード行が幅 {width} あり、PDF で切れます: {html_lib.unescape(content).strip()[:40]}...")
            size = MIN_CODE_PT
        return f'<pre style="font-size: {size:.1f}pt"><code{attrs} style="font-size: {size:.1f}pt">{content}</code></pre>'

    html = re.sub(r"<pre><code([^>]*)>(.*?)</code></pre>", shrink, html, flags=re.S)

    # ファイル間のリンクを PDF 内のリンクに直す。PDF に含まれないファイルへのリンクは文字だけ残す
    def relink(match: re.Match) -> str:
        target, label = match.group(1), match.group(2)
        if target.startswith("http"):
            return match.group(0)
        name, _, anchor = target.partition("#")
        if name == "":
            return f'<a href="#{anchor}">{label}</a>'
        if Path(name).name in known_files:
            return f'<a href="#{anchor or file_id(Path(name))}">{label}</a>'
        return label

    html = re.sub(r'<a href="([^"]+)">(.*?)</a>', relink, html)

    # 手順の途中にコードの欄があると番号付きリストが分かれる。PDF 描画側は start 属性を使わないため、続きの番号を CSS で指定する
    html = re.sub(
        r'<ol start="(\d+)">',
        lambda m: f'<ol start="{m.group(1)}" style="counter-reset: list-item {int(m.group(1)) - 1}">',
        html,
    )
    return f'<section class="doc" id="{file_id(path)}">{html}</section>'


def main() -> None:
    output, title, *sources = sys.argv[1:]
    paths = [Path(s) for s in sources]
    known = {p.name for p in paths}

    toc_items = []
    for p in paths:
        first_heading = re.search(r"^#\s+(.+)$", p.read_text(encoding="utf-8"), re.M)
        toc_items.append(f'<li><a href="#{file_id(p)}">{first_heading.group(1) if first_heading else p.name}</a></li>')

    cover = (
        f'<div class="cover"><h1>{title}</h1>'
        f"<p>Java バックエンド養成プログラム</p>"
        f"<p>作成日：{datetime.date.today().isoformat()}</p>"
        f'<ol class="toc">{"".join(toc_items)}</ol></div>'
    )
    body = "".join(convert(p, known) for p in paths)
    page = f'<html lang="ja"><head><meta charset="utf-8"><style>{CSS}</style></head><body>{cover}{body}</body></html>'
    HTML(string=page).write_pdf(output)
    print(f"作成しました: {output}")


if __name__ == "__main__":
    main()
