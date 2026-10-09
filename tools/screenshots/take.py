"""統合演習アプリの画面を、場面（段階・立場）ごとに撮影して docs/screenshots/ に保存する。

WSL から Windows の Microsoft Edge を headless で動かして撮る（Linux 側にブラウザを入れないため）。
Edge は、ふだんの閲覧データとは別の作業用プロフィール（%TEMP%\\shinsei-shot-profile）で起動する。

使い方（リポジトリの一番上で）:
    python3 tools/screenshots/take.py

撮る場面と画面を変えるときは、下の SCENES を直す。撮り直すと、docs/screenshots/app-frontend/ の中身と README.md は作り直される。
"""

import os
import shutil
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
STATIC = ROOT / "app-complete/src/main/resources/static"
OUT = ROOT / "docs/screenshots/app-frontend"
EDGE = "/mnt/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"

# 画面のファイル名 → 一覧に出す名前
SCREEN_NAMES = {
    "login.html": "ログイン",
    "index.html": "メニュー",
    "employees.html": "社員一覧",
    "employee-detail.html?id=3": "社員詳細",
    "employee-form.html": "社員登録",
    "departments.html": "部署",
    "request-types.html": "申請種別",
    "approval-request-form.html": "新規申請",
    "my-approval-requests.html": "自分の申請",
    "approval-request-detail.html?id=15": "申請詳細（池田 恵の備品購入・申請中）",
    "approval-request-detail.html?id=1": "申請詳細（鈴木 一郎の交通費・申請中）",
    "approval-request-detail.html?id=4": "申請詳細（却下済み）",
    "pending-approval-requests.html": "承認待ち",
    "expense-report.html": "経費集計",
}

# 場面：フォルダ名、模擬サーバーのモード、説明、撮る画面、スマートフォン幅でも撮る画面
SCENES = [
    {
        "folder": "ch05-ch06_no-auth",
        "mode": "noauth",
        "title": "Ch5〜Ch6：認証なし（社員の API だけ実装済み）",
        "note": "学習者が Ch5 で最初に見る状態。ログインがなく、部署・申請種別・申請の API はまだ無いので「この機能はまだ実装されていません（404）」と表示される。社員登録の部署は数字で入力する。",
        "screens": ["index.html", "employees.html", "employee-detail.html?id=3", "employee-form.html", "departments.html", "my-approval-requests.html"],
        "phone": ["employees.html"],
    },
    {
        "folder": "ch07-on_logged-out",
        "mode": "loggedout",
        "title": "Ch7 以降：ログインしていない",
        "note": "Ch7 でログインを作った後、ログインせずに開いた状態。どの画面を開いてもログイン画面に移る。",
        "screens": ["login.html"],
        "phone": ["login.html"],
    },
    {
        "folder": "ch07-on_admin",
        "mode": "admin",
        "title": "Ch7 以降：管理者（山田 太郎・人事部）",
        "note": "すべての機能が完成した状態を、管理者で見たもの。マスタ（社員・部署・申請種別）の登録・編集・削除と、経費集計ができる。",
        "screens": [
            "index.html", "employees.html", "employee-detail.html?id=3", "employee-form.html", "departments.html",
            "request-types.html", "approval-request-form.html", "my-approval-requests.html",
            "approval-request-detail.html?id=4", "pending-approval-requests.html", "expense-report.html",
        ],
        "phone": ["departments.html"],
    },
    {
        "folder": "ch07-on_manager",
        "mode": "manager",
        "title": "Ch7 以降：上長（佐藤 花子・開発部）",
        "note": "同じ部署（開発部）の申請を承認・却下できる。件名にスクリプトを入れた申請（ID 15）が、文字のまま表示されることも確かめている。",
        "screens": ["index.html", "pending-approval-requests.html", "approval-request-detail.html?id=15", "departments.html"],
        "phone": ["approval-request-detail.html?id=15"],
    },
    {
        "folder": "ch07-on_employee",
        "mode": "employee",
        "title": "Ch7 以降：一般社員（鈴木 一郎・開発部）",
        "note": "自分の申請の取り下げはできるが、承認・却下とマスタの編集はできない。承認待ちの画面は権限がないと表示される。",
        "screens": ["index.html", "my-approval-requests.html", "approval-request-detail.html?id=1", "pending-approval-requests.html", "departments.html"],
        "phone": [],
    },
]

