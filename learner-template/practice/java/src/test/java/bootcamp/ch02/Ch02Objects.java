package bootcamp.ch02;

import bootcamp.check.Checker;

/**
 * Ch2 のテストで使う部品をまとめたクラス。
 * 学習者が作るクラスはまだ存在しないことがあるため、名前で探して作る（Checker を使う）。
 */
final class Ch02Objects {

    static final String PACKAGE = "bootcamp.ch02.";

    private Ch02Objects() {
    }

    static Class<?> type(String simpleName) {
        return Checker.findClass(PACKAGE + simpleName);
    }

    static Object department(String code, String name) {
        return Checker.create(PACKAGE + "Department", new Class<?>[] {String.class, String.class}, code, name);
    }

    static Object employee(String id, String name, Object department, int baseSalary) {
        return Checker.create(PACKAGE + "Employee",
                new Class<?>[] {String.class, String.class, type("Department"), int.class},
                id, name, department, baseSalary);
    }

    static Object fullTime(String id, String name, Object department, int baseSalary, int years) {
        return Checker.create(PACKAGE + "FullTimeEmployee",
                new Class<?>[] {String.class, String.class, type("Department"), int.class, int.class},
                id, name, department, baseSalary, years);
    }

    static Object contract(String id, String name, Object department, int baseSalary, int overtimeHours) {
        return Checker.create(PACKAGE + "ContractEmployee",
                new Class<?>[] {String.class, String.class, type("Department"), int.class, int.class},
                id, name, department, baseSalary, overtimeHours);
    }

    static Object expense(String applicant, String purpose, int amount) {
        return Checker.create(PACKAGE + "ExpenseRequest", new Class<?>[] {String.class, String.class, int.class},
                applicant, purpose, amount);
    }

    static Object leave(String applicant, int days) {
        return Checker.create(PACKAGE + "LeaveRequest", new Class<?>[] {String.class, int.class}, applicant, days);
    }

    static Object directory() {
        return Checker.create(PACKAGE + "EmployeeDirectory", new Class<?>[0]);
    }

    static void add(Object directory, Object employee) {
        Checker.call(directory, "add", new Class<?>[] {type("Employee")}, employee);
    }
}
