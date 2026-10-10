# 付録C：PUT・PATCH と REST の流儀

想定時間：1.5時間（Ch6 の後に読む）

このアプリでは、更新を `POST /api/departments/{id}/update` で行うと決めました（Ch4 の 03）。一方、世の中の多くの API は、更新に **PUT** や **PATCH** を使います。この付録では、一般的な REST の流儀を紹介します。現場の API を読んだり、作ったりするときの参考にしてください。

---

## 1. メソッドの使い分け

| メソッド | 意味 | 例 | 成功したとき |
|---|---|---|---|
| GET | 取り出す | `GET /api/departments/5` | 200 |
| POST | 新しく作る | `POST /api/departments` | 201 |
| **PUT** | **丸ごと置き換える** | `PUT /api/departments/5` | 200（または 204） |
| **PATCH** | **一部だけ変える** | `PATCH /api/departments/5` | 200（または 204） |
| DELETE | 消す | `DELETE /api/departments/5` | 204 |

### PUT と PATCH の違い

部署 5 が `{ "code": "D05", "name": "総務部", "extension": "5001" }` のとき：

| リクエスト | 結果 |
|---|---|
| `PUT /api/departments/5`：`{ "code": "D05", "name": "総務課" }` | `{ "code": "D05", "name": "総務課", "extension": null }`。**送らなかった項目は、空になる**（丸ごと置き換え） |
| `PATCH /api/departments/5`：`{ "name": "総務課" }` | `{ "code": "D05", "name": "総務課", "extension": "5001" }`。**送った項目だけが変わる** |

このアプリの `POST /{id}/update` は、全項目を送って全項目を書き換えるので、**PUT と同じ意味** です。

## 2. Spring での書き方

```java
@PutMapping("/{id}")
public DepartmentResponse update(@PathVariable Long id, @Valid @RequestBody DepartmentForm form) {
    return departmentService.update(id, form);
}
```

`@PostMapping("/{id}/update")` を `@PutMapping("/{id}")` に変えるだけです。Service は同じです。

### PATCH は少し難しい

PATCH では、「送られてこなかった項目」と「`null` を送られた項目（＝消したい）」を区別する必要があります。ふつうの Form（`String extension`）では、どちらも `null` になり、区別できません。

よく使われる方法：

| 方法 | 内容 |
|---|---|
| 項目ごとに `Optional` や専用の型で受け取る | 「送られなかった」と「null」を区別できる型を使う |
| `Map<String, Object>` で受け取る | 送られてきた項目の名前が、そのまま分かる |
| JSON Patch（RFC 6902）・JSON Merge Patch（RFC 7396） | 変更の内容を、決まった形の JSON で送る |

> 入力チェック（`@Valid`）も、「送られてきた項目だけ」確かめる必要があり、工夫が要ります。PATCH を使うかどうかは、チームで決めることが多いです。

## 3. 冪等性（べきとうせい）

**同じリクエストを何回送っても、結果が同じになる** 性質を、冪等（idempotent）といいます。

| メソッド | 冪等か | 理由 |
|---|---|---|
| GET | はい | データを変えない |
| PUT | **はい** | 同じ内容で丸ごと置き換えるので、何回送っても同じ状態 |
| DELETE | **はい** | 1回目で消え、2回目以降も「消えている」状態は同じ（ステータスコードは 404 になることがある） |
| POST | **いいえ** | 送るたびに、新しいデータができる |
| PATCH | 内容による | 「名前を総務課にする」なら冪等、「在庫を1つ減らす」なら冪等でない |

冪等なリクエストは、**通信が途中で切れたときに、安心して送り直せます**。画面の「登録する」ボタンを2回押してしまって、同じ部署が2つできる、というのは、POST が冪等でないために起きることです。

## 4. URL の流儀

| 流儀 | 良い例 | 避ける例 |
|---|---|---|
| 名詞の複数形 | `/api/departments` | `/api/department`、`/api/getDepartments` |
| 動詞を入れない（メソッドで表す） | `DELETE /api/departments/5` | `POST /api/departments/5/delete` |
| 親子関係は入れ子で | `/api/approval-requests/3/histories` | `/api/histories?requestId=3`（どちらも見かける） |
| 絞り込み・並び替え・ページはクエリで | `/api/employees?name=山&page=0` | `/api/employees/name/山` |
| 小文字とハイフン | `/api/request-types` | `/api/requestTypes`、`/api/request_types` |

### 動詞を入れたくなる操作

「承認する」のように、データの作成・更新・削除にきれいに当てはまらない操作もあります。

| 書き方 | 例 |
|---|---|
| 動詞を最後に付ける（このアプリ） | `POST /api/approval-requests/3/approve` |
| 状態の更新として表す | `PATCH /api/approval-requests/3`：`{ "status": "APPROVED" }` |
| 「承認」というものを作る、と考える | `POST /api/approval-requests/3/approvals` |

どれも現場で使われています。**大事なのは、1つのシステムの中で、書き方をそろえること** です。

## 5. ステータスコードの細かい流儀

| 場面 | よく使われるもの |
|---|---|
| 作成した | 201 と、レスポンスのヘッダー `Location: /api/departments/5`（作ったものの URL） |
| 成功したが、返す本文がない | 204 |
| 非同期で受け付けた（後で処理する） | 202 Accepted |
| 入力の形式は正しいが、業務のルールに合わない | 422 Unprocessable Content（このアプリは 400 にそろえた） |
| 状態が合わない・重複 | 409 |

## 6. エラーの形の標準：Problem Details

このアプリは、エラーを `{ "status": 400, "message": "…", "fieldErrors": [ … ] }` という、自分たちで決めた形で返しています。

これとは別に、エラーの JSON の形を決めた標準があります（**RFC 9457 Problem Details for HTTP APIs**）。

```json
{
  "type": "https://example.com/problems/duplicate-code",
  "title": "Conflict",
  "status": 409,
  "detail": "部署コード D01 はすでに使われています",
  "instance": "/api/departments"
}
```

Spring には、この形を作る `ProblemDetail` というクラスがあり、`@RestControllerAdvice` から返せます。新しく作られる API では、この形を見かけることが増えています。

## 7. API の版（バージョン）

API の形を大きく変えると、古い形を使っている画面やほかのシステムが壊れます。そのため、URL に版を入れることがあります。

```
/api/v1/departments   ← 古い形（使っている人がいる間は残す）
/api/v2/departments   ← 新しい形
```

## 8. 練習問題

1. このアプリの部署の更新を PUT にするとしたら、Controller の何を変えますか？ 画面の JavaScript（`js/pages/departments.js`）では、何を変える必要がありますか？
2. 「申請を取り下げる」を、4 の3つの書き方でそれぞれ表してください
3. 社員の登録（`POST /api/employees`）は冪等ですか？ 2回送られると、どうなりますか？（Ch4 の演習を思い出してください）
