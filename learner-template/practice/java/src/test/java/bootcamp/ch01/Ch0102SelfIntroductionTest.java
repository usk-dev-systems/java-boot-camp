package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertTrue;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-02 自己紹介")
class Ch0102SelfIntroductionTest {

    @Test
    @DisplayName("空でない行が3行以上表示される")
    void printsAtLeastThreeLines() {
        String output = Checker.runMain("bootcamp.ch01.SelfIntroduction");
        long lines = output.lines().filter(line -> !line.isBlank()).count();
        assertTrue(lines >= 3, "表示が " + lines + " 行です。3行以上にしてください");
    }
}
