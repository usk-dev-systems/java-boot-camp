# 06 List・Map・enum（11/2）

## このテーマの目標

- List で、数が決まっていないデータを集められる
- 拡張 for 文で、List の中身を順に処理できる
- Map で、「キー → 値」の組を管理できる（部署ごとの人数など）
- ジェネリクス（`List<Employee>` の `<>` の部分）を読める
- enum で、決まった選択肢（申請の状態など）を表せる

---

## 1. List

配列は、作るときに個数を決める必要がありました。社員名簿のように **後から増えるもの** には、**List** を使います。

### サンプル 6-A

```java
import java.util.ArrayList;
import java.util.List;

List<String> names = new ArrayList<>();
names.add("山田 太郎");
names.add("佐藤 花子");
names.add("鈴木 一郎");

System.out.println(names.size());      // 3
System.out.println(names.get(0));      // 山田 太郎（番号は 0 から）
System.out.println(names.contains("佐藤 花子"));   // true
names.remove("佐藤 花子");
System.out.println(names);             // [山田 太郎, 鈴木 一郎]
```

| 書き方 | 意味 |
|---|---|
| `List<String>` | String を入れる List。`< >` の中に、入れるものの型を書く（**ジェネリクス**） |
| `new ArrayList<>()` | 空の List を作る。`< >` の中は省略できる |
| `add(値)` | 最後に追加する |
| `get(番号)` | 番号の位置の値を取り出す |
| `size()` | 入っている数（配列の `length` にあたる） |
| `contains(値)` / `remove(値)` | 含まれているか / 取り除く |

> `List` は interface で、`ArrayList` はそれを実装したクラスです（04 で学んだ形）。変数の型は `List` にしておくのが一般的です。

### 拡張 for 文

List や配列の中身を、先頭から順に1つずつ取り出すときは、**拡張 for 文** が便利です。

```java
for (String name : names) {
    System.out.println(name + "さん");
}
```

「`names` の中身を1つずつ `name` に入れて、くり返す」という意味です。番号が必要ない場合は、Ch1 の for 文よりこちらの方が読みやすく、現場でもこちらが多く使われます。

### 演習 6-1（15分）

`List<Employee>` に、正社員・契約社員を4人追加し、拡張 for 文で全員の自己紹介と支給額を表示してください。続けて、支給額の合計も表示します。

### 演習 6-2（10分）：絞り込み

演習 6-1 の List から、支給額が 300000円 以上の社員だけを集めた **新しい List** を作り、表示してください。

```java
List<Employee> highEarners = new ArrayList<>();
for (Employee employee : employees) {
    if (/* 条件 */) {
        highEarners.add(employee);
    }
}
```

「空の List を用意して、条件に合うものだけ add する」形は、とてもよく使います。

### ジェネリクスを読む

現場のコードでは、次のような型をよく見ます。今は **読めれば** 十分です。

| 型 | 読み方 |
|---|---|
| `List<Employee>` | Employee の List |
| `Map<String, Integer>` | キーが String、値が Integer の Map |
| `List<List<String>>` | 「String の List」の List |
| `Optional<Employee>` | Employee が入っているかもしれない入れ物（08 で学ぶ） |

> `< >` の中には、`int` や `double` などの基本の型は書けません。代わりに `Integer`・`Double` を使います（自動で変換されるので、使うときは `int` のように扱えます）。

## 2. Map

**「キー → 値」の組** を管理するときは **Map** を使います。社員番号 → 社員、部署名 → 人数、などです。

### サンプル 6-B

```java
import java.util.HashMap;
import java.util.Map;

Map<String, Integer> headcount = new HashMap<>();
headcount.put("人事部", 2);
headcount.put("開発部", 5);

System.out.println(headcount.get("開発部"));      // 5
System.out.println(headcount.get("営業部"));      // null（キーがない）
System.out.println(headcount.containsKey("人事部"));   // true

headcount.put("開発部", 6);   // 同じキーで put すると、上書きされる

for (String department : headcount.keySet()) {
    System.out.println(department + ": " + headcount.get(department) + "人");
}
```

