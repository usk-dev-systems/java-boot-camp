package bootcamp.ch01;

public class AllowanceJudge {

    public static void main(String[] args) {
        int years = 7;
        String grade = "B";

        int yearsAllowance;
        if (years >= 10) {
            yearsAllowance = 30000;
        } else if (years >= 5) {
            yearsAllowance = 10000;
        } else {
            yearsAllowance = 0;
        }

        int gradeAllowance;
        switch (grade) {
            case "A":
                gradeAllowance = 50000;
                break;
            case "B":
                gradeAllowance = 30000;
                break;
            case "C":
                gradeAllowance = 10000;
                break;
            default:
                gradeAllowance = 0;
                break;
        }

        System.out.println("勤続" + years + "年: 勤続手当 " + yearsAllowance + "円");
        System.out.println("等級" + grade + ": 役職手当 " + gradeAllowance + "円");
        System.out.println("手当の合計: " + (yearsAllowance + gradeAllowance) + "円");
    }
}
