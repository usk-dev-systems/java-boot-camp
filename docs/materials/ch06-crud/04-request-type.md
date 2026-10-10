# 04 申請種別を作る（11/30）

## このテーマの目標

- 仕様書だけを見て、Entity から Controller までを一通り作れる
- `@ManyToOne`（多対一）の関係を説明できる
- テーブルの外部キーの制約が、アプリの動きにどう影響するかを説明できる

---

## 1. 今日の進め方

部署では、本文で手順を細かく説明しました。申請種別は、**仕様だけを見て、自分で作ります**。部署と違って、Entity と Repository もありません。

詰まったら、まず **自分の部署のコード** を見てください。それでも分からなければ [hints.md](hints.md#ch06-04) を見ます。

Issue のタイトル：`申請種別の一覧・詳細・登録・更新・削除（F05）`。ブランチ：`feature/{番号}-request-type`。

## 2. 仕様

### テーブル（すでにある。schema.sql）

```sql
CREATE TABLE request_types (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    code             VARCHAR(20)  NOT NULL,          -- 例：EXPENSE
    name             VARCHAR(50)  NOT NULL,          -- 例：経費精算
    requires_amount  BOOLEAN      NOT NULL,          -- 申請のときに金額が必要か
    requires_period  BOOLEAN      NOT NULL,          -- 申請のときに期間（開始日・終了日）が必要か
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_request_types_code (code)
);
```

### API

| メソッド | パス | 内容 | 成功 |
|---|---|---|---|
| GET | `/api/request-types` | 一覧（**id の昇順**） | 200 |
| GET | `/api/request-types/{id}` | 詳細 | 200 |
| POST | `/api/request-types` | 登録 | 201 |
| POST | `/api/request-types/{id}/update` | 更新 | 200 |
| DELETE | `/api/request-types/{id}` | 削除 | 204 |

### 受け取る形・返す形

```
受け取る（RequestTypeForm）  ：{ "code": "TRAINING", "name": "研修参加", "requiresAmount": true, "requiresPeriod": true }
返す（RequestTypeResponse）  ：{ "id": 4, "code": "TRAINING", "name": "研修参加", "requiresAmount": true, "requiresPeriod": true }
```

### 入力チェックとエラー

| ID | 項目 | ルール | メッセージ |
|---|---|---|---|
| R-15 | code | 必須 | `コードを入力してください` |
| | | 20文字以内の英大文字と `_` | `コードは20文字以内の英大文字と「_」で入力してください` |
| | | 重複不可（更新では自分以外と） | `申請種別のコード EXPENSE はすでに使われています`（409） |
| R-16 | name | 必須 | `名前を入力してください` |
| | | 50文字以内 | `名前は50文字以内で入力してください` |
| R-17 | requiresAmount | 必須（true か false） | `金額が必要かを選んでください` |
| | requiresPeriod | 必須（true か false） | `期間が必要かを選んでください` |
| — | id | ない | `申請種別（ID: 99）が見つかりません`（404） |
| R-18 | 削除 | 使われている申請があれば削除できない（409） | **今回は作らない**（下の 4 を参照） |

- code が空のときは、`コードを入力してください` だけを出します
- 登録・更新・削除で、INFO のログを出します（例：`申請種別を登録しました: code=TRAINING`）

## 3. 作るときの注意

### true / false の項目

| 場所 | 型 | 理由 |
|---|---|---|
| Entity | `boolean`（小文字。プリミティブ型） | テーブルが `NOT NULL` なので、`null` にならない |
| Form | `Boolean`（大文字。ラッパークラス） | `@NotNull` で「送られてこなかった」を確かめるため。`boolean` だと、送られてこなくても `false` になってしまい、確かめられない |

`boolean` のフィールドの getter は、`get…` ではなく **`is…`** という名前にするのが Java の決まりです（`isRequiresAmount()`）。JSON の項目名は、`is` を除いた `requiresAmount` になります。

### 項目名の対応

テーブルの `requires_amount` と、Java の `requiresAmount` は、社員の `employee_code` と `employeeCode` と同じく、自動で対応します。

## 4. R-18 を今回作らない理由

R-18（使われている申請があれば削除できない）を確かめるには、申請のテーブル（`approval_requests`）を調べる必要があります。しかし、申請の Entity と Repository は、Ch10 で作ります。**今は、申請を調べる手段がありません**。

そこで、R-18 は Ch10 で申請の Repository を作ったときに足すことにして、今回は作りません。現場でも、「この部分は、別の Issue で後から作る」と分けることはよくあります。

### 演習 4-1（15分）：DB の制約で止まることを確かめる

申請種別を作り終えたら、試してください。

1. `DELETE /api/request-types/1`（経費精算。申請で使われている）を送る。ステータスコードとメッセージは？
2. アプリのログで、エラーの原因を探す。`Caused by:` で始まる行のうち、**一番下のもの** を読む
3. 自分で登録した申請種別（どの申請にも使われていない）は、削除できることを確かめる

> 1 は、DB の外部キーの制約（`approval_requests.request_type_id` が `request_types.id` を参照している）で、DELETE が止められています。データは守られていますが、利用者には「システムエラー」としか分かりません。だから R-14 や R-18 のように、**アプリで先に確かめて、理由が分かるメッセージを返す** のです。

PR の説明欄に、「R-18 は Ch10 で作る。今は、使われている種別を削除すると 500 になる」と書いておきます。**作っていないことを、レビューする人に伝える** のも、PR の大事な役目です。

## 5. 多対一（@ManyToOne）を読む

申請種別は、Ch10 で作る申請から **参照される** 側です。

```
request_types（1）───（多）approval_requests
   経費精算                  客先訪問の交通費（経費精算）
                             出張の宿泊費（経費精算）
                             …
```

1つの申請種別に、たくさんの申請がぶら下がります。申請から見ると、「たくさんの申請が、1つの申請種別を参照する」ので、**多対一**（Many To One）です。

同じ関係は、社員と部署にもあります。`Employee` を読み直してください。

```java
@ManyToOne(fetch = FetchType.LAZY)       // ① 多（社員）対一（部署）
@JoinColumn(name = "department_id")      // ② employees.department_id の列で、departments とつながる
private Department department;           // ③ 社員から、部署のオブジェクトをたどれる
```

| 部分 | 意味 |
|---|---|
| `@ManyToOne` | このフィールドは、ほかの Entity を「多対一」で参照する |
| `@JoinColumn(name = "department_id")` | どの列（外部キー）でつながっているか |
| `fetch = FetchType.LAZY` | 社員を取り出しても、部署は **すぐには取り出さない**。`employee.getDepartment().getName()` のように、部署の中身を使った時点で取りに行く |

`LAZY`（遅延読み込み）は、使わないデータを取りに行かないための設定です。ただし、一覧で全員の部署名を使うと、**社員の数だけ部署を取りに行く** ことになります。社員の Repository に `@EntityGraph` が付いているのは、これを防ぐためです。次の 05 で、実際に確かめます。

> Ch10 で作る `ApprovalRequest` の Entity には、`@ManyToOne` で `RequestType`（申請種別）と `Employee`（申請者）を持たせます。

## 6. 確かめる

| # | 確かめること | 結果 |
|---|---|---|
| 1 | 画面の「申請種別」 | 3件（経費精算・休暇・備品購入）。金額・期間の「必要／不要」も表示される |
| 2 | 画面で TRAINING・研修参加・金額と期間にチェック、を登録 | 一覧に増える |
| 3 | 画面の「新規申請」 | 申請種別の選択肢が表示される（申請の登録は Ch10 で作るので、まだできない） |
| 4 | `POST`：`{"code":"training","name":"","requiresAmount":null}` | `400`。code・name・requiresAmount・requiresPeriod の4つにメッセージ |
| 5 | `POST /api/request-types/4/update`：code を `EXPENSE` に | `409`・`申請種別のコード EXPENSE はすでに使われています` |
| 6 | 演習 4-1 | 1 は `500`、3 は `204` |
| 7 | `.\mvnw.cmd test` | `BUILD SUCCESS` |

---

課題：[assignments.md](assignments.md) の **ch06-04** は、この 04 の内容そのものです。

次へ：[05 ページングと N+1 問題](05-paging-and-n-plus-1.md)
