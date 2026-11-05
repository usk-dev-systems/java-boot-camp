#!/bin/sh
# gantt-template.xlsx の数式を LibreOffice で再計算して検査する（使い捨てのコンテナ。PC には何も入れない）。
# 使い方（リポジトリの一番上で）: sh tools/long-term/verify.sh
set -eu
docker run --rm -v "$(pwd)":/work:ro -w /work python:3.12-slim sh -c "
  apt-get update -qq >/dev/null &&
  apt-get install -y -qq --no-install-recommends libreoffice-calc fonts-noto-cjk >/dev/null 2>&1 &&
  pip install -q --root-user-action=ignore --target /tmp/py openpyxl==3.1.5 holidays==0.60 >/dev/null 2>&1 &&
  PYTHONPATH=/tmp/py HOME=/tmp python tools/long-term/verify.py"
