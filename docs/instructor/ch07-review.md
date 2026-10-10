# 講師ガイド：Ch7 レビュー観点とよくある誤答

学習者には見せない資料です。模範解答は [answers/ch07](../../answers/ch07/README.md) にあります。

## 1. 配付について

- 12/2（水）に、教材 `docs/ch07-security/` と、**認証の部品（S7-delta）**（`pom.xml`、`security/LoginUser.java`・`LoginUserDetailsService.java`・`JsonAuthenticationHandlers.java`）を、1つの配付 PR で届ける（[配付ガイド](delivery-guide.md)）
- `pom.xml` は上書きされる。学習者が pom.xml を自分で変えていた場合（ライブラリを足した、など）は conflict になる。PR の画面で確かめ、conflict があれば講師が配付のブランチで解消する
- **配付の PR をマージするのは、学習者の ch06-06 の PR がマージされた後にする**。学習者が作業中のブランチに develop を取り込むと、そのブランチでいきなりログインが必要になり、混乱するため
- 取り込んだ直後は、画面を開くと Spring Security の標準のログイン画面（「Please sign in」）に移り、API は 401 になる。これは想定どおりで、Ch7 の出発点。学習者に「最初は全部締め出されます」と伝えておく。テスト（13件）は、取り込んだ後もそのまま通る（Controller のテストは `addFilters = false` のため）

## 2. 12/3 の注意

- **`csrf.disable()` を書いていないか、必ず確かめる**。インターネットの記事（特に古いもの）には、`csrf().disable()` が頻繁に出てくる。書いていたら `[must]`。CSRF の説明（03 の 5）を先に読ませてもよい
- curl の手順（Cookie のファイルとトークン）は、PowerShell に慣れていないとつまずく。15分止まっていたら、画面と開発者ツールでの確認を優先させ、curl は講師が画面共有で一緒に1回やる
- Cookie のファイル（`$env:TEMP\shinsei-cookies.txt`）をリポジトリの中に作ってコミットしていないか確かめる（セッション ID が入っている）

## 3. 見るところ

| 課題 | 観点 | この時期の基準 |
|---|---|---|
| ch07-01 | 設定 | 02 の仕様どおり。`csrf.spa()` がある。`csrf.disable()` がない |
| | `/api/me` | `LoginUser` をそのまま返していない（`EmployeeResponse` を返す） |
| | 説明 | `authorizeHttpRequests` の各行を説明できている |
| ch07-02 | 権限 | 細かい決まりが上。更新の URL（`/**`）も含む。DELETE も含む |
| | 403 | `GlobalExceptionHandler` の import が `org.springframework.security.access` |
| | 説明 | 画面とサーバーの両方で守る理由を書けている |
| ch07-03 | 理解 | 1 の流れに、Cookie とトークンが出てくる。6 の CSRF を自分の言葉で書けている |

## 4. 週次レビュー・チェックポイント2（12/4）

ch07-02 の SecurityConfig を画面に出して、説明してもらう。

| 質問 | 確かめたいこと |
|---|---|
| 鈴木さんが部署を削除しようとしたとき、どこで止まる？ Controller は呼ばれる？ | フィルターが Controller の前にいること |
| `/api/**` の行を一番上に移すと、どうなる？ | 順番 |
| 401 と 403 の違いは？ | 認証と認可 |
| `csrf.disable()` と書くと、何が起きる？ | CSRF の理解 |

**チェックポイント2**（全体設計 §22）として、Ch5〜Ch7 の進み具合を確かめ、Ch8 以降の計画を見直す。

| 状況 | 判断の目安 |
|---|---|
| ch07-02 まで終わっている | 予定どおり Ch8 へ |
| ch06-06 か ch07-01 が終わっていない | 12/5〜6 の土日のバッファで終わらせる。それでも終わらなければ、Ch8 の ch08 の推奨・発展を外す |
| Ch6 の途中 | 講師とオーナーで相談。Ch9 の不具合のシナリオの数を減らし、Ch10 の推奨（F15〜F17）を外す |

## 5. よくある誤答・つまずき

| 課題 | よくある誤答・つまずき | 気づかせ方 |
|---|---|---|
| ch07-01 | `csrf(csrf -> csrf.disable())` で動かす | `[must]`。03 の 5 を読ませる |
| ch07-01 | `/*.html` の `permitAll()` がなく、画面が 401 の JSON になる | errors.md |
| ch07-01 | `/api/login` の Controller を自分で作ろうとする | Spring Security が受け付けることを説明する。作ると、そちらは呼ばれない |
| ch07-01 | `/api/me` で `LoginUser` をそのまま返す | パスワードのハッシュが JSON に出ないか確かめさせる（`getPassword()` が JSON になる） |
| ch07-01 | `WebSecurityConfigurerAdapter` を継承しようとする（古い記事） | 付録A の 5 |
| ch07-02 | `/api/**` を上に書いて、誰でも登録できる | 演習 2-2 |
| ch07-02 | `/api/departments` だけ書いて、`/update` と DELETE が漏れる | 演習 2-1 の 3・4 |
| ch07-02 | `hasRole("ROLE_ADMIN")` と書いて起動のエラー | `hasRole` は `ROLE_` を自動で付ける。`hasAuthority("ROLE_ADMIN")` と同じ意味 |
| ch07-02 | `java.nio.file.AccessDeniedException` を import する | IntelliJ の候補の選び間違い。errors.md |
| curl | ログインの後にトークンを取り出し直さず、403 | errors.md の「ロールは正しいのに 403」 |

## 6. 遅れているとき

- **ch07-04（発展）は飛ばしてよい**
- curl での確認は、画面と開発者ツールでの確認に置き換えてよい（演習 2-1 の 2〜6 は、ADMIN と EMPLOYEE で画面を操作して、403 のメッセージが出ることで代える。EMPLOYEE には登録の欄が出ないので、開発者ツールの Console で `Api.post("/api/departments", {code: "D05", name: "総務部"})` を実行させる）
- ch07-03 は、2 の質問だけでもよい
