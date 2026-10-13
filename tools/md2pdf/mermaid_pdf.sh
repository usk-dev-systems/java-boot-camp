#!/bin/sh
# Markdown を、WSL から Windows の Edge で印刷して PDF にする。Mermaid の図（ガントなど）も描ける。
# 使い方（リポジトリの一番上で）:
#   sh tools/md2pdf/mermaid_pdf.sh docs/plan/02_gantt-learning.md gantt-learning        # 学習期間のガント
#   sh tools/md2pdf/mermaid_pdf.sh docs/instructor/map.md instructor-map sheet          # 講師用の地図（A3 横の1枚）
# 出力先: dist/<名前>.pdf
# Edge は、ふだんの閲覧データとは別の作業用プロフィール（%TEMP%\shinsei-shot-profile）で動かす。
set -eu

src="$1"
name="$2"
layout="${3:-}"
port=8811
work="dist/.mermaid"
mkdir -p "$work"

# Markdown → HTML（変換のライブラリは使い捨てのコンテナにだけ入れる）
docker run --rm --user "$(id -u):$(id -g)" -v "$(pwd)":/work -w /work python:3.12-slim sh -c "
  pip install -q --root-user-action=ignore --target /tmp/py markdown==3.7 >/dev/null 2>&1 &&
  PYTHONPATH=/tmp/py python tools/md2pdf/mermaid_html.py '$src' '$work/$name.html' $layout"

if ss -ltn | grep -q ":$port "; then
  echo "ポート $port が使われています。スクリプトの port を変えてください" >&2
  exit 1
fi
python3 -m http.server "$port" --bind 127.0.0.1 --directory "$work" >/dev/null 2>&1 &
server=$!
trap 'kill $server 2>/dev/null' EXIT
sleep 1

profile="$(cd /mnt/c && cmd.exe /c 'echo %TEMP%' 2>/dev/null | tr -d '\r')\\shinsei-shot-profile"
out="$(wslpath -w "$(pwd)/dist")\\$name.pdf"
(cd /mnt/c && "/mnt/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe" --headless=new --disable-gpu \
  --user-data-dir="$profile" --no-pdf-header-footer --virtual-time-budget=15000 \
  --print-to-pdf="$out" "http://localhost:$port/$name.html" 2>&1 | grep "written" || true)
echo "作りました: dist/$name.pdf"