| 書き方 | 意味 |
|---|---|
| `put(キー, 値)` | 組を追加する（同じキーがあれば上書き） |
| `get(キー)` | キーに対応する値を取り出す。なければ `null` |
| `getOrDefault(キー, 初期値)` | キーがなければ初期値を返す |
| `containsKey(キー)` | キーがあるか |
| `keySet()` | キーの一覧 |

> ⚠️ `HashMap` は、**取り出す順番が決まっていません**（追加した順とは限らない）。順番が大事なときは、表示する順番を別に決めておくか、`LinkedHashMap`（追加した順を保つ）を使います。

### サンプル 6-C：数える

部署ごとの人数を数える、よく使う形です。

```java
Map<String, Integer> counts = new HashMap<>();
for (Employee employee : employees) {
    String name = employee.getDepartment().getName();
    counts.put(name, counts.getOrDefault(name, 0) + 1);
}
```

「今の数（なければ 0）に 1 を足して、入れ直す」をくり返します。

### 演習 6-3（15分）

申請者の名前の List（`["山田 太郎", "佐藤 花子", "山田 太郎", "鈴木 一郎", "山田 太郎"]`）から、申請者ごとの件数を Map で数えて表示してください。05 の練習問題2と比べて、どれだけ簡単になったかを確かめてください。

### Set（紹介）

**重複を許さない** 集まりには **Set** を使います。`Set<String> set = new HashSet<>();` に同じ値を2回 add しても、1つしか入りません。「申請したことがある人の一覧（重複なし）」などに使います。

## 3. enum

申請の状態は「申請中」「承認済み」「却下」の3つだけです。これを String で表すと、`"承認済"` `"承認ずみ"` のような打ち間違いを防げません。
**決まった選択肢しかない値** は **enum（列挙型）** で表します。

### サンプル 6-D

```java
public enum RequestStatus {
    APPLIED,
    APPROVED,
    REJECTED
}
```

```java
RequestStatus status = RequestStatus.APPROVED;

if (status == RequestStatus.APPROVED) {      // enum は == で比べてよい
    System.out.println("承認済みです");
}

switch (status) {
    case APPLIED:
        System.out.println("申請中");
        break;
    case APPROVED:
        System.out.println("承認済み");
        break;
    case REJECTED:
        System.out.println("却下");
        break;
}
```

- `RequestStatus.APPROVD` のように打ち間違えると、**コンパイルエラー** で気づけます
- enum の値は1つしか存在しないので、`==` で比べてかまいません（文字列との違いに注意）

### フィールドを持つ enum

画面に表示する日本語の名前などを、enum に持たせることもできます。現場のコードでよく見る形です。

```java
public enum RequestStatus {

    APPLIED("申請中"),
    APPROVED("承認済み"),
    REJECTED("却下");

    private final String label;

    RequestStatus(String label) {   // enum のコンストラクタ（public は付けない）
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
```

```java
System.out.println(RequestStatus.APPROVED.getLabel());   // 承認済み
```

### 演習 6-4（10分）

`exercise` パッケージに、雇用区分を表す enum `EmploymentType`（`FULL_TIME("正社員")`、`CONTRACT("契約社員")`、`PART_TIME("パート")`）を作り、`EmploymentType.values()` で全部の表示名を表示してください。

## 4. 練習問題

1. 社員番号 → 社員 の Map（`Map<String, Employee>`）を作り、社員番号 `"E002"` の社員の名前を表示してください。存在しない社員番号を指定すると何が返ってくるかも確かめます
2. 部署名ごとの **支給額の合計** を Map で求めて表示してください
3. 次のコードの問題点を説明してください

   ```java
   List<Employee> employees = new ArrayList<>();
   Employee first = employees.get(0);
   ```

---

課題：[assignments.md](assignments.md) の **ch02-06** に取り組みましょう。

次へ：[07 例外と null](07-exception-and-null.md)
