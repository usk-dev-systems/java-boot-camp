package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-07 1週間の勤務時間")
class Ch0107WeeklyHoursTest {

    @Test
    @DisplayName("合計・平均・最大・8時間を超えた日数が表示される")
    void printsWeeklySummary() {
        String output = Checker.runMain("bootcamp.ch01.WeeklyHours");
        assertEquals("""
                合計: 42時間
                平均: 8.4時間
                最大: 10時間
                8時間を超えた日: 2日""", output, "表示が課題文の「完了条件」と違います");
    }
}
