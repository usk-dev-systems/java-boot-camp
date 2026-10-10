# 02 API のエラーを調べる（12/14 午後〜12/15）

## このテーマの目標

- API のエラー（400・403・404・409・500）を、ステータスコードとログから調べられる
- Debugger の便利な機能（式の評価、条件付きブレークポイント）を使える
- テストの失敗を、障害の手がかりとして使える

対象の障害：01・02・03・04・10・12（推奨）・13（発展）

---

## 1. まず、正確に再現する

報告の文章は、利用者の言葉で書かれています。**curl で再現して、ステータスコードとレスポンスを自分の目で確かめる** ところから始めます。

```powershell
curl.exe -i -c $jar -b $jar -H "X-XSRF-TOKEN: $token" -H "Content-Type: application/json" -X POST --data-binary "@notes/ch09/request.json" http://localhost:8080/api/departments
```

再現できたら、報告の「期待する動き」と、実際の動きの **違い** を1行で書きます。

```
期待：400・「部署名を入力してください」　実際：201・名前のない部署ができた
```

> 画面でしか再現できないときは、開発者ツールの Network タブで、送ったリクエストとレスポンスを確かめます（Ch4）。

## 2. 500 のとき：ログとスタックトレース

500 は、アプリの中で **想定外の例外** が起きたということです。`GlobalExceptionHandler` の `handleUnexpected` が、必ずログに ERROR とスタックトレースを出しています。

1. IntelliJ の実行結果の画面で、`ERROR` の行を探す（画面の右上の 🔍 で検索できる）
2. その下のスタックトレースの1行目で、**例外の種類とメッセージ** を読む
3. `at com.example.shinsei…` の一番上の行をクリックして、コードを開く
4. `Caused by:` があれば、一番下のものまで読む

### よく出る例外

| 例外 | 意味 | よくある原因 |
|---|---|---|
| `NullPointerException: Cannot invoke "…" because "xxx" is null` | null の変数のメソッドを呼んだ | 「見つからなかった」ときの扱いを忘れている（Ch2 の Optional） |
| `SQLIntegrityConstraintViolationException: Column 'name' cannot be null` | DB の NOT NULL の列に null を入れようとした | 入力チェックが働いていない |
| `SQLIntegrityConstraintViolationException: Cannot delete or update a parent row` | 参照されている行を消そうとした | 削除の前の確認がない（Ch6） |
| `SQLIntegrityConstraintViolationException: Duplicate entry 'D01' for key …` | UNIQUE の列に、同じ値を入れようとした | 重複の確認がない |
| `IllegalArgumentException` | メソッドに、受け付けない値を渡した | メッセージを読む |

## 3. 400 のとき：入力チェックと、受け取り方

400 は、**リクエストの内容がおかしい** と、アプリが判断したということです。

| レスポンス | 意味 | 調べるところ |
|---|---|---|
| `fieldErrors` がある | 入力チェック（Form のアノテーション）に違反した | 送った値は正しいか。**Form に値が正しく入っているか**（Debugger） |
| `fieldErrors` が空・`リクエストの形式が正しくありません` | JSON を Java のオブジェクトに変換できなかった | ログの DEBUG の行（`リクエストを読み取れませんでした: …`） |

### 「正しく送っているのに、入力チェックに違反する」とき

送った JSON は正しいのに、`〇〇を入力してください` と出るなら、**Controller が受け取った Form の中身が空** になっている可能性があります。

Debugger で確かめます。

1. Controller のメソッドの最初の行に、ブレークポイントを置く。ただし、入力チェックに違反すると、メソッドは呼ばれません（Ch5 の 05）。その場合は、`GlobalExceptionHandler` の `handleValidation` に置く
2. Variables で、例外 `e` の中の `bindingResult` → `target`（Form）を開き、各項目の値を見る
3. Controller のメソッドの引数に付いているアノテーションを、正しく動いているメソッドと見比べる

### JSON を変換できないとき

`リクエストの形式が正しくありません` のときは、ログの DEBUG の行に、変換できなかった理由が出ています。

