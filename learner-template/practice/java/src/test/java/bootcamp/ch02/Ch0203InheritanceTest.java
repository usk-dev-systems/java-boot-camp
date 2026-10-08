package bootcamp.ch02;

import static bootcamp.ch02.Ch02Objects.contract;
import static bootcamp.ch02.Ch02Objects.department;
import static bootcamp.ch02.Ch02Objects.fullTime;
import static bootcamp.ch02.Ch02Objects.type;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch02-03 正社員と契約社員（継承）")
class Ch0203InheritanceTest {

    @Test
    @DisplayName("FullTimeEmployee と ContractEmployee は Employee を継承している")
    void extends_employee() {
        assertTrue(type("Employee").isAssignableFrom(type("FullTimeEmployee")), "FullTimeEmployee が Employee を継承していません");
        assertTrue(type("Employee").isAssignableFrom(type("ContractEmployee")), "ContractEmployee が Employee を継承していません");
        Checker.assertFieldsArePrivate("bootcamp.ch02.FullTimeEmployee");
        Checker.assertFieldsArePrivate("bootcamp.ch02.ContractEmployee");
    }

    @Test
    @DisplayName("正社員：基本給に勤続手当（5年・10年が境目）を足した額になる")
    void fullTime_pay() {
        Object dev = department("D02", "開発部");
        assertEquals(280000, Checker.call(fullTime("E1", "A", dev, 280000, 4), "calculateMonthlyPay"), "勤続4年");
        assertEquals(290000, Checker.call(fullTime("E1", "A", dev, 280000, 5), "calculateMonthlyPay"), "勤続5年");
        assertEquals(290000, Checker.call(fullTime("E1", "A", dev, 280000, 9), "calculateMonthlyPay"), "勤続9年");
        assertEquals(310000, Checker.call(fullTime("E1", "A", dev, 280000, 10), "calculateMonthlyPay"), "勤続10年");
        assertEquals("正社員", Checker.call(fullTime("E1", "A", dev, 280000, 4), "getEmploymentType"));
        assertEquals(7, Checker.call(fullTime("E1", "A", dev, 280000, 7), "getYears"));
    }

    @Test
    @DisplayName("契約社員：基本給に残業代（1時間 1800円）を足した額になる")
    void contract_pay() {
        Object dev = department("D02", "開発部");
        assertEquals(268000, Checker.call(contract("E2", "B", dev, 250000, 10), "calculateMonthlyPay"));
        assertEquals(250000, Checker.call(contract("E2", "B", dev, 250000, 0), "calculateMonthlyPay"));
        assertEquals("契約社員", Checker.call(contract("E2", "B", dev, 250000, 0), "getEmploymentType"));
        assertEquals(10, Checker.call(contract("E2", "B", dev, 250000, 10), "getOvertimeHours"));
    }

    @Test
    @DisplayName("親クラスから受け継いだメソッド（introduce）がそのまま使える")
    void inherited_introduce() {
        Object yamada = fullTime("E001", "山田 太郎", department("D01", "人事部"), 280000, 7);
        assertEquals("E001 山田 太郎（人事部）", Checker.call(yamada, "introduce"));
    }
}
