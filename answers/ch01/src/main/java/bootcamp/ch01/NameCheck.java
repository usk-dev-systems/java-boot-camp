package bootcamp.ch01;

public class NameCheck {

    public static void main(String[] args) {
        String lastName = "山田";
        String firstName = "太郎";
        String fullName = lastName + " " + firstName;
        String registeredName = "山田 太郎";

        System.out.println("氏名: " + fullName);
        System.out.println("文字数: " + fullName.length());
        if (fullName.contains(" ")) {
            System.out.println("姓と名の間に空白があります");
        }
        // 文字列の中身を比べるので == ではなく equals を使う
        if (fullName.equals(registeredName)) {
            System.out.println("登録済みの社員です");
        } else {
            System.out.println("未登録の社員です");
        }
    }
}
