package bootcamp.check;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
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

    /** クラスを名前で探す。見つからなければ分かりやすいメッセージで失敗させる。 */
    public static Class<?> findClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            return fail("クラス " + className + " が見つかりません。課題文のとおりのパッケージ名・クラス名で作ってください。");
        }
    }

    /** コンストラクタを呼んでインスタンスを作る。 */
    public static Object create(String className, Class<?>[] parameterTypes, Object... args) {
        Constructor<?> constructor = findConstructor(className, parameterTypes);
        try {
            return constructor.newInstance(args);
        } catch (InvocationTargetException e) {
            return fail(className + " のコンストラクタでエラーが起きました: " + e.getCause(), e.getCause());
        } catch (ReflectiveOperationException e) {
            return fail(className + " のインスタンスを作れません。クラスとコンストラクタが public か確認してください。", e);
        }
    }

    /** コンストラクタを呼び、例外が投げられることを確かめて、その例外を返す。 */
    public static Throwable thrownByCreate(String className, Class<?>[] parameterTypes, Object... args) {
        Constructor<?> constructor = findConstructor(className, parameterTypes);
        try {
            constructor.newInstance(args);
        } catch (InvocationTargetException e) {
            return e.getCause();
        } catch (ReflectiveOperationException e) {
            return fail(className + " のインスタンスを作れません。クラスとコンストラクタが public か確認してください。", e);
        }
        return fail(className + " のコンストラクタで例外が投げられませんでした。課題文の条件を確認してください。");
    }

    /** インスタンスのメソッドを呼び出し、戻り値を返す（親クラスから受け継いだメソッドも呼べる）。 */
    public static Object call(Object target, String methodName, Class<?>[] parameterTypes, Object... args) {
        Method method = findMethod(target.getClass(), methodName, parameterTypes);
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            return fail(methodName + " の実行中にエラーが起きました: " + e.getCause(), e.getCause());
        } catch (IllegalAccessException e) {
            return fail(methodName + " を呼び出せません。public になっているか確認してください。", e);
        }
    }

    /** 引数なしのメソッドを呼び出す（getter などの呼び出しを短く書くため）。 */
    public static Object call(Object target, String methodName) {
        return call(target, methodName, new Class<?>[0]);
    }

    /** インスタンスのメソッドを呼び、例外が投げられることを確かめて、その例外を返す。 */
    public static Throwable thrownByCall(Object target, String methodName, Class<?>[] parameterTypes, Object... args) {
        Method method = findMethod(target.getClass(), methodName, parameterTypes);
        try {
            method.invoke(target, args);
        } catch (InvocationTargetException e) {
            return e.getCause();
        } catch (IllegalAccessException e) {
            return fail(methodName + " を呼び出せません。public になっているか確認してください。", e);
        }
        return fail(methodName + " で例外が投げられませんでした。課題文の条件を確認してください。");
    }

    /** static 以外のフィールドがすべて private であることを確かめる（カプセル化の確認）。 */
    public static void assertFieldsArePrivate(String className) {
        Class<?> target = findClass(className);
        for (Field field : target.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                continue;
            }
            if (!Modifier.isPrivate(field.getModifiers())) {
                fail(className + " のフィールド " + field.getName() + " が private になっていません。");
            }
        }
    }

    private static Constructor<?> findConstructor(String className, Class<?>[] parameterTypes) {
        Class<?> target = findClass(className);
        try {
            return target.getConstructor(parameterTypes);
        } catch (NoSuchMethodException e) {
            return fail(className + " に public なコンストラクタ " + target.getSimpleName() + "(" + describe(parameterTypes)
                    + ") がありません。引数の型と順番が課題文と同じか確認してください。");
        }
    }

    private static Method findMethod(Class<?> target, String methodName, Class<?>[] parameterTypes) {
        try {
            return target.getMethod(methodName, parameterTypes);
        } catch (NoSuchMethodException e) {
            return fail(target.getSimpleName() + " に public なメソッド " + methodName + "(" + describe(parameterTypes)
                    + ") がありません。メソッド名と引数の型が課題文と同じか確認してください。");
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
