package bootcamp.ch02;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import bootcamp.check.Checker;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ch02-08 Optional・日付・絞り込み")
class Ch0208OptionalAndDateTest {

    @Test
    @DisplayName("findOptionalById：見つかれば中身のある Optional、いなければ空の Optional を返す")
    void findOptionalById() {
        Object directory = Ch0206CollectionTest.sampleDirectory();
        Optional<?> found = (Optional<?>) Checker.call(directory, "findOptionalById", new Class<?>[] {String.class}, "E001");
        assertTrue(found.isPresent(), "E001 は登録されているので、中身のある Optional を返してください");
        assertEquals("山田 太郎", Checker.call(found.get(), "getName"));
        Optional<?> missing = (Optional<?>) Checker.call(directory, "findOptionalById", new Class<?>[] {String.class}, "E999");
        assertTrue(missing.isEmpty(), "いない社員番号のときは、null ではなく空の Optional を返してください");
    }

    @Test
    @DisplayName("namesWithPayAtLeast：支給額が指定額以上の社員の名前を、登録順に返す")
    void namesWithPayAtLeast() {
        Object directory = Ch0206CollectionTest.sampleDirectory();
        assertEquals(List.of("山田 太郎", "鈴木 一郎"),
                Checker.call(directory, "namesWithPayAtLeast", new Class<?>[] {int.class}, 280000));
        assertEquals(List.of(), Checker.call(directory, "namesWithPayAtLeast", new Class<?>[] {int.class}, 999999));
    }

    @Test
    @DisplayName("LeaveCalculator.countDays：開始日と終了日を両方含めた日数を返す")
    void countDays() {
        Class<?>[] args = {LocalDate.class, LocalDate.class};
        assertEquals(5L, Checker.callStatic("bootcamp.ch02.LeaveCalculator", "countDays", args,
                LocalDate.of(2026, 10, 26), LocalDate.of(2026, 10, 30)));
        assertEquals(1L, Checker.callStatic("bootcamp.ch02.LeaveCalculator", "countDays", args,
                LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 2)));
        assertEquals(3L, Checker.callStatic("bootcamp.ch02.LeaveCalculator", "countDays", args,
                LocalDate.of(2026, 12, 30), LocalDate.of(2027, 1, 1)), "年をまたぐ場合");
    }

    @Test
    @DisplayName("LeaveCalculator.isBusinessDay：土日は false、平日は true")
    void isBusinessDay() {
        Class<?>[] args = {LocalDate.class};
        assertEquals(false, Checker.callStatic("bootcamp.ch02.LeaveCalculator", "isBusinessDay", args, LocalDate.of(2026, 10, 31)), "10/31（土）");
        assertEquals(false, Checker.callStatic("bootcamp.ch02.LeaveCalculator", "isBusinessDay", args, LocalDate.of(2026, 11, 1)), "11/1（日）");
        assertEquals(true, Checker.callStatic("bootcamp.ch02.LeaveCalculator", "isBusinessDay", args, LocalDate.of(2026, 11, 2)), "11/2（月）");
    }
}
