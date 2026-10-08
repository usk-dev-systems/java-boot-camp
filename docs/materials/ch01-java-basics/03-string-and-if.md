# 03 String と if 文（10/20）

## このテーマの目標

- 文字列（String）をつないだり、長さを調べたり、比べたりできる
- **文字列を比べるときは `==` ではなく `equals` を使う** 理由が分かる
- if 文で、条件によって処理を分けられる
- 比較演算子と論理演算子（`&&`・`||`・`!`）を使える

---

## 1. String の操作

文字列には、便利な操作（メソッド）が用意されています。`変数名.メソッド名()` の形で使います。

| 書き方 | 意味 | 例（`name = "山田 太郎"` のとき） | 結果 |
|---|---|---|---|
| `name.length()` | 文字数 | — | `5` |
| `name.contains(" ")` | 指定した文字を含むか | — | `true` |
| `name.startsWith("山田")` | 指定した文字で始まるか | — | `true` |
| `name.substring(0, 2)` | 0文字目から2文字目の手前まで取り出す | — | `"山田"` |
| `name.replace(" ", "")` | 文字を置き換える | — | `"山田太郎"` |
| `name.isEmpty()` | 空（0文字）か | — | `false` |
| `name.equals("山田 太郎")` | 中身が同じか | — | `true` |

> 文字の位置は **0 から数えます**。1文字目が 0 番目です。プログラムでは「0 から数える」ことがとても多いので、慣れておきましょう。

### サンプル 3-A

```java
String lastName = "山田";
String firstName = "太郎";
String fullName = lastName + " " + firstName;

System.out.println(fullName);
System.out.println(fullName.length());
System.out.println(fullName.contains(" "));
System.out.println(fullName.replace(" ", "　"));  // 半角スペースを全角スペースに
```

### 演習 3-1（10分）

`Ex0301` を作り、メールアドレス `taro.yamada@example.com` について次を表示してください。

1. 文字数
2. `@` を含むか
3. `.com` で終わるか（`endsWith` を使う）
4. `@` より前の部分（ヒント：`indexOf("@")` で `@` の位置が分かる）

## 2. 文字列の比較は equals

```java
String registered = "山田 太郎";
String lastName = "山田";
String input = lastName + " 太郎";   // 実行中に組み立てた文字列

System.out.println(registered.equals(input));  // true（中身が同じ）
System.out.println(registered == input);       // false（中身は同じなのに！）
```

実際に実行して、2行目が `false` になることを確かめてください。
文字列を `==` で比べると、このように中身が同じでも `false` になることがあります。
`==` は「中身が同じか」ではなく「**同じ1つのもの** か」を比べるためです。理由は Ch2 で詳しく学びます。

> **文字列の比較には、必ず `equals` を使う。** これは現場でもよく指摘されるポイントです。

## 3. if 文

条件によって、実行する処理を変えます。

```java
int years = 7;

if (years >= 5) {
    System.out.println("勤続手当の対象です");
}
```

`( )` の中の条件が `true` のときだけ、`{ }` の中が実行されます。

### else と else if

```java
int years = 7;

if (years >= 10) {
    System.out.println("勤続手当 30000円");
} else if (years >= 5) {
    System.out.println("勤続手当 10000円");
} else {
    System.out.println("勤続手当 なし");
}
```

**上から順に** 条件を調べ、最初に `true` になったところだけが実行されます。
`years` が 12 なら、最初の条件で `true` になるので、`else if` は調べません。

### 演習 3-2（10分）

`Ex0302` を作り、変数 `score`（評価点、0〜100 の整数）によって評価を表示してください。

| 点数 | 表示 |
|---|---|
| 80 以上 | `評価: A` |
| 60 以上 80 未満 | `評価: B` |
| 60 未満 | `評価: C` |

### 演習 3-3（5分）：条件を変えて

演習 3-2 の `score` を `80`、`79`、`60`、`59`、`0`、`100` に変えて、**境目** の値で正しく判定できるか確かめてください。
境目の値で確かめることは、テストを書くとき（Ch8）にも大切な考え方です。

## 4. 比較演算子と論理演算子

| 演算子 | 意味 | 例 |
|---|---|---|
| `==` | 等しい（数値の比較） | `years == 5` |
| `!=` | 等しくない | `years != 5` |
| `>` / `>=` | より大きい / 以上 | `years >= 5` |
| `<` / `<=` | より小さい / 以下 | `years < 5` |
| `&&` | かつ（両方 true のとき true） | `years >= 5 && isManager` |
| `\|\|` | または（どちらか true のとき true） | `years >= 10 \|\| isManager` |
| `!` | 否定（true と false を逆にする） | `!isManager` |

### サンプル 3-B

```java
int years = 3;
boolean isManager = true;

if (years >= 5 || isManager) {
    System.out.println("研修Aの対象です");
}
if (years < 5 && !isManager) {
    System.out.println("新人研修の対象です");
}
```

### 演習 3-4（10分）

`Ex0304` を作り、次の条件で「住宅手当の対象かどうか」を表示してください。

- 勤続年数 `years` が 1 年以上 **かつ** 通勤時間 `commuteMinutes` が 60 分以上
- **または** 単身赴任 `isTransferred` が true

いくつかの値の組み合わせで試してください。

### 演習 3-5（10分）

`Ex0305` を作り、入社年月日の文字列 `"2019-04-01"` から年の部分（`"2019"`）を取り出して表示してください。
さらに、取り出した年が `"2020"` と **等しくない** ときに「2020年入社ではありません」と表示してください。

## 5. Git：これまでの記録を見る

```powershell
git log --oneline
```

これまでのコミットが新しい順に表示されます。自分がいつ何をしたかが記録されていることを確かめてください。

## 6. 練習問題

1. （`Ex0306`）社員番号 `"E00123"` について、`E` で始まり、かつ6文字であれば「正しい社員番号です」、そうでなければ「社員番号の形式が違います」と表示してください
2. （`Ex0307`）残業時間 `overtime`（整数）について、45時間を超えたら「上限超過」、36時間を超えたら「注意」、それ以外は「問題なし」と表示してください。境目の値（36、37、45、46）でも確かめること
3. （`Ex0308`）次のコードは「処理を進めます」と表示されるはずですが、何も表示されません。何が問題か考えて直してください

   ```java
   String prefix = "承認";
   String status = prefix + "済み";
   if (status == "承認済み") {
       System.out.println("処理を進めます");
   }
   ```

---

課題：[assignments.md](assignments.md) の **ch01-05** に取り組みましょう。

次へ：[04 switch と for 文](04-switch-and-for.md)
