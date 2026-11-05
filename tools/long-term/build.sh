#!/bin/sh
# 長期版のひな形（xlsx）と共有用のガントを作る。ライブラリ（openpyxl・holidays）は使い捨てのコンテナにだけ入れる。
# 使い方（リポジトリの一番上で）: sh tools/long-term/build.sh
set -eu
docker run --rm --user "$(id -u):$(id -g)" -v "$(pwd)":/work -w /work python:3.12-slim sh -c "
  pip install -q --root-user-action=ignore --target /tmp/py openpyxl==3.1.5 holidays==0.60 >/dev/null 2>&1 &&
  PYTHONPATH=/tmp/py python tools/long-term/build.py"
