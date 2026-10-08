package bootcamp.ch02;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch02-05 社員の支給額一覧（多態性）")
class Ch0205CompanyReportTest {

    @Test
    @DisplayName("社員ごとの雇用区分・支給額と、合計が表示される")
    void printsReport() {
        String output = Checker.runMain("bootcamp.ch02.CompanyReport");
        assertEquals("""
                E001 山田 太郎（人事部） 正社員 290000円
                E002 佐藤 花子（開発部） 契約社員 268000円
                E003 鈴木 一郎（開発部） 正社員 350000円
                支給額の合計: 908000円""", output, "表示が課題文の「完了条件」と違います");
    }
}
