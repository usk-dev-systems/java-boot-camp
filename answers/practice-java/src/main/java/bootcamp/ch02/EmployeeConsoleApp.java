package bootcamp.ch02;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EmployeeConsoleApp {

    public static void main(String[] args) {
        Department hr = new Department("D01", "人事部");
        Department dev = new Department("D02", "開発部");
        Department[] departments = {hr, dev};

        EmployeeDirectory directory = new EmployeeDirectory();
        directory.add(new FullTimeEmployee("E001", "山田 太郎", hr, 280000, 7));
        directory.add(new ContractEmployee("E002", "佐藤 花子", dev, 250000, 10));
        directory.add(new FullTimeEmployee("E003", "鈴木 一郎", dev, 320000, 12));
        directory.add(new FullTimeEmployee("E004", "高橋 美咲", hr, 300000, 3));

        List<Request> requests = new ArrayList<>();
        requests.add(new ExpenseRequest("山田 太郎", "交通費", 12000));
        requests.add(new ExpenseRequest("鈴木 一郎", "出張費", 85000));
        requests.add(new LeaveRequest("佐藤 花子", 2));
        requests.add(new LeaveRequest("高橋 美咲", 5));

        System.out.println("===== 社員一覧 =====");
        for (Employee employee : directory.findAll()) {
            System.out.println(employee.introduce() + " " + employee.getEmploymentType() + " "
                    + employee.calculateMonthlyPay() + "円");
        }

        System.out.println("===== 部署別の人数 =====");
        // HashMap は取り出す順番が決まっていないため、表示の順番は部署の配列に合わせる
        Map<String, Integer> counts = directory.countByDepartmentName();
        for (Department department : departments) {
            System.out.println(department.getName() + ": " + counts.get(department.getName()) + "人");
        }

        System.out.println("===== 上長の承認が必要な申請 =====");
        for (Request request : requests) {
            if (request.requiresManagerApproval()) {
                System.out.println(request.summary());
            }
        }
    }
}
