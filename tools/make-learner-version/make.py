"""完成版（app-complete）から、学習者に配付する版を作る。

段階（仕様書 06 §8）:
- S5：Ch5 の開始時点のアプリ一式。社員の機能だけが完成していて、部署の Entity と Repository がある
- S7：Ch7 で追加する分だけ（認証の部品と pom.xml）。学習者が書いたコードを上書きしないよう、追加分だけを出す
- CH8：Ch8 を終えた時点の標準の状態（S5 に Ch5〜Ch8 の模範解答と S7 を重ねたもの）。Ch9 の不具合シナリオの土台

使い方（リポジトリの一番上で）:
    python3 tools/make-learner-version/make.py
出力：dist/learner-app/S5/（そのまま学習者のリポジトリの app/ になる）、dist/learner-app/S7-delta/、dist/learner-app/CH8/

作り方の方針：完成版をコピーし、まだ学習者が作っていない機能のファイルを取り除き、
一部だけ学習者が作る機能のファイルは overrides/ の「学習者版の中身」で差し替える。
TODO のコメントは残さない（全体設計 §18.1）。
"""

import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
COMPLETE = ROOT / "app-complete"
HERE = Path(__file__).resolve().parent
OUT = ROOT / "dist/learner-app"
JAVA = "src/main/java/com/example/shinsei/"
TEST = "src/test/java/com/example/shinsei/"

# コピーしないもの（ビルドの成果物、講師用の説明、各自のパスワード）
IGNORE = shutil.ignore_patterns("target", "README.md", "application-local.yml")

S5_REMOVE = [
    # 認証（Ch7）
    JAVA + "config/SecurityConfig.java",
    JAVA + "security",
    JAVA + "controller/AuthController.java",
    # 部署（Ch6。Entity と Repository は残す）
    JAVA + "controller/DepartmentController.java",
    JAVA + "service/DepartmentService.java",
    JAVA + "dto/DepartmentForm.java",
    JAVA + "dto/DepartmentResponse.java",
    # 申請種別（Ch6）
    JAVA + "controller/RequestTypeController.java",
    JAVA + "service/RequestTypeService.java",
    JAVA + "repository/RequestTypeRepository.java",
    JAVA + "entity/RequestType.java",
    JAVA + "dto/RequestTypeForm.java",
    JAVA + "dto/RequestTypeResponse.java",
    # 申請・承認履歴・経費集計（Ch10）
    JAVA + "controller/ApprovalRequestController.java",
    JAVA + "controller/ReportController.java",
    JAVA + "controller/Paging.java",
    JAVA + "service/ApprovalRequestService.java",
    JAVA + "service/ReportService.java",
    JAVA + "repository/ApprovalRequestRepository.java",
    JAVA + "repository/ApprovalHistoryRepository.java",
    JAVA + "entity/ApprovalRequest.java",
    JAVA + "entity/ApprovalHistory.java",
    JAVA + "entity/RequestStatus.java",
    JAVA + "entity/HistoryAction.java",
    JAVA + "dto/ApprovalRequestForm.java",
    JAVA + "dto/DecisionForm.java",
    JAVA + "dto/ApprovalRequestResponse.java",
    JAVA + "dto/ApprovalHistoryResponse.java",
    JAVA + "dto/MonthlyExpenseResponse.java",
    # テスト（社員のテストだけを、お手本として残す）
    TEST + "config",
    TEST + "controller/DepartmentControllerTest.java",
    TEST + "controller/ApprovalRequestControllerTest.java",
    TEST + "service/DepartmentServiceTest.java",
    TEST + "service/RequestTypeServiceTest.java",
    TEST + "service/ApprovalRequestServiceTest.java",
]

# Ch7 の配付 PR で追加するもの。学習者が SecurityConfig・AuthController・403 の扱いを自分で書く前提で、読む部品だけを渡す
S7_ADD = [
    "pom.xml",
    JAVA + "security/LoginUser.java",
    JAVA + "security/LoginUserDetailsService.java",
    JAVA + "security/JsonAuthenticationHandlers.java",
]


def remove(base: Path, relative: str) -> None:
    target = base / relative
    if target.is_dir():
        shutil.rmtree(target)
    elif target.exists():
        target.unlink()
    else:
        raise FileNotFoundError("取り除く対象が見つかりません（完成版の構成が変わった可能性）: " + relative)


def overlay(source: Path, base: Path) -> None:
    for file in source.rglob("*"):
        if file.is_file():
            destination = base / file.relative_to(source)
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(file, destination)


def make_s5() -> Path:
    out = OUT / "S5"
    shutil.copytree(COMPLETE, out, ignore=IGNORE)
    for relative in S5_REMOVE:
        remove(out, relative)
    overlay(HERE / "overrides/S5", out)
    # テーブルと初期データは、Ch3 で使ったものと同じ（内線番号のカラムは Ch6 の F07 で学習者が足す）
    for name in ("schema.sql", "data.sql"):
        shutil.copy2(ROOT / "learner-template/practice/sql" / name, out / "src/main/resources" / name)
    shutil.copy2(HERE / "learner-files/README.md", out / "README.md")
    return out


def make_s7_delta() -> Path:
    out = OUT / "S7-delta"
    for relative in S7_ADD:
        destination = out / relative
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(COMPLETE / relative, destination)
    return out


def make_ch8_reference() -> Path:
    # Ch9 の不具合は、学習者ごとに違うコードではなく、全員に同じ「同僚が書いたコード」で調べさせるため、模範解答を重ねて作る
    out = OUT / "CH8"
    shutil.copytree(OUT / "S5", out)
    for layer in (ROOT / "answers/ch05/app", ROOT / "answers/ch06/app", OUT / "S7-delta",
                  ROOT / "answers/ch07/app", ROOT / "answers/ch08/app"):
        overlay(layer, out)
    return out


def main() -> None:
    if OUT.exists():
        shutil.rmtree(OUT)
    OUT.mkdir(parents=True)
    for path in (make_s5(), make_s7_delta(), make_ch8_reference()):
        files = sorted(p.relative_to(path).as_posix() for p in path.rglob("*") if p.is_file())
        print("作成：%s（%d ファイル）" % (path.relative_to(ROOT), len(files)))


if __name__ == "__main__":
    main()
