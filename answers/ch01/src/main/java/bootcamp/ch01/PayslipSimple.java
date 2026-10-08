package bootcamp.ch01;

public class PayslipSimple {

    public static void main(String[] args) {
        String name = "山田 太郎";
        int baseSalary = 280000;
        int years = 7;
        String grade = "B";
        int[] weeklyHours = {42, 45, 38, 40};
        int overtimeRate = 1800;

        // 計算は ch01-09 で作ったメソッドを使い回す
        int yearsAllowance = PayrollMethods.allowanceByYears(years);
        int gradeAllowance = PayrollMethods.allowanceByGrade(grade);
        int overtimeHours = PayrollMethods.overtimeHours(weeklyHours);
        int overtimePay = overtimeHours * overtimeRate;
        int totalPay = baseSalary + yearsAllowance + gradeAllowance + overtimePay;

        System.out.println("===== 給与明細 =====");
        System.out.println("氏名: " + name);
        System.out.println("基本給: " + baseSalary + "円");
        System.out.println("勤続手当: " + yearsAllowance + "円");
        System.out.println("役職手当: " + gradeAllowance + "円");
        System.out.println("残業時間: " + overtimeHours + "時間");
        System.out.println("残業代: " + overtimePay + "円");
        System.out.println("総支給額: " + totalPay + "円");
    }
}
