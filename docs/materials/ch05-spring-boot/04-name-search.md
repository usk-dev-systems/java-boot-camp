# 04 小さな改修：社員の名前検索（11/20）

## このテーマの目標

- Issue を立て、Issue ごとのブランチで作業できる
- 仕様を読んで、Controller・Service・Repository に分けて機能を足せる
- 自分の変更で既存のテストが失敗したとき、理由を説明して直せる
- PR を出して、レビューに対応できる

---

## 1. 今日つくるもの

Ch4 で、社員の一覧の検索欄に名前を入れても、全員が表示されることを確かめました。画面は `GET /api/employees?name=田` を送っているのに、サーバーが `name` を受け取っていないためです。

今日は、この **名前検索**（仕様書の機能番号 F02）を作ります。

### 仕様

| 項目 | 内容 |
|---|---|
| API | `GET /api/employees?name={検索する文字}` |
| 検索の仕方 | 氏名に、その文字を **含む** 社員（部分一致）。例：`田` → 山田・田中・吉田… |
| 並び順 | 社員番号の昇順（今と同じ） |
| `name` がないとき、空のとき | 全員（今と同じ） |
| 前後の空白 | 取り除いてから検索する（` 山田 ` は `山田` で検索） |
| 該当者がいないとき | 空の配列 `[]`（200） |
| 戻り値の形 | 今と同じ社員の配列（`List<EmployeeResponse>`） |

## 2. Issue を立てる（10分）

1. GitHub の自分のリポジトリの **Issues** タブ → **New issue**
2. 次のとおり書いて、**Create**

   | 欄 | 書くこと |
   |---|---|
   | タイトル | `社員の名前検索（F02）` |
   | 本文 | 下のとおり |

   ```markdown
   ## やること
   社員の一覧の API で、氏名の部分一致で絞り込めるようにする。

   ## 完了の条件
   - [ ] `GET /api/employees?name=田` で、氏名に「田」を含む社員だけが返る
   - [ ] `name` がない・空のときは、全員が返る
   - [ ] 前後の空白を取り除いて検索する
   - [ ] 画面の検索欄から検索できる
   - [ ] `.\mvnw.cmd test` がすべて成功する
   ```

3. 作られた Issue のタイトルの横に、番号（`#12` など）が出ます。**この番号をブランチ名に使います**

## 3. ブランチを切る

```powershell
cd C:\dev\java-bootcamp-learner
git switch develop
git pull
git switch -c feature/12-employee-name-search
```

`12` の部分は、自分の Issue の番号に置き換えます。

## 4. どこを変えるかを考える（20分）

コードを書く前に、**どのクラスの、どこを変えるか** を考えます。02 の3つの層を思い出してください。

| 層 | 今 | 変えること |
|---|---|---|
| Controller | `list()` は引数なし | クエリの `name` を受け取って、Service に渡す |
| Service | `findAll()` は全員を返す | 受け取った `name` で、Repository に検索させる |
| Repository | `findAllByOrderByEmployeeCodeAsc()` | 氏名の部分一致で探すメソッドを足す |

