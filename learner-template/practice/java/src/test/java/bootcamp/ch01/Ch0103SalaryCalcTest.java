package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-03 月給と年収")
class Ch0103SalaryCalcTest {

    @Test
    @DisplayName("月給と年収が表示される")
    void printsSalary() {
        String output = Checker.runMain("bootcamp.ch01.SalaryCalc");
        assertEquals("""
                月給: 300000円
                年収: 4200000円""", output, "表示が課題文の「完了条件」と違います");
    }
}
