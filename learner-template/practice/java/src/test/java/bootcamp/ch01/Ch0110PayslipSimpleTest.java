package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-10 まとめ課題：給与明細")
class Ch0110PayslipSimpleTest {

    @Test
    @DisplayName("給与明細が表示される")
    void printsPayslip() {
        String output = Checker.runMain("bootcamp.ch01.PayslipSimple");
        assertEquals("""
                ===== 給与明細 =====
                氏名: 山田 太郎
                基本給: 280000円
                勤続手当: 10000円
                役職手当: 30000円
                残業時間: 7時間
                残業代: 12600円
                総支給額: 332600円""", output, "表示が課題文の「完了条件」と違います");
    }
}
