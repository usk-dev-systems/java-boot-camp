"""学習者用リポジトリ（GitHub 上は java-bootcamp-＜氏名＞。講師の PC の clone のフォルダ名は java-bootcamp-learner）に、教材を届ける準備をする。

手順書：docs/instructor/delivery-guide.md

このスクリプトがするのは、講師の PC にある「学習者用リポジトリの clone」の中で、
配付用のブランチを作り、教材をコピーしてコミットするところまで。
GitHub への push と Pull Request の作成は、外部への送信なので、内容を確かめてから講師が自分で行う
（実行するコマンドは最後に表示する）。

使い方（このリポジトリの一番上で）:
    python3 tools/delivery/deliver.py init  <学習者用リポジトリの clone のパス>   # 初回（10/14）
    python3 tools/delivery/deliver.py ch02  <学習者用リポジトリの clone のパス>   # 2回目以降（章ごと）
    python3 tools/delivery/deliver.py list                                       # 章ごとの配付物の一覧
    python3 tools/delivery/deliver.py bugs  <学習者用リポジトリの clone のパス> 01 02 …  # Ch9 の不具合のブランチ
    python3 tools/delivery/deliver.py issues <学習者用リポジトリの clone のパス>         # Ch10 の Issue の本文と登録コマンド
"""

import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]

# 初回（10/14）に入れるもの。学習者が最初の2日で使う Ch0・共通ルール・Ch1 の教材も一緒に入れる
INIT = [
    ("learner-template", "."),
    ("docs/materials/ch00-git-setup", "docs/ch00-git-setup"),
    ("docs/materials/rules", "docs/rules"),
    ("docs/materials/ch01-java-basics", "docs/ch01-java-basics"),
]

# 章ごとに届けるもの：(講師用リポジトリの場所, 学習者用リポジトリの場所)
# 練習用プロジェクトのテスト（Ch1・Ch2）と SQL（Ch3）は、初回の雛形にすでに入っている
CHAPTERS = {
    "ch02": {"title": "Ch2 Java オブジェクト指向", "start": "10/26", "files": [
        ("docs/materials/ch02-java-oop", "docs/ch02-java-oop")]},
    "ch03": {"title": "Ch3 SQL / Database", "start": "11/9", "files": [
        ("docs/materials/ch03-sql", "docs/ch03-sql")]},
    # Ch4 で「HTTP を観察する相手」としてアプリを起動するため、学習者版のアプリ（S5）は Ch4 で届ける
    "ch04": {"title": "Ch4 Web / HTTP / REST", "start": "11/16", "needs_learner_app": True, "files": [
        ("docs/materials/ch04-http", "docs/ch04-http"),
        ("dist/learner-app/S5", "app")]},
    # 共通ルールは初回にも届けているが、Ch5 で Git の流れが変わるため、最新の内容を届け直す
    "ch05": {"title": "Ch5 Spring Boot 基礎", "start": "11/17", "files": [
        ("docs/materials/ch05-spring-boot", "docs/ch05-spring-boot"),
        ("docs/materials/rules", "docs/rules"),
        ("docs/materials/appendix", "docs/appendix")]},
    "ch06": {"title": "Ch6 Spring Boot CRUD", "start": "11/26", "files": [
        ("docs/materials/ch06-crud", "docs/ch06-crud")]},
    # conflict の演習（Ch6 の 02）。学習者が ch06-01 の PR を出した後、マージする前に届ける。
    # 学習者が同じファイルの同じ場所を変えているので、学習者の PR に conflict が起きる
    "ch06-conflict": {"title": "Ch6 部署の一覧の並び順", "start": "11/26", "files": [
        ("tools/delivery/ch06-conflict/DepartmentRepository.java",
         "app/src/main/java/com/example/shinsei/repository/DepartmentRepository.java")]},
    "ch07": {"title": "Ch7 Spring Security", "start": "12/3", "needs_learner_app": True, "files": [
        ("docs/materials/ch07-security", "docs/ch07-security"),
        ("docs/materials/appendix", "docs/appendix"),
        ("dist/learner-app/S7-delta", "app")]},
    "ch08": {"title": "Ch8 JUnit / Mockito", "start": "12/7", "files": [
        ("docs/materials/ch08-testing", "docs/ch08-testing")]},
    "ch09": {"title": "Ch9 デバッグ・障害調査", "start": "12/14", "files": [
        ("docs/materials/ch09-debugging", "docs/ch09-debugging")]},
    "ch10": {"title": "Ch10 統合演習", "start": "12/17", "files": [
        ("docs/materials/ch10-integration", "docs/ch10-integration")]},
}