THEMES = [("light", 1), ("dark", 0)]  # Chromium の preferredColorScheme：0 がダーク、1 がライト


def windows_temp() -> str:
    # WSL のフォルダから cmd.exe を呼ぶと UNC パスの警告（Shift_JIS）が出るため、Windows 側のフォルダで実行する
    result = subprocess.run(["cmd.exe", "/c", "echo %TEMP%"], capture_output=True, check=True, cwd="/mnt/c")
    return result.stdout.decode("cp932", errors="replace").strip()


def to_windows_path(path: Path) -> str:
    return subprocess.run(["wslpath", "-w", str(path)], capture_output=True, text=True, check=True).stdout.strip()


def file_slug(screen: str) -> str:
    return screen.replace(".html", "").replace("?id=", "_id")


def shoot(profile: str, port: int, screen: str, scheme: int, width: int, out: Path) -> None:
    subprocess.run(
        [
            EDGE, "--headless=new", "--disable-gpu", "--hide-scrollbars",
            "--user-data-dir=" + profile, "--window-size=%d,900" % width, "--virtual-time-budget=8000",
            "--blink-settings=preferredColorScheme=%d" % scheme,
            "--screenshot=" + to_windows_path(out), "http://localhost:%d/%s" % (port, screen),
        ],
        capture_output=True, check=False, timeout=120,
    )
    if not out.exists():
        raise RuntimeError("撮影に失敗しました: " + str(out))


def main() -> None:
    if not Path(EDGE).exists():
        sys.exit("Microsoft Edge が見つかりません: " + EDGE)
    profile = windows_temp() + "\\shinsei-shot-profile"
    if OUT.exists():
        shutil.rmtree(OUT)
    OUT.mkdir(parents=True)

    servers = []
    lines = [
        "# 画面のスクリーンショット：統合演習アプリ（フロントエンド）",
        "",
        "撮影日：" + time.strftime("%Y-%m-%d") + "　／　撮り直し：`python3 tools/screenshots/take.py`（模擬サーバーのデータで撮影。実際のバックエンドとは別）",
        "",
        "ファイル名は `画面_テーマ.png`。`_phone` が付いたものはスマートフォン相当の幅（500px）。",
        "",
        "| 場面 | フォルダ | 枚数 |",
        "|---|---|---|",
    ]
    sections = []
    try:
        for index, scene in enumerate(SCENES):
            port = 8800 + index
            env = dict(os.environ, MODE=scene["mode"], PORT=str(port))
            servers.append(subprocess.Popen([sys.executable, "-I", str(Path(__file__).with_name("mock_server.py")), str(STATIC)], env=env,
                                            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL))
        time.sleep(2)

        for index, scene in enumerate(SCENES):
            port = 8800 + index
            folder = OUT / scene["folder"]
            folder.mkdir()
            images = []
            for screen in scene["screens"]:
                for theme, scheme in THEMES:
                    name = "%s_%s.png" % (file_slug(screen), theme)
                    shoot(profile, port, screen, scheme, 1280, folder / name)
                    images.append((screen, theme, name))
            for screen in scene["phone"]:
                name = "%s_light_phone.png" % file_slug(screen)
                shoot(profile, port, screen, 1, 500, folder / name)
                images.append((screen, "light・スマートフォン幅", name))
            print("撮影：%s（%d枚）" % (scene["folder"], len(images)))

            lines.append("| [%s](#%s) | `%s` | %d |" % (scene["title"], scene["folder"], scene["folder"], len(images)))
            section = ['<a id="%s"></a>' % scene["folder"], "", "## " + scene["title"], "", scene["note"], ""]
            for screen, theme, name in images:
                section += ["### %s（%s）" % (SCREEN_NAMES[screen], theme), "", "![%s %s](app-frontend/%s/%s)" % (SCREEN_NAMES[screen], theme, scene["folder"], name), ""]
            sections.append("\n".join(section))
    finally:
        for server in servers:
            server.terminate()

    (OUT.parent / "README.md").write_text("\n".join(lines) + "\n\n" + "\n\n".join(sections) + "\n", encoding="utf-8")
    print("一覧：" + str(OUT.parent / "README.md"))


if __name__ == "__main__":
    main()
