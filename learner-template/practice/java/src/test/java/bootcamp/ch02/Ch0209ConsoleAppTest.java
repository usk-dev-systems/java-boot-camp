package bootcamp.ch02;

import static org.junit.jupiter.api.Assertions.assertEquals;

import bootcamp.check.Checker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch02-09 Java 総合課題：社員管理レポート")
class Ch0209ConsoleAppTest {

    @Test
    @DisplayName("社員一覧・部署別の人数・承認が必要な申請が表示される")
    void printsReport() {
        String output = Checker.runMain("bootcamp.ch02.EmployeeConsoleApp");
        assertEquals("""
                ===== 社員一覧 =====
                E001 山田 太郎（人事部） 正社員 290000円
                E002 佐藤 花子（開発部） 契約社員 268000円
                E003 鈴木 一郎（開発部） 正社員 350000円
                E004 高橋 美咲（人事部） 正社員 300000円
                ===== 部署別の人数 =====
                人事部: 2人
                開発部: 2人
                ===== 上長の承認が必要な申請 =====
                経費申請: 出張費 85000円（鈴木 一郎）
                休暇申請: 5日（高橋 美咲）""", output, "表示が課題文の「完了条件」と違います");
    }
}
