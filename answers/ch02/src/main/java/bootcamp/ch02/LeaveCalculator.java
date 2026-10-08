package bootcamp.ch02;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LeaveCalculator {

    public static long countDays(LocalDate start, LocalDate end) {
        // between は終わりの日を含まないため、休暇の日数として数えるには 1 を足す
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    public static boolean isBusinessDay(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY;
    }
}
