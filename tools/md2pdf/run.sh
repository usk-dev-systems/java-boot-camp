#!/bin/sh
# 教材の Markdown を PDF にする。変換に使うライブラリとフォントは使い捨てのコンテナにだけ入れ、PC には入れない。
# 使い方（リポジトリの一番上で）:
#   sh tools/md2pdf/run.sh ch00              # 1つ
#   sh tools/md2pdf/run.sh ch01 ch02 ch05    # いくつか
#   sh tools/md2pdf/run.sh all               # 全 Chapter・付録・カリキュラム
# 出力先: dist/（Git には記録しない）
set -eu

if [ "$#" -eq 0 ]; then
  echo "使い方: sh tools/md2pdf/run.sh ch00 [ch01 …] | all" >&2
  exit 1
fi
if [ "$1" = "all" ]; then
  set -- ch00 ch01 ch02 ch03 ch04 ch05 ch06 ch07 ch08 ch09 ch10 appendix curriculum longterm
fi

# 1つのコンテナの中で、続けて変換する（コンテナの準備は1回で済ませる）
commands=""
for target in "$@"; do
  case "$target" in
    ch00)
      dir="docs/materials/ch00-git-setup"
      files="README.md 00-before-the-day.md 01-install.md 02-git-basics.md 03-git-setup-and-clone.md 04-mysql.md 05-intellij.md 06-final-check.md errors.md checklist.md"
      ;;
    ch[0-9][0-9])
      dir=$(ls -d docs/materials/"$target"-* 2>/dev/null | head -n 1)
      if [ -z "$dir" ]; then
        echo "教材のフォルダが見つかりません: $target" >&2
        exit 1
      fi
      # README → 本文（番号順）→ 仕様・障害の報告 → 課題 → ヒント → エラー集 → チェックリスト → テンプレート
      files="README.md"
      for f in $(cd "$dir" && ls [0-9][0-9]-*.md 2>/dev/null); do files="$files $f"; done
      for f in spec.md incidents.md assignments.md hints.md errors.md checklist.md report-template.md; do
        if [ -f "$dir/$f" ]; then files="$files $f"; fi
      done
      ;;
    appendix)
      dir="docs/materials/appendix"
      files="README.md a-older-spring-code.md b-mybatis.md c-put-patch-rest.md d-jwt.md"
      ;;
    curriculum)
      dir="docs/plan"
      files="01_weekly-curriculum.md"
      ;;
    longterm)
      dir="docs/long-term-ver"
      files="README.md 01_weekly-curriculum.md 02_study-plan.md 04_gantt-spreadsheet.md"
      ;;
    *)
      echo "未対応の対象です: $target" >&2
      exit 1
      ;;
  esac
  # 表紙のタイトルは、最初のファイルの1行目の見出し
  title=$(head -n 1 "$dir/$(echo "$files" | cut -d' ' -f1)" | sed 's/^# *//')
  args=""
  for f in $files; do
    args="$args /work/$dir/$f"
  done
  commands="$commands python /work/tools/md2pdf/build_pdf.py /out/${target}.pdf '$title' $args && chown $(id -u):$(id -g) /out/${target}.pdf &&"
done

mkdir -p dist
docker run --rm \
  -v "$(pwd)":/work:ro \
  -v "$(pwd)/dist":/out \
  python:3.12-slim sh -c "
    apt-get update -qq &&
    apt-get install -y -qq --no-install-recommends libpango-1.0-0 libpangoft2-1.0-0 fonts-noto-cjk fonts-dejavu-core >/dev/null &&
    pip install -q --no-cache-dir --root-user-action=ignore markdown==3.7 weasyprint==63.1 &&
    $commands
    true
  "
