package bootcamp.ch00;

/**
 * Ch0 の環境構築の確認用プログラム。
 * 中身はまだ理解しなくてよい（Ch1 で学ぶ）。実行して OK と表示されれば準備完了。
 */
public class EnvCheck {

    public static void main(String[] args) {
        System.out.println("Java のバージョン: " + System.getProperty("java.version"));

        // 教材のコードは Java 21 を前提に書くため、21 以外で動いていたら気づけるようにする
        if (Runtime.version().feature() == 21) {
            System.out.println("OK: Java 21 で動いています。環境の準備ができました。");
        } else {
            System.out.println("NG: Java 21 ではありません。Ch0 の errors.md の「IntelliJ」と 05 の 5-3 を確認してください。");
        }
    }
}
