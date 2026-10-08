package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-08 有給休暇の残り日数")
class Ch0108PaidLeaveTest {

    @Test
    @DisplayName("毎月の残り日数と、足りなくなる月が表示される")
    void printsPaidLeave() {
        String output = Checker.runMain("bootcamp.ch01.PaidLeave");
        assertEquals("""
                1か月目: 残り17日
                2か月目: 残り14日
                3か月目: 残り11日
                4か月目: 残り8日
                5か月目: 残り5日
                6か月目: 残り2日
                7か月目に有給が足りなくなります""", output, "表示が課題文の「完了条件」と違います");
    }
}
