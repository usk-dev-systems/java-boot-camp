package bootcamp.ch01;

public class ShiftTable {

    public static void main(String[] args) {
        String[] names = {"山田", "佐藤", "鈴木"};
        // 1 は出勤、0 は休み。行が社員、列が月曜〜金曜
        int[][] shifts = {
            {1, 1, 0, 1, 1},
            {1, 0, 1, 1, 0},
            {0, 1, 1, 1, 1}
        };

        for (int i = 0; i < shifts.length; i++) {
            int workDays = 0;
            for (int j = 0; j < shifts[i].length; j++) {
                workDays += shifts[i][j];
            }
            System.out.println(names[i] + ": " + workDays + "日出勤");
        }
    }
}
