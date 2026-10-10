# 02 conflict を解消する（11/26 午後）

## このテーマの目標

- conflict が何か、なぜ起きるかを説明できる
- 自分のブランチに develop を取り込み、conflict を解消できる

---

## 1. conflict とは

チームで開発していると、**自分がブランチで作業している間に、ほかの人が同じファイルを変えて、develop にマージする** ことがよくあります。

Git は、別々の場所の変更なら自動でまとめてくれます。しかし、**同じファイルの同じ場所** を2人が別々に変えていると、どちらを残せばよいか Git には決められません。これが **conflict**（衝突）です。

```
develop ──●────────────●──── 講師が DepartmentRepository を変えてマージした
           ╲
            ●──●  あなたのブランチ（DepartmentRepository の同じ場所を変えている）
```

conflict は、エラーでも失敗でもありません。**「ここは人間が決めてください」という Git からの相談** です。

## 2. 講師からの連絡で始める

ch06-01 の PR を出すと、講師が「部署の一覧の並び順をそろえる」変更を develop にマージします。その変更は、あなたも ch06-01 で変えた `DepartmentRepository.java` の同じ場所を変えています。

講師から連絡が来たら、自分の PR の画面を開いてください。下のほうに次のように出ています。

```
This branch has conflicts that must be resolved
Conflicting files
  app/src/main/java/com/example/shinsei/repository/DepartmentRepository.java
```

この状態の PR は、マージできません。

## 3. 解消する（60分）

### 手順1：develop を最新にして、自分のブランチに取り込む

```powershell
git switch develop
git pull
git switch feature/{番号}-department-list-create
git merge develop
```

次のように出ます。

```
Auto-merging app/src/main/java/com/example/shinsei/repository/DepartmentRepository.java
CONFLICT (content): Merge conflict in app/src/main/java/com/example/shinsei/repository/DepartmentRepository.java
Automatic merge failed; fix conflicts and then commit the result.
```

`git status` を見ると、conflict しているファイルが `both modified` と出ます。

### 手順2：conflict の印を読む

`DepartmentRepository.java` を開くと、次のような印が入っています（中身は、あなたが書いたコードによって少し違います）。

```java
public interface DepartmentRepository extends JpaRepository<Department, Long> {

<<<<<<< HEAD
    List<Department> findAllByOrderByCodeAsc();

    boolean existsByCode(String code);
=======
    // 部署の一覧は、どの画面でも部署コードの順に並べる（画面ごとに並び順が変わらないように）
    List<Department> findAllByOrderByCodeAsc();
>>>>>>> develop
}
```

| 印 | 意味 |
|---|---|
| `<<<<<<< HEAD` 〜 `=======` | **自分のブランチ**（今いるブランチ）の内容 |
| `=======` 〜 `>>>>>>> develop` | **取り込もうとしている develop** の内容（講師の変更） |

### 手順3：どう残すかを決める

どちらか一方を消すのではなく、**両方の変更の意図を読んで、正しい形を決めます**。

- 講師の変更：一覧のメソッドを足し、なぜそうするかのコメントを付けた
- 自分の変更：一覧のメソッドと、重複の確認のメソッドを足した

一覧のメソッドは、両方が同じものを足しています。2つ残すと、同じメソッドが2つになってコンパイルエラーになります。重複の確認のメソッドは、自分だけが足したもので、消すと Service が動きません。

この場合の正しい形は、たとえばこうです。

```java
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // 部署の一覧は、どの画面でも部署コードの順に並べる（画面ごとに並び順が変わらないように）
    List<Department> findAllByOrderByCodeAsc();

    boolean existsByCode(String code);
}
```

印（`<<<<<<<`・`=======`・`>>>>>>>`）は、**すべて消します**。

> 自分の一覧のメソッドの名前が、講師のものと違っていた場合（たとえば `findAllByOrderByCode`）は、どちらに合わせるかを考えます。講師の名前に合わせるなら、Service で呼んでいる名前も直す必要があります。

### IntelliJ の画面で解消する

IntelliJ では、conflict を左右に並べて解消できます。

1. 右下の Git の表示、または **Git → Resolve Conflicts…** を開く
2. ファイルを選んで **Merge…** を押す
3. 左が自分（Yours）、右が develop（Theirs）、真ん中が結果。`>>`・`<<` で、残したい変更を真ん中に入れる。真ん中は直接書き換えてもよい
4. **Apply** を押す

### 手順4：確かめてから、コミットする

1. **コンパイルできて、テストが通ることを確かめる**（conflict の解消で、コードを壊していないか）

   ```powershell
   cd app
   .\mvnw.cmd test
   cd ..
   ```

2. アプリを起動して、部署の一覧と登録が動くことを確かめる
3. 解消したファイルを add して、コミットする

   ```powershell
   git add app/src/main/java/com/example/shinsei/repository/DepartmentRepository.java
   git status
   git commit -m "develop を取り込み、DepartmentRepository の conflict を解消"
   git push
   ```

   `git status` で `All conflicts fixed but you are still merging.` と出ていれば、add できています。

4. PR の画面を開き直すと、conflict の表示が消えています。PR のコメントに、**どう解消したか** を書いて、講師に連絡します

## 4. 困ったとき

| 状況 | すること |
|---|---|
| 解消の途中で、わけが分からなくなった | `git merge --abort` で、`git merge develop` の前の状態に戻せる。もう一度、手順1からやり直す |
| 印を消し忘れてコミットした | コンパイルエラーになるので、気づける。印を消して、もう一度コミットする |
| どちらを残すべきか分からない | **推測で決めずに、講師（変更した人）に聞く**。現場でも、変更した本人に確かめるのが一番確実 |

## 5. conflict を減らすには

- 作業を始める前に、develop を pull してからブランチを作る
- 1つのブランチ・1つの PR を小さくして、早くマージしてもらう
- 同じファイルを触る予定がある人と、事前に話しておく

---

課題：[assignments.md](assignments.md) の **ch06-02** は、この 02 の内容そのものです。

次へ：[03 部署の更新・削除](03-department-update-delete.md)
