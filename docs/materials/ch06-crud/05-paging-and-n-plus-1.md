# 05 ページングと N+1 問題（12/1）

## このテーマの目標

- ページングが何のためにあるかを説明できる
- Spring Data JPA の `Pageable` と `Page` を使って、ページングを実装できる（推奨）
- N+1 問題が何か、どうやって防ぐかを説明できる
- `@Query` で JPQL を書いたコードを読める

---

## 1. ページング

社員の一覧の API は、今は全員を一度に返しています。社員が27人なら問題ありませんが、1万人いたら、

- DB から1万件を取り出し、1万件を JSON にして送ることになり、遅い
- 画面にも1万行が並び、使いにくい

そこで、**1ページ分（たとえば20件）ずつ** 返すようにします。これが **ページング** です。

## 2. 仕様（F06）

| 項目 | 内容 |
|---|---|
| API | `GET /api/employees?name={検索する文字}&page={ページ番号}&size={1ページの件数}` |
| page | **0 から数える**（1ページ目が 0）。省略したら 0。マイナスなら 0 として扱う |
| size | 省略したら 20。1 より小さければ 1、**100 より大きければ 100** として扱う |
| 名前検索 | 今と同じ（F02）。絞り込んだ結果を、ページに分ける |
| 並び順 | 今と同じ（社員番号の昇順） |
| 返す形 | 下の `PageResponse` |

```json
{
  "content": [ { "id": 1, "employeeCode": "E001", … }, … ],
  "page": 0,
  "size": 20,
  "totalElements": 27,
  "totalPages": 2
}
```

| 項目 | 意味 |
|---|---|
| `content` | このページの社員（今までの配列と同じ形） |
| `page` | 今のページ番号 |
| `size` | 1ページの件数 |
| `totalElements` | 条件に合う社員の **全体の** 件数 |
| `totalPages` | 全体のページ数 |

> size の上限を決めるのは、`size=100000` のように送られて、DB と サーバーに大きな負担がかかるのを防ぐためです。

Issue のタイトル：`社員一覧のページング（F06）`。ブランチ：`feature/{番号}-employee-paging`。

## 3. Spring Data JPA のページング

### Pageable と Page

Repository のメソッドの最後の引数に `Pageable` を足し、戻り値を `Page` にするだけで、ページングされた SQL が実行されます。

```java
// 今（F02）
List<Employee> findByNameContainingOrderByEmployeeCodeAsc(String name);

// ページング（F06）
Page<Employee> findByNameContainingOrderByEmployeeCodeAsc(String name, Pageable pageable);
```

| 型 | 意味 | 作り方・使い方 |
|---|---|---|
| `Pageable` | 「何ページ目を、何件ずつ」という **注文** | `PageRequest.of(page, size)` で作る |
| `Page<Employee>` | そのページの中身と、全体の件数などの **結果** | `getContent()`・`getNumber()`・`getSize()`・`getTotalElements()`・`getTotalPages()` |

`Page` を使うと、2つの SQL が実行されます（`?name=田&page=1&size=4` のとき）。

```
select count(*) from employees e1_0 where e1_0.name like ? escape '\'           ← 全体の件数
select e1_0.id, … from employees e1_0 left join departments d1_0 on …
       where e1_0.name like ? escape '\' order by e1_0.employee_code limit ?,?   ← 1ページ分
```

`limit ?,?` は、MySQL の「何件目から、何件」です。`page=1&size=4` なら、`limit 4,4`（5件目から4件）になります。

### PageResponse に詰め替える

`Page` をそのまま返さず、`dto/PageResponse.java`（配付済み）に詰め替えて返します。返す JSON の形を、自分たちで決めておくためです。

```java
PageResponse.of(page, EmployeeResponse::from)   // Page<Employee> を PageResponse<EmployeeResponse> に変える
```

`PageResponse.of` の中身を読んで、何をしているかを確かめてください（Ch2 の Stream とメソッド参照）。

### どの層で何をするか

| 層 | すること |
|---|---|
| Controller | `page`・`size` を受け取る（`@RequestParam(defaultValue = "0") int page` など）。**範囲をそろえて**（マイナス → 0、100 超 → 100）、`PageRequest.of(page, size)` で `Pageable` を作り、Service に渡す |
| Service | `Pageable` を Repository に渡し、返ってきた `Page` を `PageResponse` に詰め替える |
| Repository | 上のとおり、引数に `Pageable`、戻り値を `Page` にする |

> 範囲をそろえる処理は、`Math.max`・`Math.min` で書けます。`PageRequest.of` は、`page` がマイナスだったり `size` が 0 以下だったりすると、例外を投げます。

### 既存のテスト

戻り値の形が変わるので、Ch5 で直した `EmployeeControllerTest` の `list` が、また失敗します。Ch5 と同じように、新しい形に合わせて直します。

- `when(employeeService.findAll(…))` の引数と、`thenReturn` で返すもの（`PageResponse`）
- `jsonPath("$[0].employeeCode")` は、`content` の中になる

`Pageable` の引数は、テストでは「どんな値でもよい」を表す `any(Pageable.class)` を使うと書きやすくなります（`eq("山")` と組み合わせる）。詳しくは Ch8 で学びます。

