# 障害 07：アプリが起動しない（その3）（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 必須 |
| 仕様書の候補 | B07 |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

起動しない。`APPLICATION FAILED TO START` / `Description: Parameter 0 of constructor in com.example.shinsei.controller.RequestTypeController required a bean of type 'com.example.shinsei.service.RequestTypeService' that could not be found.`

## テスト（`mvn test`）

すべて成功（Service のテストは `@InjectMocks`、Controller のテストは `@MockitoBean` で、Spring に Service を作らせていない）

## 想定する調べ方

Description を読む → RequestTypeService の Bean がない → Bean になる条件（`@Service` など）→ RequestTypeService のアノテーションを DepartmentService と見比べる

## 原因

`RequestTypeService` から `@Service` が消えている（import も消えているので、コンパイルのエラーにならない）

## 模範の修正

`@Service` と `import org.springframework.stereotype.Service;` を戻す

## よくある誤った直し方

`AppConfig` に `@Bean` で `new RequestTypeService(…)` を書く（動くが、ほかの Service と作り方がそろわない）

## 再発を防ぐには（報告の例）

起動して確かめてから PR を出す。テストが成功しても起動しないことがある、と知っておく（報告の「テストが成功するのはなぜか」も聞く）