```
DEBUG … c.e.s.exception.GlobalExceptionHandler : リクエストを読み取れませんでした: JSON parse error: Cannot deserialize value of type `java.time.LocalDate` from String "…"
```

「どの型（`LocalDate`）に、どんな文字列（`"…"`）を変換できなかったか」が分かります。その型の項目を持つ Form と、その項目に付いているアノテーションを見ます。

## 4. 404 のとき：URL の見比べ

| レスポンス | 意味 |
|---|---|
| `{"status":404,"error":"Not Found"}` | **その URL を受け持つ Controller のメソッドがない** |
| `{"status":404,"message":"…が見つかりません",…}` | URL は正しい。データがない |

前者なら、次を見比べます。

- 画面（または curl）が送っている URL（開発者ツールの Network の Request URL）
- Controller の `@RequestMapping`（クラス）と `@GetMapping` など（メソッド）を **つなげた** URL

1文字ずつ見比べます（`-` の有無、単数形・複数形）。

## 5. 403 のとき：誰が、何をしたか

| 確かめること | 方法 |
|---|---|
| 誰でログインしているか | `GET /api/me` |
| ほかのロールでは、どうなるか | ADMIN・MANAGER・EMPLOYEE でログインし直して、同じ操作をする。**表を作る** |
| GET と POST で違うか | 同じ URL で、メソッドを変えて試す |
| CSRF ではないか | GET が 403 なら、CSRF ではない（GET は CSRF の対象外） |
| どの決まりに当てはまっているか | SecurityConfig の `authorizeHttpRequests` を **上から順に** 読み、その URL とメソッドが **最初に当てはまる** 行を探す（Ch7 の 03） |

## 6. 409 のとき：業務のルールの確認

409 は、Service が「ルールに違反している」と判断して、`ConflictException` を投げたということです。

1. レスポンスの `message` で、コードの中を検索する（`Ctrl + Shift + F`）。どの `throw` が投げたかが分かる
2. その `if` の条件に、ブレークポイントを置く
3. 条件の中の値を、1つずつ確かめる（下の「式の評価」）

## 7. Debugger の便利な機能

### 式の評価（Evaluate Expression）

止まっている間に、`Alt + F8` を押すと、**好きな式を入力して、その場で結果を見られます**。

```
form.getName()                                   → "人事総務部"
form.getName().length()                          → 5
employeeRepository.existsByDepartmentId(id)      → true（Repository も呼べる。SQL も実行される）
```

`if` の条件が思ったとおりにならないときに、**条件を部分に分けて、1つずつ** 確かめられます。`A && B` なら、`A` と `B` を別々に評価します。

### 条件付きブレークポイント

ブレークポイントの赤い丸を右クリックすると、**Condition** に条件を書けます（例：`id == 1`）。ループの中や、何度も呼ばれるメソッドで、「この場合だけ止めたい」ときに使います。

## 8. テストの失敗も手がかり

障害のブランチで `.\mvnw.cmd test` を実行すると、失敗するテストがあるかもしれません。

- **失敗したテストの名前**（`DepartmentServiceTest.update_duplicate` など）から、どのクラスのどのメソッドがおかしいか、見当が付く
- 失敗のメッセージ（`Status expected:<400> but was:<201>` など）が、症状そのものを表している

ただし、**テストが全部成功しても、不具合がないとは限りません**。テストが確かめていないことは、テストでは見つかりません。

## 9. 障害に取り組む

[incidents.md](incidents.md) の 01・02・03・04・10、余裕があれば 12・13 に取り組みます。

1件ずつ、[01 の 4](01-how-to-investigate.md#4-障害のブランチで作業する) の手順で、ブランチを切り替え、調べ、直し、報告を書いて PR を出します。

> 1件に30分かけても手がかりがなければ、[hints.md](hints.md) を1段だけ開きます。開いた段は、報告の「かかった時間」に書きます。ヒントを使うことは、悪いことではありません。

---

次へ：[03 起動しないアプリを調べる](03-startup-errors.md)
