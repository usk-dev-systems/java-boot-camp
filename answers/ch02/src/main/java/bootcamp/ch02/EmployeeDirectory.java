package bootcamp.ch02;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EmployeeDirectory {

    private final List<Employee> employees = new ArrayList<>();

    public void add(Employee employee) {
        // 同じ社員番号が2人いると、番号で探したときにどちらか分からなくなるため登録させない（ch02-07）
        if (findById(employee.getEmployeeId()) != null) {
            throw new IllegalArgumentException("社員番号 " + employee.getEmployeeId() + " はすでに登録されています");
        }
        employees.add(employee);
    }

    public int size() {
        return employees.size();
    }

    public List<Employee> findAll() {
        // 中のリストをそのまま渡すと、呼び出した側で勝手に追加・削除できてしまうため、コピーを返す
        return new ArrayList<>(employees);
    }

    public Employee findById(String employeeId) {
        for (Employee employee : employees) {
            if (employee.getEmployeeId().equals(employeeId)) {
                return employee;
            }
        }
        return null;
    }

    public Employee findByIdOrThrow(String employeeId) {
        return findOptionalById(employeeId).orElseThrow(() -> new EmployeeNotFoundException(employeeId));
    }

    public Optional<Employee> findOptionalById(String employeeId) {
        return Optional.ofNullable(findById(employeeId));
    }

    public List<Employee> findByDepartmentName(String departmentName) {
        List<Employee> result = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.getDepartment().getName().equals(departmentName)) {
                result.add(employee);
            }
        }
        return result;
    }

    public Map<String, Integer> countByDepartmentName() {
        Map<String, Integer> counts = new HashMap<>();
        for (Employee employee : employees) {
            String departmentName = employee.getDepartment().getName();
            counts.put(departmentName, counts.getOrDefault(departmentName, 0) + 1);
        }
        return counts;
    }

    public List<String> namesWithPayAtLeast(int amount) {
        return employees.stream()
                .filter(employee -> employee.calculateMonthlyPay() >= amount)
                .map(Employee::getName)
                .toList();
    }
}
