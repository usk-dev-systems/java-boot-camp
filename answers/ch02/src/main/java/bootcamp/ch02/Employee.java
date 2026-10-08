package bootcamp.ch02;

public class Employee {

    private final String employeeId;
    private final String name;
    private final Department department;
    private final int baseSalary;

    public Employee(String employeeId, String name, Department department, int baseSalary) {
        // 不正な値のまま社員が作られると、後の計算がすべて狂うため、作る時点で止める（ch02-07）
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("氏名は必須です");
        }
        if (baseSalary < 0) {
            throw new IllegalArgumentException("基本給は0以上にしてください");
        }
        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        this.baseSalary = baseSalary;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public Department getDepartment() {
        return department;
    }

    public int getBaseSalary() {
        return baseSalary;
    }

    public int calculateMonthlyPay() {
        return baseSalary;
    }

    public String getEmploymentType() {
        return "社員";
    }

    public String introduce() {
        return employeeId + " " + name + "（" + department.getName() + "）";
    }
}
