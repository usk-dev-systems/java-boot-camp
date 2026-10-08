package bootcamp.ch02;

import static bootcamp.ch02.Ch02Objects.department;
import static bootcamp.ch02.Ch02Objects.directory;
import static bootcamp.ch02.Ch02Objects.employee;
import static bootcamp.ch02.Ch02Objects.type;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch02-07 不正な値を受け付けない（例外）")
class Ch0207ExceptionTest {

    @Test
    @DisplayName("氏名が空なら IllegalArgumentException（メッセージ：氏名は必須です）")
    void blank_name() {
        Throwable thrown = Checker.thrownByCreate("bootcamp.ch02.Employee", employeeArgs(), "E001", "", department("D01", "人事部"), 280000);
        assertInstanceOf(IllegalArgumentException.class, thrown);
        assertEquals("氏名は必須です", thrown.getMessage());
    }

    @Test
    @DisplayName("基本給がマイナスなら IllegalArgumentException（メッセージ：基本給は0以上にしてください）")
    void negative_salary() {
        Throwable thrown = Checker.thrownByCreate("bootcamp.ch02.Employee", employeeArgs(), "E001", "山田 太郎", department("D01", "人事部"), -1);
        assertInstanceOf(IllegalArgumentException.class, thrown);
        assertEquals("基本給は0以上にしてください", thrown.getMessage());
    }

    @Test
    @DisplayName("同じ社員番号を2回登録しようとすると IllegalArgumentException")
    void duplicate_id() {
        Object hr = department("D01", "人事部");
        Object directory = directory();
        Ch02Objects.add(directory, employee("E001", "山田 太郎", hr, 280000));
        Throwable thrown = Checker.thrownByCall(directory, "add", new Class<?>[] {type("Employee")}, employee("E001", "別の人", hr, 250000));
        assertInstanceOf(IllegalArgumentException.class, thrown);
        assertEquals("社員番号 E001 はすでに登録されています", thrown.getMessage());
        assertEquals(1, Checker.call(directory, "size"), "例外になったときは、名簿に追加しないでください");
    }

    private static Class<?>[] employeeArgs() {
        return new Class<?>[] {String.class, String.class, type("Department"), int.class};
    }
}
