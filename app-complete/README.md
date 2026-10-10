# app-complete（申請管理システム 完成版・講師用）

統合演習アプリ「申請管理システム」の完成版です。学習者用の版は、ここからファイルを取り除いて作ります（[仕様書 06 §8](../docs/app-spec/06-architecture.md#8-学習者版の作り方段階)）。

| 部分 | 状態 | 制作工程 |
|---|---|---|
| フロントエンド（`src/main/resources/static/`） | 完成（全12画面） | P6 |
| バックエンド（`src/main/java/`） | 完成（仕様書 03 の API すべて） | P8 |
| テスト（`src/test/java/`） | 完成（67件。Service は Mockito、Controller は MockMvc） | P9 |

技術：Java 21 / Spring Boot 4.1.1 / Spring Data JPA（Hibernate 7）/ Spring Security 7 / MySQL 8.4

## 起動の手順（ローカル）

1. MySQL に、データベース `shinsei` とユーザー `bootcamp` を作る（Ch3 の [01-select.md の手順1](../docs/materials/ch03-sql/01-select.md#手順1データベースとユーザーを作る) と同じ）
2. この README と同じフォルダに `application-local.yml` を作り、`bootcamp` のパスワードを書く（Git には記録されない）

   ```yaml
   spring:
     datasource:
       password: （bootcamp ユーザーのパスワード）
   ```

3. 起動する

   ```bash
   ./mvnw spring-boot:run        # Windows は mvnw.cmd spring-boot:run
   ```

4. ブラウザで http://localhost:8080/login.html を開く（サンプルアカウントのパスワードは全員 `password123`）

- 起動のたびに `schema.sql` と `data.sql` が実行され、データは初期状態に戻ります
- **8080 番ポートを別のアプリが使っていると起動できません。** その場合は `--server.port=18080` のように別の番号を指定してください（`./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=18080`）

## Docker で動作確認する（制作環境）

DB のパスワードは、ファイルではなく環境変数（`SPRING_DATASOURCE_PASSWORD`）で渡します。

```bash
docker network create shinsei-net
docker run -d --name shinsei-mysql --network shinsei-net -e MYSQL_ROOT_PASSWORD=<root のパスワード> mysql:8.4
# root で DB とユーザーを作る（ユーザーは 'bootcamp'@'%'。コンテナ間の接続のため）
docker run -d --name shinsei-app --network shinsei-net -p 127.0.0.1:18080:8080 -v "$(pwd)":/w -w /w \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://shinsei-mysql:3306/shinsei -e SPRING_DATASOURCE_PASSWORD=<bootcamp のパスワード> \
  maven:3.9-eclipse-temurin-21 mvn -B -q spring-boot:run
```

## テストの実行

DB は使いません（Repository は Mock、Controller は `@WebMvcTest`）。

```bash
./mvnw test
```

## 構成

パッケージ・クラスの一覧と層の分担は [仕様書 06](../docs/app-spec/06-architecture.md) を参照。
