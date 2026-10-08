package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-06 手当の判定")
class Ch0106AllowanceJudgeTest {

    @Test
    @DisplayName("勤続手当・役職手当・合計が表示される")
    void printsAllowance() {
        String output = Checker.runMain("bootcamp.ch01.AllowanceJudge");
        assertEquals("""
                勤続7年: 勤続手当 10000円
                等級B: 役職手当 30000円
                手当の合計: 40000円""", output, "表示が課題文の「完了条件」と違います");
    }
}
