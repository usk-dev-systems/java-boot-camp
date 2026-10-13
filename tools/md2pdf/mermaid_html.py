"""Markdown を、ブラウザ（Edge）で印刷するための HTML にする。Mermaid の図（ガントチャートなど）も描ける。

build_pdf.py（WeasyPrint）は JavaScript を動かせず、Mermaid の図を描けないため、こちらは Edge で描かせて印刷する。
使い方は mermaid_pdf.sh を参照。図は A3 横の1ページに収め、ほかは A4 横にする。
3つ目の引数に sheet を付けると、全体を A3 横の1枚に2段組みで収める（講師用の地図など、1枚で見たいもの）。
"""

import re
import sys

import markdown

src = open(sys.argv[1], encoding="utf-8").read()
blocks = []


def keep(match: re.Match) -> str:
    blocks.append(match.group(1))
    return "\n\nMERMAID_BLOCK_%d\n\n" % (len(blocks) - 1)


src = re.sub(r"```mermaid\n(.*?)```", keep, src, flags=re.S)
html = markdown.markdown(src, extensions=["tables", "fenced_code", "sane_lists"])
for i, block in enumerate(blocks):
    figure = '<div class="chart"><pre class="mermaid">%s</pre></div>' % block.replace("<", "&lt;")
    html = html.replace("<p>MERMAID_BLOCK_%d</p>" % i, figure)
# 図の直前の見出しは、図と同じページに入れる（見出しだけが前のページに残らないように）
html = re.sub(r'(<h[23][^>]*>.*?</h[23]>)\s*<div class="chart">', r'<div class="chart">\1', html)

css = """
@page { size: A4 landscape; margin: 12mm; }
@page chart { size: A3 landscape; margin: 10mm; }
body { font-family: "Yu Gothic UI", "Meiryo", sans-serif; font-size: 10pt; line-height: 1.6; color: #222; }
h1 { font-size: 16pt; color: #1f4e79; border-bottom: 2px solid #1f4e79; padding-bottom: 4px; }
h2 { font-size: 13pt; color: #1f4e79; border-bottom: 1px solid #bbb; margin-top: 18px; }
table { border-collapse: collapse; width: 100%; margin: 8px 0; font-size: 9pt; }
tr { page-break-inside: avoid; }
th, td { border: 1px solid #bbb; padding: 3px 6px; vertical-align: top; }
th { background: #eef2f6; }
a { color: #1f4e79; text-decoration: none; }
/* 図は縦に長いので、A3 横の1ページに収める（A4 だと途中で切れる） */
.chart { page: chart; break-before: page; break-after: page; }
.chart svg { height: 250mm !important; width: auto !important; max-width: none !important; display: block; margin: 0 auto; }
"""
if len(sys.argv) > 3 and sys.argv[3] == "sheet":
    css += """
@page { size: A3 landscape; margin: 10mm; }
body { font-size: 8.5pt; line-height: 1.45; column-count: 2; column-gap: 10mm; }
h1 { column-span: all; font-size: 15pt; margin: 0 0 6px; }
h2 { font-size: 11pt; margin-top: 10px; break-after: avoid; }
table { font-size: 8pt; }
table, pre { break-inside: avoid; }
pre { font-family: "Consolas", "MS Gothic", monospace; font-size: 7.5pt; line-height: 1.35; background: #f3f3f3; border: 1px solid #bbb; padding: 6px; }
code { font-family: "Consolas", "MS Gothic", monospace; }
"""

page = f"""<!doctype html><html lang="ja"><head><meta charset="utf-8"><style>{css}</style>
<script src="https://cdn.jsdelivr.net/npm/mermaid@11.4.1/dist/mermaid.min.js"></script>
<script>mermaid.initialize({{ startOnLoad: true, theme: "default", gantt: {{ useMaxWidth: true, barHeight: 16, fontSize: 11, sectionFontSize: 11 }} }});</script>
</head><body>{html}</body></html>"""
open(sys.argv[2], "w", encoding="utf-8").write(page)
print("HTML を作りました（図 %d 個）" % len(blocks))
