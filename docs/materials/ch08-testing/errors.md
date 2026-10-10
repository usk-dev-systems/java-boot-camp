# Ch8 よくあるエラー

テストが失敗したときの基本の読み方（`expected` と `but was`、仕様が変わったのか・コードが間違っているのか）は、[Ch5 の errors.md](../ch05-spring-boot/errors.md#テストが失敗した) にあります。

## 失敗のメッセージ

| メッセージ（一部） | 意味 | よくある原因 |
|---|---|---|
| `expected: "総務部" but was: "人事部"` | 期待した値と実際の値が違う | 確かめている値か、準備（`when`）が間違っている。または Service の不具合 |
| `Expecting code to raise a throwable.` | 例外が投げられるはずなのに、投げられなかった | `when` の準備（`thenReturn(true)` など）が足りない、または Service の不具合 |
| `Expecting actual throwable to be an instance of: …ConflictException but was: …ResourceNotFoundException` | 例外の種類が違う | 準備の順番。たとえば update の重複のテストで、`findById` の `when` がないと、重複の確認の前に 404 の例外になる |
| `Wanted but not invoked: departmentRepository.save(<any>)` | `verify` したメソッドが、呼ばれていない | 準備の不足で、Service が途中で例外を投げている。または Service の不具合 |
| `Never wanted here: … save(…)` | `never()` のメソッドが呼ばれた | Service で、確認の前に保存している。または準備（`thenReturn(true)`）が足りない |
| `Argument(s) are different! Wanted: … delete(4L) Actual invocations have different arguments: … delete(1L)` | 呼ばれたが、引数が違う | テストの値の取り違え |
| `No value at JSON path "$.content[0].code"` | JSON に、その場所がない | 返す形が配列か、PageResponse か。`$[0]` と `$.content[0]` の違い |
| `Status expected:<201> but was:<400>` | ステータスコードが違う | 送った JSON が入力チェックに引っかかっている。`.andDo(print())` を付けると、実際のレスポンスが表示される |
| `Status expected:<201> but was:<415>` | Content-Type がない | `.contentType(MediaType.APPLICATION_JSON)` を付ける |

## Mockito のエラー

### `UnnecessaryStubbingException`

```
org.mockito.exceptions.misusing.UnnecessaryStubbingException:
Unnecessary stubbings detected.
  1. -> at com.example.shinsei.service.DepartmentServiceTest.delete_success(DepartmentServiceTest.java:112)
```

`when` で戻り値を決めたのに、そのメソッドが一度も呼ばれませんでした（[03 の 3](03-mockito.md#3-mockito-の厳しいチェック)）。

- そのテストに必要のない `when` なら、消す
- 呼ばれるはずなら、Service が呼んでいるかを確かめる。**引数が違う**（`when(repo.findById(1L))` なのに、Service は `findById(4L)` を呼んでいる）ことも多い

### `Invalid use of argument matchers!`

```
org.mockito.exceptions.misusing.InvalidUseOfMatchersException:
Invalid use of argument matchers!
2 matchers expected, 1 recorded:
```

1つの呼び出しの中で、`any()` などと、ふつうの値を混ぜています。すべての引数を `any()`・`eq(…)` で書きます。

```java
when(repo.existsByCodeAndIdNot(any(), 1L))        // だめ
when(repo.existsByCodeAndIdNot(any(), eq(1L)))    // よい
```

### `NullPointerException`（テストの中で）

| 場所 | よくある原因 |
|---|---|
| `departmentService.…` の行 | `@InjectMocks` を付け忘れた、または `@ExtendWith(MockitoExtension.class)` がない |
| Service の中（`department.getId()` など） | `when` で返したオブジェクトの中身（id など）が空。`ReflectionTestUtils.setField` で id を入れる |

## コンパイル・起動のエラー

| メッセージ（一部） | 原因 | 対処 |
|---|---|---|
| `Cannot resolve symbol 'MockBean'` | 古い書き方 | `@MockitoBean`（[付録A の 6](../appendix/a-older-spring-code.md#6-テストの書き方ch8-の後に読む)） |
| `Cannot resolve symbol 'WebMvcTest'` | import のパッケージが古い | `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` |
| `import org.junit.Test` でテストが実行されない | JUnit 4 の `@Test` | `org.junit.jupiter.api.Test` |
| `No qualifying bean of type 'com.example.shinsei.service.DepartmentService'`（Controller のテスト） | `@MockitoBean` の Service がない | Controller が使う Service を `@MockitoBean` にする |
| Controller のテストが、401 や 403 で失敗する | `@AutoConfigureMockMvc(addFilters = false)` がない | 付ける |
