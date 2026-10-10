# 障害 13：管理者が部署の画面を使えない（講師用）

学習者には見せない資料です。学習者向けの報告は [incidents.md](../../docs/materials/ch09-debugging/incidents.md) にあります。

| 項目 | 内容 |
|---|---|
| 区分 | 発展 |
| 仕様書の候補 | B13 |
| 差分 | [bug.patch](bug.patch)（Ch8 を終えた時点の標準の版 `dist/learner-app/CH8` に当てる） |

## 症状（2026-10-10 に再現して確かめた結果）

山田（ADMIN）：`GET /api/departments` → `403`、`POST /api/departments/1/update` → `403`。鈴木（EMPLOYEE）：`POST /api/departments` → `201`（登録できてしまう）

## テスト（`mvn test`）

すべて成功（Controller のテストは `addFilters = false` で、Security を外している）

## 想定する調べ方

3つのロールで表を作る → GET も 403 なので CSRF ではない → SecurityConfig を上から読む → `/api/departments/**` の行が先に当てはまる

## 原因

SecurityConfig の ADMIN の決まりより上に、`.requestMatchers("/api/departments/**").hasAnyRole("EMPLOYEE", "MANAGER")` が足されている。メソッドを限定していないので、部署のすべての操作が「EMPLOYEE と MANAGER だけ」になり、ADMIN は 403、EMPLOYEE は登録まで通る

## 模範の修正

その行を消す（部署の一覧は、もともと `/api/**` の `authenticated()` で、ログインしていれば誰でも見られる）。意図を残すなら、`.requestMatchers(HttpMethod.GET, "/api/departments/**").authenticated()` のように、メソッドを限定して書く

## よくある誤った直し方

ADMIN を `hasAnyRole` に足すだけ（EMPLOYEE が登録できる穴が残る）

## 再発を防ぐには（報告の例）

SecurityConfig を変えたら、3つのロール × 読み取り・書き込みの表で確かめる。Security を含めたテスト（完成版の `SecurityConfigTest` のような）があれば見つかった
