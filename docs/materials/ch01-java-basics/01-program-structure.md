# 01 プログラムの基本構造と、初めての commit（10/16）

## このテーマの目標

- Java のプログラムがどんな形をしているかを知る
- 画面に文字を表示するプログラムを書いて実行できる
- プログラムが **上から順番に** 実行されることを確かめる
- コンパイルエラーを読んで直せる
- 書いたコードを Git に記録し（commit）、GitHub に送れる（push）

---

## 1. プログラムとは何か

プログラムとは、**コンピュータへの指示書** です。
仕事の手順書と同じで、コンピュータは書かれた指示を **上から順番に、1行ずつ、書かれたとおりに** 実行します。
手順書と違うのは、コンピュータは「気を利かせて」くれないことです。1文字でも間違えると、実行できないか、思ったのと違う動きをします。

Java のプログラムは、次の2段階で動きます。

```
あなたが書くコード（.java ファイル）
        │  ① コンパイル：コンピュータが読める形に変換する。書き方の間違いはここで見つかる
        ▼
変換されたファイル（.class ファイル）
        │  ② 実行：上から順番に指示を実行する
        ▼
結果が画面に表示される
```

IntelliJ では、▶ ボタンを押すと ① と ② が続けて行われます。

## 2. 最初のプログラム

### 準備：パッケージを作る

**パッケージ** は、クラス（Java のファイル）を入れておくフォルダのようなものです。

1. IntelliJ で `practice\java` を開く
2. 左のツリーで `src` → `main` → `java` を右クリック → **New → Package**
3. `bootcamp.ch01` と入力して Enter

> 💡 演習用のパッケージ（`bootcamp.ch01.exercise`）は、あとの演習 1-1 の前に作ります。先に作ると、IntelliJ のツリーでは `bootcamp.ch01.exercise` が1行にまとめて表示され、`bootcamp.ch01` が単独で出てこないため、`Hello` を作る場所を間違えやすくなります。

### サンプル 1-A：Hello World

1. `bootcamp.ch01` を右クリック → **New → Java Class** → 名前に `Hello` と入力して Enter
2. 次のように **手で打ち込む**（1行目の `package` は自動で入っています）

```java
package bootcamp.ch01;

public class Hello {

    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

3. `main` の行の左にある ▶ → **Run 'Hello.main()'**

✅ 画面下に `Hello, World!` と表示されれば成功です。

### プログラムの形を読む

| 部分 | 意味 | 今の理解 |
|---|---|---|
| `package bootcamp.ch01;` | このファイルがどのパッケージに入っているか | 自動で入るので、そのままでよい |
| `public class Hello { ... }` | `Hello` という名前のクラス。**ファイル名と同じ名前** にする決まり | プログラムを入れる箱 |
| `public static void main(String[] args) { ... }` | **main メソッド**。プログラムはここから実行が始まる | 「ここから始める」という決まった書き方。意味は Ch2 で分かる |
| `System.out.println("...");` | `"` で囲んだ文字を画面に表示して、改行する | 表示の命令 |
| `;`（セミコロン） | 1つの命令の終わり | 日本語の「。」 |
| `{ }`（波かっこ） | まとまりの始まりと終わり | 必ず対になる |

> 💡 `public static void main(String[] args)` は、今は「おまじない」として覚えてかまいません。IntelliJ では `main` と打って Tab キーを押すと自動で書いてくれます。

### 演習 1-1（5分）

演習用のパッケージを作ります。`src` → `main` → `java` を右クリック → **New → Package** で `bootcamp.ch01.exercise` と入力して Enter。

`bootcamp.ch01.exercise` に `Ex0101` というクラスを作り、次の3行を表示してください。

```
おはようございます
今日から Java の学習を始めます
よろしくお願いします
```

### 演習 1-2（5分）：上から順番に実行されることを確かめる

演習 1-1 の3行の `println` の順番を入れ替えて、表示の順番が変わることを確かめてください。

### 演習 1-3（5分）：print と println の違い

`System.out.print("...")`（`ln` がない）を使うと何が変わるか、試してください。
次のように表示するには、`print` と `println` をどう組み合わせればよいでしょうか。

```
山田 太郎
人事部
```

ただし、1行目は `print("山田 ")` と `print("太郎")` に分けて書いてください。

## 3. コメント

`//` から行の終わりまでは **コメント** で、プログラムとしては無視されます。人間向けのメモです。

```java
// この行は実行されない
System.out.println("表示される"); // 行の途中からでも書ける
```

複数行にわたる場合は `/*` と `*/` で囲みます。

### 演習 1-4（5分）

演習 1-1 の2行目の先頭に `//` を付けて実行し、その行が表示されなくなることを確かめてください。
（IntelliJ では、行を選んで `Ctrl + /` を押すと、コメントにしたり戻したりできます）