# 学習者に絶対に届けてはいけないもの（コピー元にこれらが含まれていたら止める）
FORBIDDEN = ["answers", "docs/instructor", "docs/plan", "app-complete", "bugs", "application-local.yml"]


def is_forbidden(source: str) -> bool:
    # "docs/instructor" のような2階層の名前も見つけられるよう、パスの区切りごと比べる
    path = "/" + Path(source).as_posix().strip("/") + "/"
    return any("/" + name + "/" in path for name in FORBIDDEN)


def git(repo: Path, *args: str, check: bool = True) -> str:
    result = subprocess.run(["git", "-C", str(repo), *args], capture_output=True, text=True)
    if check and result.returncode != 0:
        sys.exit("git %s に失敗しました：\n%s" % (" ".join(args), result.stderr.strip()))
    return result.stdout.strip()


def check_learner_repo(repo: Path) -> None:
    if not (repo / ".git").exists():
        sys.exit("学習者用リポジトリの clone が見つかりません：%s" % repo)
    if git(repo, "status", "--porcelain"):
        sys.exit("学習者用リポジトリの clone に、コミットしていない変更があります。片付けてから実行してください。")
    # 名前かメールアドレスがないと、コピーした後のコミットで止まり、中途半端な状態が残るため、先に確かめる
    name = git(repo, "config", "user.name", check=False)
    email = git(repo, "config", "user.email", check=False)
    if not name or not email:
        sys.exit("この clone の Git の名前とメールアドレスを設定してから実行してください：\n"
                 "  git -C %s config user.name \"<講師の名前>\"\n"
                 "  git -C %s config user.email <番号+ユーザー名@users.noreply.github.com>" % (repo, repo))
    if not email.endswith("@users.noreply.github.com"):
        print("注意：この clone の Git のメールアドレス（%s）は noreply ではありません。履歴に残り、学習者に見えます。" % email)


def copy(pairs, repo: Path) -> list:
    copied = []
    for source, destination in pairs:
        src = ROOT / source
        if not src.exists():
            sys.exit("配付するものがまだありません（未作成）：%s" % source)
        if is_forbidden(source) or any(src.rglob("application-local.yml")):
            sys.exit("学習者に届けてはいけないものが含まれています：%s" % source)
        dst = repo / destination
        if src.is_dir():
            shutil.copytree(src, dst, dirs_exist_ok=True, ignore=shutil.ignore_patterns("target", ".git"))
        else:
            dst.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, dst)
        copied.append("%s → %s" % (source, destination))
    return copied


def deliver_init(repo: Path) -> None:
    check_learner_repo(repo)
    if git(repo, "rev-parse", "--verify", "HEAD", check=False):
        sys.exit("学習者用リポジトリにすでにコミットがあります。初回の配付は、空のリポジトリにだけ行います。")
    copied = copy(INIT, repo)
    git(repo, "switch", "-c", "develop")
    git(repo, "add", "-A")
    git(repo, "commit", "-q", "-m", "chore: 学習用リポジトリの初期内容を配付")
    git(repo, "branch", "main")
    print("\n".join("  コピー：" + line for line in copied))
    print("""
準備ができました。内容を確かめてから、次のコマンドで送ってください（develop を先に送ると、既定のブランチが develop になります）：

  cd %s
  git push -u origin develop
  git push -u origin main
""" % repo)


