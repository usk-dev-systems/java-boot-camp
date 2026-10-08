package bootcamp.ch02;

public class CompanyReport {

    public static void main(String[] args) {
        Department hr = new Department("D01", "人事部");
        Department dev = new Department("D02", "開発部");

        Employee[] employees = {
            new FullTimeEmployee("E001", "山田 太郎", hr, 280000, 7),
            new ContractEmployee("E002", "佐藤 花子", dev, 250000, 10),
            new FullTimeEmployee("E003", "鈴木 一郎", dev, 320000, 12)
        };

        int total = 0;
        for (int i = 0; i < employees.length; i++) {
            Employee employee = employees[i];
            int pay = employee.calculateMonthlyPay();
            System.out.println(employee.introduce() + " " + employee.getEmploymentType() + " " + pay + "円");
            total += pay;
        }
        System.out.println("支給額の合計: " + total + "円");
    }
}