> 自分で考えてから、[hints.md](hints.md#ch05-03) を見てください。

### 新しく使うもの：@RequestParam

クエリ（URL の `?` の後ろ）の値は、`@RequestParam` で受け取ります。

```java
@GetMapping
public List<EmployeeResponse> list(@RequestParam String name) {   // ?name=田 の「田」が入る
    ...
}
```

| 書き方 | `?name=` を付けずに呼ばれたとき |
|---|---|
| `@RequestParam String name` | **400**（必須のパラメーターがない） |
| `@RequestParam(required = false) String name` | `name` が `null` になる |
| `@RequestParam(defaultValue = "") String name` | `name` が `""`（空文字）になる |

仕様（`name` がないときは全員）に合う書き方を選んでください。

### 新しく使うもの：部分一致のメソッド名

03 の表にあった `Containing` を使います。

```java
List<Employee> findByNameContaining(String name);   // WHERE name LIKE '%…%'
```

これに、今と同じ「社員番号の昇順」と「部署を一緒に取ってくる（`@EntityGraph`）」を組み合わせます。メソッド名の付け方は、03 の表を見ながら考えてください。

> `Containing` に空文字 `""` を渡すと、`LIKE '%%'` になり、全員が当てはまります。

## 5. 作る（120分）

1. Repository → Service → Controller の順に変える
2. アプリを起動して、ブラウザと curl で確かめる

   ```powershell
   curl.exe "http://localhost:8080/api/employees?name=%E7%94%B0"
   ```

   （`%E7%94%B0` は「田」を URL に入れるために変換したもの。ブラウザのアドレス欄なら、`?name=田` とそのまま書けます）

3. 画面（`employees.html`）の検索欄で「田」「山田」「存在しない名前」を検索し、結果を確かめる
4. **アプリを止めて**、テストを実行する

   ```powershell
   cd app
   .\mvnw.cmd test
   ```

## 6. テストが失敗したら（30分）

Service の `findAll` に引数を足すと、`.\mvnw.cmd test` は次のエラーで止まります。

```
[ERROR] COMPILATION ERROR :
[ERROR] /…/EmployeeControllerTest.java:[51,29] method findAll in class com.example.shinsei.service.EmployeeService cannot be applied to given types;
  required: java.lang.String
  found:    no arguments
```

**自分の変更が、既存のテストを壊した** という意味です。現場でもよく起きます。

`src/test/java/com/example/shinsei/controller/EmployeeControllerTest.java` を開き、51行目の近くを見てください。

```java
@Test
@DisplayName("GET /api/employees：社員の一覧を JSON の配列で返す")
void list() throws Exception {
    // 準備
    when(employeeService.findAll()).thenReturn(List.of(yamada()));   // ← ここ

    // 実行と確認
    mockMvc.perform(get("/api/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].employeeCode").value("E001"))
            .andExpect(jsonPath("$[0].departmentName").value("人事部"));
}
```

テストの詳しい書き方は Ch8 で学びます。今は、次のように読めれば十分です。

| 行 | 意味 |
|---|---|
| `when(employeeService.findAll()).thenReturn(List.of(yamada()))` | 「Service の `findAll()` が呼ばれたら、山田さん1人のリストを返す」と決めておく（Service は本物ではなく、偽物（Mock）） |
| `mockMvc.perform(get("/api/employees"))` | `GET /api/employees` を送ったつもりになる |
| `.andExpect(...)` | 結果が 200 で、1人目が E001・人事部であることを確かめる |

**仕様が変わった（`name` を受け取るようになった）ので、テストも仕様に合わせて直します。** 次の2か所を変えてください。

1. `when(employeeService.findAll())` を、新しい `findAll` の形に合わせる。名前「山」で検索したことにする
2. `get("/api/employees")` に、`.param("name", "山")` を付けて、「`?name=山` を送ったつもり」にする

`@DisplayName` の説明も、内容に合わせて直しておきましょう。直したら、もう一度 `.\mvnw.cmd test` を実行し、`BUILD SUCCESS` になることを確かめます。

> ⚠️ テストが失敗したからといって、**テストを消したり、`@Test` を外したりしない** でください。テストは「このアプリはこう動くはず」という約束です。約束が変わったなら書き直し、変わっていないなら、壊したのは自分のコードのほうです。

## 7. PR を出す（30分）

1. コミットして push する

   ```powershell
   git add .
   git status
   git commit -m "社員の一覧に名前検索を追加"
   git push -u origin feature/12-employee-name-search
   ```

   > `-u origin ブランチ名` は、新しいブランチを初めて push するときに付けます。push すると、GitHub の画面に「Compare & pull request」の黄色い帯が出るので、そこから PR を作ってもかまいません。

2. GitHub で PR を作る（base：`develop`、compare：自分のブランチ）
3. 説明欄を書く。最後の行に **`Closes #12`**（自分の Issue の番号）と書くと、PR がマージされたときに Issue が自動で閉じます

   ```markdown
   ## 何をしたか
   - 社員の一覧の API で、`name` のクエリを受け取り、氏名の部分一致で絞り込むようにした
   - EmployeeControllerTest の list を、名前で検索する形に直した

   ## なぜそうしたか
   - （どのクラスに何を書いたか、その理由。例：`@RequestParam` の書き方を選んだ理由）

   ## どう確認したか
   - 画面で「田」を検索して6人が表示された。存在しない名前では「該当する社員はいません」になった
   - curl で `?name=` なし・空・前後に空白、を確かめた
   - `.\mvnw.cmd test` が成功した（Tests run: 13, Failures: 0）

   Closes #12
   ```

4. 講師に「PR を出しました」と連絡する

レビューのコメントが付いたら、01 の 3 と同じように、追加のコミットで対応します。

---

課題：[assignments.md](assignments.md) の **ch05-03** は、この 04 の内容そのものです。

次へ：[05 入力チェック・例外処理・ログ](05-validation-exception-log.md)
