package bootcamp.ch02;

public class FullTimeEmployee extends Employee {

    private final int years;

    public FullTimeEmployee(String employeeId, String name, Department department, int baseSalary, int years) {
        super(employeeId, name, department, baseSalary);
        this.years = years;
    }

    public int getYears() {
        return years;
    }

    @Override
    public int calculateMonthlyPay() {
        return super.calculateMonthlyPay() + allowanceByYears();
    }

    @Override
    public String getEmploymentType() {
        return "正社員";
    }

    private int allowanceByYears() {
        if (years >= 10) {
            return 30000;
        } else if (years >= 5) {
            return 10000;
        }
        return 0;
    }
}
