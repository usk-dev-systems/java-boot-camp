package bootcamp.ch01;

public class WeeklyHours {

    public static void main(String[] args) {
        int[] hours = {8, 9, 7, 10, 8};

        int total = 0;
        int max = hours[0];
        int overDays = 0;
        for (int i = 0; i < hours.length; i++) {
            total += hours[i];
            if (hours[i] > max) {
                max = hours[i];
            }
            if (hours[i] > 8) {
                overDays++;
            }
        }
        // int 同士の割り算だと小数点以下が切り捨てられるため、double にしてから割る
        double average = (double) total / hours.length;

        System.out.println("合計: " + total + "時間");
        System.out.println("平均: " + average + "時間");
        System.out.println("最大: " + max + "時間");
        System.out.println("8時間を超えた日: " + overDays + "日");
    }
}
