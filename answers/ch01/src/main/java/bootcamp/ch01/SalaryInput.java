package bootcamp.ch01;

import java.util.Scanner;

public class SalaryInput {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("基本給を入力してください: ");
        int baseSalary = scanner.nextInt();
        System.out.print("手当を入力してください: ");
        int allowance = scanner.nextInt();

        System.out.println("月給: " + PayrollMethods.monthlySalary(baseSalary, allowance) + "円");
    }
}