## 4. 確かめる

| # | 確かめること | 結果 |
|---|---|---|
| 1 | 画面の社員一覧 | 20件と、「前へ」「1〜20 件目 ／ 全 27 件」「次へ」が表示される |
| 2 | 「次へ」 | 21〜27 件目（7人） |
| 3 | `GET /api/employees?page=0&size=5` | `content` が5件、`totalElements` 27、`totalPages` 6 |
| 4 | `GET /api/employees?page=5&size=20` | `content` が空、`totalPages` 2 |
| 5 | `GET /api/employees?page=-1&size=500` | `page` 0、`size` 100、`content` 27件 |
| 6 | `GET /api/employees?name=田&page=0&size=4` | `content` 4件、`totalElements` 6、`totalPages` 2 |
| 7 | `.\mvnw.cmd test` | `BUILD SUCCESS` |

## 5. N+1 問題

04 で、`@ManyToOne(fetch = FetchType.LAZY)` は、部署の中身を使った時点で部署を取りに行く、と説明しました。社員の一覧で、全員の部署名を JSON に入れると、どうなるでしょうか。

### 演習 5-1（30分）：N+1 を自分の目で見る

1. Ch5 の 03 の、SQL のログを出す設定をしておく
2. `EmployeeRepository` の、一覧のメソッドの `@EntityGraph(attributePaths = "department")` を、**一時的に** 消す（行の先頭に `//` を付ける）
3. アプリを起動し、`GET /api/employees` を開く。ログに出た SQL を数える

次のようになるはずです。

```
select e1_0.id, e1_0.department_id, … from employees e1_0 where e1_0.name like ? …    ← 社員の一覧（1回）
select count(*) from employees e1_0 where e1_0.name like ? …                          ← 全体の件数
select d1_0.id, d1_0.code, d1_0.name from departments d1_0 where d1_0.id=?            ← 部署を1つずつ
select d1_0.id, d1_0.code, d1_0.name from departments d1_0 where d1_0.id=?
select d1_0.id, d1_0.code, d1_0.name from departments d1_0 where d1_0.id=?
```

最初の SQL で社員を取り出した後、`EmployeeResponse.from` で `getDepartment().getName()` を呼ぶたびに、部署を **1つずつ** 取りに行っています。

- 社員の一覧を取る SQL が **1** 回、部署を取る SQL が **N** 回。合わせて **N+1** 回なので、**N+1 問題** と呼びます
- このデータでは、社員の所属する部署が3つなので、N は 3 です（同じ部署は、1回取り出すと JPA が覚えておくので、2回目からは取りに行きません）
- 部署が100個あれば、部署を取る SQL が100回実行されます。1回あたりは速くても、回数が増えると遅くなります

4. `@EntityGraph` を元に戻して、もう一度 SQL を数える。社員と部署を、`left join` で **1回の SQL** で取り出していることを確かめる

> N+1 問題は、画面が遅いときの原因として、現場で非常によく見つかります。「一覧の API が遅い」と言われたら、まず SQL のログで、同じ形の SQL が何度も実行されていないかを見ます。

## 6. @Query で JPQL を書く（推奨）

メソッド名の決まりで書けない検索は、`@Query` で、**JPQL** という SQL に似た言葉で書きます。

```java
@Query("SELECT d FROM Department d WHERE d.name LIKE CONCAT('%', :keyword, '%') ORDER BY d.code")
List<Department> searchByName(@Param("keyword") String keyword);
```

| SQL | JPQL |
|---|---|
| テーブル名（`departments`）を書く | **Entity のクラス名**（`Department`）を書く |
| カラム名（`employee_code`）を書く | **フィールド名**（`employeeCode`）を書く |
| `SELECT *` | `SELECT d`（Entity そのものを取り出す） |
| JOIN は `ON` で条件を書く | `JOIN e.department d` のように、フィールドでたどる |

`:keyword` の部分に、`@Param("keyword")` の引数の値が入ります。値を文字列でつなげて SQL を組み立てないので、**SQL インジェクション**（入力に SQL を混ぜて、意図しない SQL を実行させる攻撃）を防げます。

### 演習 6-1（30分・推奨）

1. 上の `searchByName` を `DepartmentRepository` に足し、同じ結果になるメソッドを、メソッド名の決まりでも書いてみる（ヒント：Ch5 の名前検索）
2. 次の JPQL が何をしているかを、日本語で説明する

   ```java
   @Query("SELECT e FROM Employee e JOIN e.department d WHERE d.code = :code ORDER BY e.hiredOn DESC")
   List<Employee> findByDepartmentCode(@Param("code") String code);
   ```

> メソッド名で書けるなら、メソッド名で書くのが基本です。`@Query` は、メソッド名が長くなりすぎるときや、集計（`COUNT`・`SUM`）をしたいときに使います。Ch10 の経費集計（発展）で使います。

---

課題：[assignments.md](assignments.md) の **ch06-05** は、この 05 の 2〜4 の内容です。

次へ：[06 改修：部署に内線番号を足す](06-add-extension.md)
