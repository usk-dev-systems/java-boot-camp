package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-09 処理をメソッドにまとめる")
class Ch0109PayrollMethodsTest {

    private static final String CLASS_NAME = "bootcamp.ch01.PayrollMethods";

    @Test
    @DisplayName("monthlySalary：基本給と手当の合計を返す")
    void monthlySalary() {
        assertEquals(300000, call("monthlySalary", new Class<?>[] {int.class, int.class}, 280000, 20000));
        assertEquals(250000, call("monthlySalary", new Class<?>[] {int.class, int.class}, 250000, 0));
    }

    @Test
    @DisplayName("allowanceByYears：勤続年数の境目（5年・10年）で手当が変わる")
    void allowanceByYears() {
        assertEquals(0, call("allowanceByYears", new Class<?>[] {int.class}, 0), "勤続0年");
        assertEquals(0, call("allowanceByYears", new Class<?>[] {int.class}, 4), "勤続4年");
        assertEquals(10000, call("allowanceByYears", new Class<?>[] {int.class}, 5), "勤続5年");
        assertEquals(10000, call("allowanceByYears", new Class<?>[] {int.class}, 9), "勤続9年");
        assertEquals(30000, call("allowanceByYears", new Class<?>[] {int.class}, 10), "勤続10年");
        assertEquals(30000, call("allowanceByYears", new Class<?>[] {int.class}, 25), "勤続25年");
    }

    @Test
    @DisplayName("allowanceByGrade：等級ごとの役職手当を返す（A・B・C 以外は 0）")
    void allowanceByGrade() {
        assertEquals(50000, call("allowanceByGrade", new Class<?>[] {String.class}, "A"), "等級A");
        assertEquals(30000, call("allowanceByGrade", new Class<?>[] {String.class}, "B"), "等級B");
        assertEquals(10000, call("allowanceByGrade", new Class<?>[] {String.class}, "C"), "等級C");
        assertEquals(0, call("allowanceByGrade", new Class<?>[] {String.class}, "D"), "等級D");
    }

    @Test
    @DisplayName("formatMinutes：分を「〇時間〇分」の文字列にする")
    void formatMinutes() {
        assertEquals("42時間10分", call("formatMinutes", new Class<?>[] {int.class}, 2530));
        assertEquals("1時間0分", call("formatMinutes", new Class<?>[] {int.class}, 60));
        assertEquals("0時間59分", call("formatMinutes", new Class<?>[] {int.class}, 59));
    }

    @Test
    @DisplayName("total と average：配列の合計と平均を返す")
    void totalAndAverage() {
        int[] hours = {8, 9, 7, 10, 8};
        assertEquals(42, call("total", new Class<?>[] {int[].class}, (Object) hours));
        assertEquals(8.4, (double) call("average", new Class<?>[] {int[].class}, (Object) hours), 0.0001);
        int[] twoDays = {7, 8};
        assertEquals(15, call("total", new Class<?>[] {int[].class}, (Object) twoDays));
        assertEquals(7.5, (double) call("average", new Class<?>[] {int[].class}, (Object) twoDays), 0.0001);
    }

    @Test
    @DisplayName("overtimeHours：週40時間を超えた分の合計を返す")
    void overtimeHours() {
        assertEquals(7, call("overtimeHours", new Class<?>[] {int[].class}, (Object) new int[] {42, 45, 38, 40}));
        assertEquals(0, call("overtimeHours", new Class<?>[] {int[].class}, (Object) new int[] {40, 40, 39}));
    }

    private Object call(String methodName, Class<?>[] parameterTypes, Object... args) {
        return Checker.callStatic(CLASS_NAME, methodName, parameterTypes, args);
    }
}
