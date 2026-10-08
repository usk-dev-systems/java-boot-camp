package bootcamp.ch01;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch01-05 社員名のチェック")
class Ch0105NameCheckTest {

    @Test
    @DisplayName("氏名・文字数・チェック結果が表示される")
    void printsNameCheck() {
        String output = Checker.runMain("bootcamp.ch01.NameCheck");
        assertEquals("""
                氏名: 山田 太郎
                文字数: 5
                姓と名の間に空白があります
                登録済みの社員です""", output, "表示が課題文の「完了条件」と違います");
    }
}
