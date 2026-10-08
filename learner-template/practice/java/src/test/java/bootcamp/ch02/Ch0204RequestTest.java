package bootcamp.ch02;

import static bootcamp.ch02.Ch02Objects.expense;
import static bootcamp.ch02.Ch02Objects.leave;
import static bootcamp.ch02.Ch02Objects.type;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bootcamp.check.Checker;
import java.lang.reflect.Array;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch02-04 経費申請と休暇申請（interface）")
class Ch0204RequestTest {

    @Test
    @DisplayName("Request は interface で、ExpenseRequest と LeaveRequest が実装している")
    void implements_request() {
        assertTrue(type("Request").isInterface(), "Request は class ではなく interface で作ってください");
        assertTrue(type("Request").isAssignableFrom(type("ExpenseRequest")), "ExpenseRequest が Request を implements していません");
        assertTrue(type("Request").isAssignableFrom(type("LeaveRequest")), "LeaveRequest が Request を implements していません");
    }

    @Test
    @DisplayName("経費申請：30000円以上なら上長の承認が必要")
    void expenseRequest() {
        assertEquals(false, Checker.call(expense("山田 太郎", "交通費", 29999), "requiresManagerApproval"), "29999円");
        assertEquals(true, Checker.call(expense("山田 太郎", "交通費", 30000), "requiresManagerApproval"), "30000円");
        assertEquals("経費申請: 交通費 12000円（山田 太郎）", Checker.call(expense("山田 太郎", "交通費", 12000), "summary"));
        assertEquals("山田 太郎", Checker.call(expense("山田 太郎", "交通費", 12000), "getApplicantName"));
    }

    @Test
    @DisplayName("休暇申請：3日以上なら上長の承認が必要")
    void leaveRequest() {
        assertEquals(false, Checker.call(leave("佐藤 花子", 2), "requiresManagerApproval"), "2日");
        assertEquals(true, Checker.call(leave("佐藤 花子", 3), "requiresManagerApproval"), "3日");
        assertEquals("休暇申請: 2日（佐藤 花子）", Checker.call(leave("佐藤 花子", 2), "summary"));
    }

    @Test
    @DisplayName("RequestCounter：種類が混ざった申請の配列から、承認が必要な件数を数える")
    void count_requiring_approval() {
        Object requests = Array.newInstance(type("Request"), 4);
        Array.set(requests, 0, expense("山田 太郎", "交通費", 12000));
        Array.set(requests, 1, expense("鈴木 一郎", "出張費", 85000));
        Array.set(requests, 2, leave("佐藤 花子", 2));
        Array.set(requests, 3, leave("高橋 美咲", 5));
        Object count = Checker.callStatic("bootcamp.ch02.RequestCounter", "countRequiringApproval",
                new Class<?>[] {requests.getClass()}, requests);
        assertEquals(2, count);
    }
}