def deliver_chapter(chapter: str, repo: Path) -> None:
    spec = CHAPTERS.get(chapter)
    if spec is None:
        sys.exit("知らない章です：%s（list で一覧を確認できます）" % chapter)
    check_learner_repo(repo)
    if spec.get("needs_learner_app"):
        subprocess.run([sys.executable, str(ROOT / "tools/make-learner-version/make.py")], check=True)
    # ブランチを作る前に、届けるものがそろっているかを確かめる（途中で止まって、空のブランチが残らないように）
    missing = [source for source, _ in spec["files"] if not (ROOT / source).exists()]
    if missing:
        sys.exit("配付するものがまだありません（未作成）：" + "、".join(missing))
    branch = "delivery/" + chapter
    git(repo, "fetch", "-q", "origin")
    git(repo, "switch", "-q", "-c", branch, "origin/develop")
    copied = copy(spec["files"], repo)
    git(repo, "add", "-A")
    if not git(repo, "diff", "--cached", "--name-only"):
        sys.exit("届ける変更がありません（すでに配付済みかもしれません）。")
    git(repo, "commit", "-q", "-m", "docs: 教材 %s を配付" % spec["title"])
    changed = git(repo, "diff", "--stat", "origin/develop..HEAD").splitlines()
    body = write_pr_body(chapter, spec)
    print("\n".join("  コピー：" + line for line in copied))
    print("  変更：" + (changed[-1] if changed else ""))
    print("  PR の本文：" + str(body))
    print("""
準備ができました。差分を確かめてから（git -C %s diff origin/develop..HEAD）、次のコマンドで送ってください：

  cd %s
  git push -u origin %s
  gh pr create --base develop --head %s --title "%s" --body-file %s

（GitHub の画面で PR を作る場合は、上の「PR の本文」のファイルの中身を、説明欄に貼り付けます）
PR を自分でマージしたら、学習者に連絡します（開始日：%s）。
""" % (repo, repo, branch, branch, pr_title(chapter, spec), body, spec["start"]))


# Ch2〜Ch4 は、Chapter ごとに1本の作業用のブランチを学習者が作る（Ch5 からは Issue ごと）
CHAPTER_BRANCHES = {"ch02": "ch02-java-oop", "ch03": "ch03-sql", "ch04": "ch04-http"}


def pr_title(chapter: str, spec: dict) -> str:
    if chapter == "ch06-conflict":
        return "部署の一覧の並び順をそろえる"
    return "教材 %s 配付" % spec["title"]


def write_pr_body(chapter: str, spec: dict) -> Path:
    """配付の PR の説明欄を dist/pr-body/<章>.md に書き出す（dist/ は Git に記録しない）。"""
    if chapter == "ch06-conflict":
        # conflict の演習。学習者には「同僚の変更」として見せるので、配付の言葉を使わない
        text = ("## 変更の内容\n"
                "- 部署の一覧を、どの画面でも部署コードの順に並べるため、DepartmentRepository に一覧のメソッドを追加します。\n")
    else:
        if chapter in CHAPTER_BRANCHES:
            steps = ("1. `git switch develop`\n2. `git pull`\n3. `git switch -c %s`\n\n"
                     "詳しくは docs/rules/git-workflow.md の「作業用のブランチ」を見てください。\n" % CHAPTER_BRANCHES[chapter])
        else:
            steps = ("1. `git switch develop`\n2. `git pull`\n"
                     "3. 教材の README（docs/ の、この Chapter のフォルダ）の「Git」の手順で進める\n\n"
                     "詳しくは docs/rules/git-workflow.md の「Ch5 からのルール」を見てください。\n")
        text = "## 配付する教材\n- %s（%s 開始）\n\n## 受け取り方\n%s" % (spec["title"], spec["start"], steps)
    out = ROOT / "dist/pr-body" / (chapter + ".md")
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(text, encoding="utf-8")
    return out


