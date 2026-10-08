package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-04 勤務時間の表示")
class Ch0104WorkTimeFormatTest {

    @Test
    @DisplayName("勤務時間と残業時間が「〇時間〇分」で表示される")
    void printsWorkTime() {
        String output = Checker.runMain("bootcamp.ch01.WorkTimeFormat");
        assertEquals("""
                勤務時間: 42時間10分
                残業時間: 2時間10分""", output, "表示が課題文の「完了条件」と違います");
    }
}
