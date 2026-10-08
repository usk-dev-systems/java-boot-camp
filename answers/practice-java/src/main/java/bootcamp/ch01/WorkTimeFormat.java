package bootcamp.ch01;

public class WorkTimeFormat {

    public static void main(String[] args) {
        int totalMinutes = 2530;
        // 週40時間を超えた分を残業とする
        int overtimeMinutes = totalMinutes - 40 * 60;

        System.out.println("勤務時間: " + totalMinutes / 60 + "時間" + totalMinutes % 60 + "分");
        System.out.println("残業時間: " + overtimeMinutes / 60 + "時間" + overtimeMinutes % 60 + "分");
    }
}
