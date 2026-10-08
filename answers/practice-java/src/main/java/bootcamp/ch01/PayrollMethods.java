package bootcamp.ch01;

public class PayrollMethods {

    public static int monthlySalary(int baseSalary, int allowance) {
        return baseSalary + allowance;
    }

    public static int allowanceByYears(int years) {
        if (years >= 10) {
            return 30000;
        } else if (years >= 5) {
            return 10000;
        }
        return 0;
    }

    public static int allowanceByGrade(String grade) {
        switch (grade) {
            case "A":
                return 50000;
            case "B":
                return 30000;
            case "C":
                return 10000;
            default:
                return 0;
        }
    }

    public static String formatMinutes(int minutes) {
        return minutes / 60 + "時間" + minutes % 60 + "分";
    }

    public static int total(int[] hours) {
        int sum = 0;
        for (int i = 0; i < hours.length; i++) {
            sum += hours[i];
        }
        return sum;
    }

    public static double average(int[] hours) {
        return (double) total(hours) / hours.length;
    }

    public static int overtimeHours(int[] weeklyHours) {
        int overtime = 0;
        for (int i = 0; i < weeklyHours.length; i++) {
            if (weeklyHours[i] > 40) {
                overtime += weeklyHours[i] - 40;
            }
        }
        return overtime;
    }
}
