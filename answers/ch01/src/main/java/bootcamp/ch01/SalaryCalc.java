package bootcamp.ch01;

public class SalaryCalc {

    public static void main(String[] args) {
        int baseSalary = 280000;
        int allowance = 20000;

        int monthlySalary = baseSalary + allowance;
        // 賞与は月給の2か月分
        int annualSalary = monthlySalary * 12 + monthlySalary * 2;

        System.out.println("月給: " + monthlySalary + "円");
        System.out.println("年収: " + annualSalary + "円");
    }
}