def deliver_bugs(repo: Path, numbers: list) -> None:
    """Ch9 の不具合のブランチ（bugs/NN）を作る。

    Ch8 を終えた時点の標準の版（模範解答を重ねたもの）に、bugs/NN-*/bug.patch を当てたものを、app/ として入れる。
    学習者ごとにコードが違っても、全員が同じ「同僚が書いたコード」で調べられるようにするため、app/ は丸ごと入れ替える。
    ブランチ名には番号だけを付ける（原因が分かる名前にしない）。develop には絶対にマージしない（学習者のコードが消えるため）。
    """
    check_learner_repo(repo)
    subprocess.run([sys.executable, str(ROOT / "tools/make-learner-version/make.py")], check=True)
    base = ROOT / "dist/learner-app/CH8"
    targets = []
    for number in numbers:
        found = sorted((ROOT / "bugs").glob(number + "-*"))
        if len(found) != 1:
            sys.exit("不具合が見つかりません：%s（bugs/ のフォルダ名の先頭の番号を指定する）" % number)
        targets.append((number, found[0]))
    git(repo, "fetch", "-q", "origin")
    created = []
    for number, folder in targets:
        branch = "bugs/" + number
        if git(repo, "branch", "--list", branch) or git(repo, "ls-remote", "--heads", "origin", branch):
            sys.exit("ブランチ %s はすでにあります。配付済みでないか確かめてください。" % branch)
        git(repo, "switch", "-q", "-c", branch, "origin/develop")
        git(repo, "rm", "-r", "-q", "app")
        shutil.copytree(base, repo / "app")
        git(repo, "apply", "--directory=app", str(folder / "bug.patch"))
        git(repo, "add", "-A", "app")
        git(repo, "commit", "-q", "-m", "Ch9 障害調査 %s の環境" % number)
        git(repo, "switch", "-q", "develop")
        created.append(branch)
    print("作成：" + "、".join(created))
    print("""
準備ができました。次のコマンドで送ってください（develop にはマージしません）：

  cd %s
  git push -u origin %s
""" % (repo, " ".join(created)))


def prepare_issues(repo: Path) -> None:
    """Ch10 の Issue の本文を dist/ch10-issues/ に作り、GitHub に登録するコマンドを表示する（登録は講師が行う）。

    Issue の本文のリンク（../spec.md など）は、GitHub の Issue の画面では相対のままだと開けないので、
    学習者のリポジトリの develop の、配付先（docs/ch10-integration/）を指す URL に書き換える。
    """
    url = git(repo, "remote", "get-url", "origin")
    match = re.search(r"github\.com[:/]([^/]+)/([^/]+?)(?:\.git)?$", url)
    if not match:
        sys.exit("origin が GitHub のリポジトリではありません：%s" % url)
    owner, name = match.groups()
    base = "https://github.com/%s/%s/blob/develop/docs/ch10-integration/" % (owner, name)
    source = ROOT / "docs/materials/ch10-integration/issues"
    out = ROOT / "dist/ch10-issues"
    out.mkdir(parents=True, exist_ok=True)
    commands = []
    for file in sorted(source.glob("[0-9][0-9]-*.md")):
        lines = file.read_text(encoding="utf-8").splitlines()
        title = lines[0].lstrip("# ").strip()
        body = "\n".join(lines[1:]).strip() + "\n"
        body = re.sub(r"\]\(\.\./([^)]+)\)", lambda m: "](" + base + m.group(1) + ")", body)
        body = re.sub(r"\]\((?!https?://)([^)]+\.md[^)]*)\)", lambda m: "](" + base + "issues/" + m.group(1) + ")", body)
        (out / file.name).write_text(body, encoding="utf-8")
        commands.append('gh issue create --repo %s/%s --title "%s" --body-file %s' % (owner, name, title, out / file.name))
    print("本文を作りました：%s（%d 件）" % (out, len(commands)))
    print("\n内容を確かめてから、上から順に実行してください（番号の順に登録すると、教材の #1〜#11 と同じ順になります）：\n")
    print("\n".join("  " + c for c in commands))


def show_list() -> None:
    print("初回（10/14）：")
    for source, destination in INIT:
        print("  %-45s → %s" % (source, destination))
    for chapter, spec in CHAPTERS.items():
        ready = all((ROOT / source).exists() or source.startswith("dist/") for source, _ in spec["files"])
        print("%s（%s 開始）%s：" % (spec["title"], spec["start"], "" if ready else "　※教材が未作成"))
        for source, destination in spec["files"]:
            print("  %-45s → %s" % (source, destination))


def main() -> None:
    if len(sys.argv) == 2 and sys.argv[1] == "list":
        show_list()
    elif len(sys.argv) >= 4 and sys.argv[1] == "bugs":
        deliver_bugs(Path(sys.argv[2]).resolve(), sys.argv[3:])
    elif len(sys.argv) == 3 and sys.argv[1] == "issues":
        prepare_issues(Path(sys.argv[2]).resolve())
    elif len(sys.argv) == 3 and sys.argv[1] == "init":
        deliver_init(Path(sys.argv[2]).resolve())
    elif len(sys.argv) == 3:
        deliver_chapter(sys.argv[1], Path(sys.argv[2]).resolve())
    else:
        sys.exit(__doc__)


if __name__ == "__main__":
    main()