## 4. コンパイルエラーを読む

書き方を間違えると、実行の前の「コンパイル」の段階でエラーになります。これを **コンパイルエラー** といいます。
エラーは怖いものではありません。**どこが・なぜ間違っているかを教えてくれるメッセージ** です。

### 演習 1-5（15分）：わざとエラーを起こす

`Hello` クラスを、次のように1か所ずつ壊して実行し、表示されるメッセージを読んでください。**1つ試したら元に戻してから** 次を試します。

| # | 壊し方 | 表示されるメッセージ（例） | 意味 |
|---|---|---|---|
| 1 | 最後の `;` を消す | `';' expected` | `;` が必要です |
| 2 | `println` を `printn` にする | `cannot find symbol` | そんな名前のものは見つかりません |
| 3 | 閉じる `"` を消す | `unclosed string literal` | 文字列が閉じられていません |
| 4 | 最後の `}` を消す | `reached end of file while parsing` | `}` が足りないままファイルが終わりました |
| 5 | `System` を `system` にする | `package system does not exist` | 大文字と小文字は区別されます |

メッセージには **行番号** も書かれています。メッセージをクリックすると、その行に移動できます。

> 💡 IntelliJ は、実行する前から間違いに **赤い波線** を付けてくれます。波線にマウスを乗せると、同じメッセージが読めます。

## 5. Git：初めての commit と push

コードを書いたら、Git に記録します。今日から毎日行う作業です。

### 5-1. 状態を確かめる：git status

ターミナルを開き、リポジトリのフォルダで次を実行します。

```powershell
cd C:\dev\java-bootcamp-learner
git status
```

`Untracked files:`（まだ記録の対象になっていないファイル）の下に、作った `Hello.java` などが赤い文字で表示されます。

> IntelliJ の画面下にある **Terminal** タブでも、同じようにコマンドを実行できます。開いているフォルダが `practice\java` の場合は、`cd C:\dev\java-bootcamp-learner` で移動してから実行してください。

### 5-2. 記録する対象を選ぶ：git add

```powershell
git add practice/java/src/main/java/bootcamp/ch01/Hello.java
git status
```

`Changes to be committed:` の下に、緑の文字で `Hello.java` が表示されます。
「次の記録（commit）に含めるもの」として選ばれた状態です。

### 5-3. 記録する：git commit

```powershell
git commit -m "ch01-01: Hello World を表示するプログラムを追加"
```

`-m` の後ろの文字は **コミットメッセージ** です。何をしたかを書きます（書き方は [Git の使い方のルール](../rules/git-workflow.md) を参照）。

### 5-4. GitHub に送る：git push

```powershell
git push -u origin ch01-java-basics
```

`-u origin ch01-java-basics` は、「このブランチは GitHub の `ch01-java-basics` に送る」という設定です。**初回だけ** 必要で、2回目からは `git push` だけで送れます。

ブラウザで GitHub の自分のリポジトリを開き、ブランチを `ch01-java-basics` に切り替えて、`Hello.java` が見えることを確かめてください。

### 5-5. 変更した内容を確かめる：git diff

`Hello.java` の表示する文字を少し変えて保存し、次を実行します。

```powershell
git diff
```

`-` の行が変更前、`+` の行が変更後です。**commit する前に、何を記録しようとしているかを必ず確かめる** 習慣をつけましょう。
確かめたら、元に戻すか、そのまま commit してかまいません。

### 演習 1-6（10分）：一連の流れを自分でやる

演習 1-1〜1-5 で作ったファイルを、`git status` → `git add` → `git commit` → `git push` の流れで記録してください。
フォルダごとまとめて選ぶこともできます。

```powershell
git add practice/java/src/main/java/bootcamp/ch01/exercise
```

## 6. 練習問題

1. 自分の所属部署と名前を、次の形で表示するプログラムを書いてください（クラス名：`Ex0107`）

   ```
   【所属】人事部
   【氏名】山田 太郎
   ```

2. 次のコードには間違いが3つあります。エラーメッセージを手がかりに直してください（クラス名：`Ex0108`）

   ```java
   public class Ex0108 {
       public static void main(String[] args) {
           System.out.println("1行目")
           System.out.printn("2行目");
           system.out.println("3行目");
       }
   }
   ```

3. 次の表示になるプログラムを、`println` を **1回も使わず** に書いてください。ヒント：`"\n"` は改行を表します（クラス名：`Ex0109`）

   ```
   A
   B
   ```

---

課題：[assignments.md](assignments.md) の **ch01-01** と **ch01-02** に取り組みましょう。

次へ：[02 変数・データ型・演算子](02-variables.md)
