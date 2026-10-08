# 04 interface と多態性（10/29）

## このテーマの目標

- interface を作り、クラスで実装（`implements`）できる
- interface の型で、種類の違うインスタンスを同じように扱える（多態性）
- 「なぜ interface を使うのか」を自分の言葉で説明できる

---

## 1. interface ＝ 「できること」の約束

経費申請と休暇申請を考えます。どちらも「申請」ですが、中身はまったく違います。

| | 経費申請 | 休暇申請 |
|---|---|---|
| 持っている情報 | 申請者・用途・金額 | 申請者・日数 |
| 上長の承認が必要か | 金額が 30000円 以上なら必要 | 日数が 3日 以上なら必要 |

共通のフィールドはほとんどありませんが、**どちらも「上長の承認が必要か」を答えられる** という点は同じです。
このような「**この種類のものなら、これができる**」という約束を表すのが **interface** です。

| Java | たとえ |
|---|---|
| **interface** | 申請書類の **共通ルール**（「どの申請書にも、承認が必要かどうかの欄がある」） |
| **implements** | 「この申請書は、共通ルールに従っています」という宣言 |

### サンプル 4-A：interface を作る

`exercise` パッケージで、New → Java Class → 種類で **Interface** を選んで作ります。

```java
public interface Request {

    boolean requiresManagerApproval();   // 中身は書かない。「このメソッドがある」という約束だけ

    String summary();
}
```

### サンプル 4-B：interface を実装する

```java
public class ExpenseRequest implements Request {

    private final String purpose;
    private final int amount;

    public ExpenseRequest(String purpose, int amount) {
        this.purpose = purpose;
        this.amount = amount;
    }

    @Override
    public boolean requiresManagerApproval() {
        return amount >= 30000;
    }

    @Override
    public String summary() {
        return "経費申請: " + purpose + " " + amount + "円";
    }
}
```

- `implements Request` と書くと、Request のメソッドを **すべて** 書かないとコンパイルエラーになります（約束を守らせる）
- interface のメソッドを書くときも `@Override` を付けます

### 演習 4-1（15分）

サンプル 4-A・4-B を作り、さらに `LeaveRequest`（休暇申請：日数 `days` を持つ。3日以上なら承認が必要）を作ってください。

## 2. 多態性：同じ呼び方で、違う動き

### サンプル 4-C

```java
Request[] requests = {
    new ExpenseRequest("交通費", 12000),
    new ExpenseRequest("出張費", 85000),
    new LeaveRequest(2),
    new LeaveRequest(5)
};

for (int i = 0; i < requests.length; i++) {
    if (requests[i].requiresManagerApproval()) {
        System.out.println("要承認: " + requests[i].summary());
    }
}
```

for 文の中では、**経費申請か休暇申請かを一切気にしていません**。`requiresManagerApproval()` を呼べば、それぞれのクラスが自分のルールで答えてくれます。

これが **多態性（ポリモーフィズム）** です。

### なぜうれしいのか

来月、新しく「備品購入申請」が増えることになったとします。

- interface を使っていない場合：申請を扱うすべての場所に `if (経費なら) … else if (休暇なら) … else if (備品なら) …` を追加する必要がある
- interface を使っている場合：`PurchaseRequest implements Request` を **1つ作るだけ**。サンプル 4-C の for 文は1文字も変えなくてよい

**「種類が増えても、使う側のコードを変えなくてよい」** のが interface の一番の利点です。

> Spring Boot では、データベースを扱う `Repository` が interface で書かれています（Ch5）。「中身の実装は Spring が用意し、使う側は interface のメソッドを呼ぶだけ」という形です。今日の考え方がそのまま使われています。

### 演習 4-2（15分）：種類を増やす

`PurchaseRequest`（備品購入申請：品名・個数・単価を持つ。合計金額が 50000円 以上なら承認が必要）を作り、サンプル 4-C の配列に追加してください。
for 文を **変えずに** 正しく動くことを確かめてください。

### 演習 4-3（10分）：interface の型で受け取るメソッド

`public static int countRequiringApproval(Request[] requests)`（承認が必要な申請の数を返す）を作ってください。
このメソッドに、経費・休暇・備品が混ざった配列を渡せることを確かめてください。

## 3. instanceof（読めればよい）

どうしても種類によって処理を変えたいときは、`instanceof` で調べられます。

```java
if (request instanceof ExpenseRequest expense) {
    System.out.println("金額: " + expense.getAmount());
}
```

ただし、`instanceof` での分岐が増えるのは、interface をうまく使えていないサインであることが多いです。現場で見かけたら読めれば十分です。

## 4. 継承と interface の使い分け

| | 継承（extends） | interface（implements） |
|---|---|---|
| 表すもの | 「〇〇の一種である」（正社員は社員の一種） | 「〇〇ができる」（承認が必要か答えられる） |
| 受け継ぐもの | フィールドとメソッドの中身 | メソッドの約束だけ |
| いくつ付けられるか | 1つだけ | いくつでも（`implements A, B`） |

## 5. 練習問題

1. `Request` に `String getApplicantName()` を追加すると、どのクラスがコンパイルエラーになるか予想してから試し、すべて直してください
2. （`exercise` パッケージ）「社員に通知を送る」機能を考えます。`Notifier` interface（メソッド `void send(String message)`）と、それを実装する `EmailNotifier`（`メール送信: 〜` と表示）と `ChatNotifier`（`チャット送信: 〜` と表示）を作り、`Notifier` 型の配列で両方に送ってください
3. 次の文のうち、正しいものを選び、理由を説明してください
   - A：interface は `new` でインスタンスを作れる
   - B：interface の型の変数に、それを実装したクラスのインスタンスを入れられる
   - C：1つのクラスは interface を1つしか実装できない

---

課題：[assignments.md](assignments.md) の **ch02-04** に取り組みましょう。

次へ：[05 パッケージと、複数のクラスを組み合わせる](05-package-and-classes.md)
