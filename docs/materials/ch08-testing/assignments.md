# Ch8 課題

| 課題 | 種類 | 内容 | ブランチ | 提出物 |
|---|---|---|---|---|
| ch08-01 | 必須 | 社員の Service のテストを読み、何を確かめているかを書く | `ch08-notes` | `notes/ch08/ch08-01.md`、PR |
| ch08-02 | 必須 | 部署の Service のテスト（F10） | `feature/{番号}-department-service-test` | PR |
| ch08-03 | 必須 | 申請種別の Service のテスト（F10） | `feature/{番号}-request-type-service-test` | PR |
| ch08-04 | 推奨 | 部署の Controller のテスト（F11） | `feature/{番号}-department-controller-test` | PR |
| ch08-05 | 発展 | 余裕があれば | `feature/{番号}-…` | PR |

- テストのコードだけを追加します。`src/main` は変えません
- PR を出す前に、`.\mvnw.cmd test` で、**自分が書いたテストを含めて、すべてのテストが成功する** ことを確かめます
- PR の説明欄の「どう確認したか」に、`Tests run: …` の行を貼ってください

---

## ch08-01 社員の Service のテストを読む（必須）

`EmployeeServiceTest` のテスト6つについて、表を書いてください。

```markdown
# ch08-01 EmployeeServiceTest を読む

| テスト | 正常系 / 異常系 | 準備（Mock に何を返させているか） | 実行 | 確認（何を確かめているか） | 仕様 |
|---|---|---|---|---|---|
| findById_found | 正常系 | findWithDepartmentById(1L) が山田さんを返す | findById(1L) | 社員番号・氏名・部署名 | — |
| findById_notFound | | | | | |
| create_success | | | | | |
| create_duplicateEmployeeCode | | | | | R-08 |
| create_duplicateEmail | | | | | |
| create_departmentNotFound | | | | | |

## 質問に答える
1. Repository を Mock にするのはなぜか
2. create_duplicateEmployeeCode の最後の verify(…, never()) は、何のためにあるか
3. このテストのクラスに、まだないテストを1つ考える（どんな場合に、何を確かめるか）
```

書けたら `ch08-notes` のブランチを push し、PR を出します（タイトル：`Ch8 のメモ`）。

## ch08-02 部署の Service のテスト（必須）

[02](02-service-test.md) の 1 の表の8つを、すべてテストにします。

完了の条件：

| # | 確かめること |
|---|---|
| 1 | 02 の 1 の表の8つのテストがあり、すべて成功する |
| 2 | 異常系のテストでは、例外の種類とメッセージの両方を確かめている |
| 3 | 保存・削除してはいけない場合に、`never()` で確かめている |
| 4 | 02 の演習 2-1（R-14 の確認を消すとテストが失敗する）を試した。PR の説明欄に、失敗したテストの名前を書く |
| 5 | `.\mvnw.cmd test` がすべて成功する |

## ch08-03 申請種別の Service のテスト（必須）

[03](03-mockito.md) の 4 のとおり、確かめることの一覧を自分で作ってから、テストを書きます。

完了の条件：

| # | 確かめること |
|---|---|
| 1 | PR の説明欄に、確かめることの一覧（02 の 1 と同じ形の表）がある |
| 2 | 5つの public のメソッドすべてに、少なくとも1つのテストがある |
| 3 | R-15 の重複の確認（登録・更新）に、異常系のテストがある |
| 4 | 03 の演習 4-1 を試した。PR の説明欄に、失敗したテストがあったか、なければ何を足したかを書く |
| 5 | `.\mvnw.cmd test` がすべて成功する |

## ch08-04 部署の Controller のテスト（推奨）

[04](04-controller-test.md) の 3 の表の7つと、4 の `@ParameterizedTest` を書きます。

完了の条件：04 の 3 の7つと 4 のテストがあり、`.\mvnw.cmd test` がすべて成功する。

## ch08-05 発展

時間に余裕があれば、どれか1つに取り組んでください。

1. **ArgumentCaptor**：`DepartmentServiceTest` の登録の正常系で、`save` に渡された `Department` を `ArgumentCaptor` で取り出し、部署コード・部署名・内線番号を確かめる（`EmployeeServiceTest` の `create_success` がお手本）
2. **申請種別の Controller のテスト**：`RequestTypeControllerTest` を、`DepartmentControllerTest` と同じ形で書く。`requiresAmount` を送らないと 400 になることも確かめる
3. **@DataJpaTest**：Repository のメソッド（`existsByCodeAndIdNot` など）が、本当に期待どおりの結果を返すかを、DB につないで確かめるテストを調べる。このアプリで動かすには何が必要か（DB の準備など）を `notes/ch08/ch08-05.md` にまとめる（コードは書かなくてよい）
