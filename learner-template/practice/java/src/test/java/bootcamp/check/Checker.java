package bootcamp.check;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;

/**
 * 課題の自動チェック用の道具。
 *
 * 学習者がまだ作っていないクラスをテストから直接書くと、テスト全体がコンパイルできなくなる。
 * そのため、クラスやメソッドは名前から実行時に探し、見つからなければ分かりやすいメッセージで失敗させる。
 */
public final class Checker {

    private Checker() {
    }

    /** main メソッドを実行し、画面に表示された内容を返す（改行は \n にそろえ、末尾の空白は取り除く）。 */
    public static String runMain(String className) {
        Class<?> target = findClass(className);
        Method main;
        try {
            main = target.getMethod("main", String[].class);
        } catch (NoSuchMethodException e) {
            return fail(className + " に public static void main(String[] args) がありません。");
        }

        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            main.invoke(null, (Object) new String[0]);
        } catch (InvocationTargetException e) {
            return fail(className + " の実行中にエラーが起きました: " + e.getCause(), e.getCause());
        } catch (IllegalAccessException e) {
            return fail(className + " の main メソッドを実行できません。public になっているか確認してください。", e);
        } finally {
            System.setOut(original);
        }
        return normalize(buffer.toString(StandardCharsets.UTF_8));
    }

    /** static メソッドを呼び出し、戻り値を返す。 */
    public static Object callStatic(String className, String methodName, Class<?>[] parameterTypes, Object... args) {
        Class<?> target = findClass(className);
        Method method;
        try {
            method = target.getMethod(methodName, parameterTypes);
        } catch (NoSuchMethodException e) {
            return fail(className + " に public static メソッド " + methodName + "(" + describe(parameterTypes)
                    + ") がありません。メソッド名と引数の型が課題文と同じか確認してください。");
        }
        if (!Modifier.isStatic(method.getModifiers())) {
            return fail(methodName + " に static が付いていません。課題文のとおり public static で作ってください。");
        }
        try {
            return method.invoke(null, args);
        } catch (InvocationTargetException e) {
            return fail(methodName + " の実行中にエラーが起きました: " + e.getCause(), e.getCause());
        } catch (IllegalAccessException e) {
            return fail(methodName + " を呼び出せません。public になっているか確認してください。", e);
        }
    }

    private static Class<?> findClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            return fail("クラス " + className + " が見つかりません。課題文のとおりのパッケージ名・クラス名で作ってください。");
        }
    }

    private static String describe(Class<?>[] types) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < types.length; i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(types[i].getSimpleName());
        }
        return text.toString();
    }

    private static String normalize(String text) {
        return text.replace("\r\n", "\n").stripTrailing();
    }
}
