#!/bin/sh
# 教材の Markdown を PDF にする。変換に使うライブラリとフォントは使い捨てのコンテナにだけ入れ、PC には入れない。
# 使い方（リポジトリの一番上で）:
#   sh tools/md2pdf/run.sh ch00
# 出力先: dist/（Git には記録しない）
set -eu

chapter="$1"
case "$chapter" in
  ch00)
    title="Chapter 0 開発環境の準備 手順書"
    dir="docs/materials/ch00-git-setup"
    files="README.md 00-before-the-day.md 01-install.md 02-git-basics.md 03-git-setup-and-clone.md 04-mysql.md 05-intellij.md 06-final-check.md errors.md checklist.md"
    ;;
  *)
    echo "未対応の Chapter です: $chapter" >&2
    exit 1
    ;;
esac

mkdir -p dist
args=""
for f in $files; do
  args="$args /work/$dir/$f"
done

docker run --rm \
  -v "$(pwd)":/work:ro \
  -v "$(pwd)/dist":/out \
  python:3.12-slim sh -c "
    apt-get update -qq &&
    apt-get install -y -qq --no-install-recommends libpango-1.0-0 libpangoft2-1.0-0 fonts-noto-cjk >/dev/null &&
    pip install -q --no-cache-dir --root-user-action=ignore markdown==3.7 weasyprint==63.1 &&
    python /work/tools/md2pdf/build_pdf.py /out/${chapter}.pdf '$title' $args &&
    chown $(id -u):$(id -g) /out/${chapter}.pdf
  "
