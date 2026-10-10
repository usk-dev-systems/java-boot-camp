# 03 Mockito を使いこなす（12/9）

## このテーマの目標

- `when`（戻り値を決める）と `verify`（呼ばれたかを確かめる）を使い分けられる
- `any()`・`eq()` などの引数の指定を使える
- Mockito の厳しいチェック（UnnecessaryStubbing）の意味が分かる
- 申請種別の Service のテストを、自分で考えて書ける

---

## 1. when と verify

Mockito の Mock には、2つの使い方があります。

| | when | verify |
|---|---|---|
| 役割 | **戻り値を決める**（準備） | **呼ばれたかを確かめる**（確認） |
| 使う場面 | Service が、Mock から受け取った値を使って何かするとき | Service が、Mock に何かをさせる（保存・削除）とき |
| 書き方 | `when(mock.メソッド(引数)).thenReturn(値)` | `verify(mock).メソッド(引数)` |
| 例 | `when(repo.existsByCode("D01")).thenReturn(true)` | `verify(repo).delete(accounting)` |

**戻り値を使うもの（find・exists）は when、戻り値を使わないもの（save・delete）は verify** と考えると、迷いにくくなります。

### when を書かなかったら

Mock のメソッドは、`when` で決めていなければ、**何もせずに「空っぽの値」を返します**。

| 戻り値の型 | 返る値 |
|---|---|
| `boolean` | `false` |
| `int`・`long` | `0` |
| `Optional` | `Optional.empty()` |
| `List` | 空のリスト |
| そのほかのオブジェクト | `null` |

たとえば、`existsByCode` の `when` を書き忘れると `false` が返るので、「重複していない」として処理が進みます。テストが、意図と違う理由で通ってしまうことがあるので注意します。

### 戻り値がないメソッドに例外を投げさせる

`delete` のように戻り値が `void` のメソッドに「呼ばれたら例外を投げる」をさせたいときは、書き方が逆になります（04 の Controller のテストで使います）。

```java
doThrow(new ConflictException("所属する社員がいるため削除できません")).when(departmentService).delete(1L);
```

## 2. 引数の指定

`when`・`verify` に書く引数は、**実際に呼ばれる引数と一致したときだけ** 効きます。

```java
when(repo.findById(1L)).thenReturn(Optional.of(hr));   // findById(1L) のときだけ hr を返す。findById(2L) なら Optional.empty()
```

「どんな値でもよい」ときは、`any()` を使います。

| 書き方 | 意味 |
|---|---|
| `any()` | 何でもよい（null も含む） |
| `any(Department.class)` | Department なら何でもよい |
| `eq(1L)` | 1L と等しい |
| `anyLong()`・`anyString()` | long・String なら何でもよい |

> `any()` を使うときは、**その呼び出しのすべての引数** を `any()` や `eq()` で書きます。`when(repo.existsByCodeAndIdNot(any(), 1L))` のように混ぜると、エラーになります（[errors.md](errors.md#invalid-use-of-argument-matchers)）。`when(repo.existsByCodeAndIdNot(any(), eq(1L)))` と書きます。

### verify の回数

| 書き方 | 確かめること |
|---|---|
| `verify(repo).save(…)` | ちょうど1回呼ばれた |
| `verify(repo, never()).save(any())` | 一度も呼ばれなかった |
| `verify(repo, times(2)).save(any())` | ちょうど2回呼ばれた |

## 3. Mockito の厳しいチェック

02 の演習 2-1 で、`UnnecessaryStubbing` というエラーを見ました。

```
org.mockito.exceptions.misusing.UnnecessaryStubbingException:
Unnecessary stubbings detected.
  1. -> at com.example.shinsei.service.DepartmentServiceTest.delete_success(DepartmentServiceTest.java:112)
```

`@ExtendWith(MockitoExtension.class)` を使うと、Mockito は **「when で決めたのに、一度も使われなかった」** ことを見つけて、テストを失敗にします。

- テストに、必要のない準備が書かれている（読む人を迷わせる）
- または、**呼ばれるはずのメソッドが呼ばれていない**（Service の不具合）

のどちらかだからです。このエラーが出たら、「このテストの準備は本当に必要か」「Service は、このメソッドを呼ぶはずではないか」を考えます。

## 4. 申請種別の Service のテストを書く（180分）

`RequestTypeService` のテストを、**02 の 1 と同じように、確かめることの一覧を作ってから** 書きます。今回は、一覧も自分で作ります。

Issue のタイトル：`申請種別の Service のテスト（F10）`。ブランチ：`feature/{番号}-request-type-service-test`。

手がかり：

- `RequestTypeService` の public のメソッドは、`findAll`・`findById`・`create`・`update`・`delete` の5つ
- 仕様書のルールは、Ch6 の 04 の表（R-15〜R-17）。R-15 の「重複不可」は、Service で確かめている
- R-16・R-17 などの入力チェック（`@NotBlank` など）は、Service ではなく Form のアノテーションが確かめるので、**Service のテストでは確かめません**（04 の Controller のテストで確かめる）
- R-18 は作っていないので、テストもしません

一覧ができたら、講師に見せてから書き始めてもかまいません（何を確かめるかを決めることが、テストで一番難しいところです）。

### 演習 4-1（15分）

書き終えたら、`RequestTypeService.update` の中の `requestType.update(…)` の行を、一時的に消して、テストを実行してください。失敗するテストはありますか？ なければ、何を確かめるテストが足りないのでしょうか？

---

課題：[assignments.md](assignments.md) の **ch08-03** は、この 03 の 4 の内容です。

次へ：[04 Controller のテスト（MockMvc）](04-controller-test.md)
