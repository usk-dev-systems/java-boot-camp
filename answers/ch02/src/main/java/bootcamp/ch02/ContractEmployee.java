package bootcamp.ch02;

public class ContractEmployee extends Employee {

    private static final int OVERTIME_RATE = 1800;

    private final int overtimeHours;

    public ContractEmployee(String employeeId, String name, Department department, int baseSalary, int overtimeHours) {
        super(employeeId, name, department, baseSalary);
        this.overtimeHours = overtimeHours;
    }

    public int getOvertimeHours() {
        return overtimeHours;
    }

    @Override
    public int calculateMonthlyPay() {
        return super.calculateMonthlyPay() + overtimeHours * OVERTIME_RATE;
    }

    @Override
    public String getEmploymentType() {
        return "契約社員";
    }
}
