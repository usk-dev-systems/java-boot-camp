package bootcamp.ch01;

public class PaidLeave {

    public static void main(String[] args) {
        int remaining = 20;
        int perMonth = 3;
        int month = 0;

        // 何か月続くか事前に分からないので、for ではなく while を使う
        while (remaining >= perMonth) {
            remaining -= perMonth;
            month++;
            System.out.println(month + "か月目: 残り" + remaining + "日");
        }
        System.out.println((month + 1) + "か月目に有給が足りなくなります");
    }
}
