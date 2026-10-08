package bootcamp.ch02;

public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(String employeeId) {
        super("社員番号 " + employeeId + " の社員は見つかりません");
    }
}
