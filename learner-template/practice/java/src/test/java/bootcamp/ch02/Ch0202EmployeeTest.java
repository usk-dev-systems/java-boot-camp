package bootcamp.ch02;

import static bootcamp.ch02.Ch02Objects.department;
import static bootcamp.ch02.Ch02Objects.employee;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch02-02 社員と部署のクラス")
class Ch0202EmployeeTest {

    @Test
    @DisplayName("Department：コンストラクタで渡した値を getter で取り出せる")
    void department_getters() {
        Object hr = department("D01", "人事部");
        assertEquals("D01", Checker.call(hr, "getCode"));
        assertEquals("人事部", Checker.call(hr, "getName"));
    }

    @Test
    @DisplayName("Employee：コンストラクタで渡した値を getter で取り出せる")
    void employee_getters() {
        Object hr = department("D01", "人事部");
        Object yamada = employee("E001", "山田 太郎", hr, 280000);
        assertEquals("E001", Checker.call(yamada, "getEmployeeId"));
        assertEquals("山田 太郎", Checker.call(yamada, "getName"));
        assertSame(hr, Checker.call(yamada, "getDepartment"), "getDepartment はコンストラクタで渡した部署を返してください");
        assertEquals(280000, Checker.call(yamada, "getBaseSalary"));
    }

    @Test
    @DisplayName("Employee：月の支給額・雇用区分・自己紹介を返す")
    void employee_methods() {
        Object yamada = employee("E001", "山田 太郎", department("D01", "人事部"), 280000);
        assertEquals(280000, Checker.call(yamada, "calculateMonthlyPay"));
        assertEquals("社員", Checker.call(yamada, "getEmploymentType"));
        assertEquals("E001 山田 太郎（人事部）", Checker.call(yamada, "introduce"));
    }

    @Test
    @DisplayName("カプセル化：フィールドがすべて private になっている")
    void fields_are_private() {
        Checker.assertFieldsArePrivate("bootcamp.ch02.Department");
        Checker.assertFieldsArePrivate("bootcamp.ch02.Employee");
    }
}
