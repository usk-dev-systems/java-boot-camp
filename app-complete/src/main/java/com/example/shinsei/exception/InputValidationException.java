package com.example.shinsei.exception;

/*
 * Service の中で見つけた入力の誤り（400）。
 * アノテーションでは書けないルール（申請種別によって金額が必要か変わる、など）に使う。
 * 画面がどの入力欄の下にメッセージを出すか分かるよう、項目名を持たせる。
 */
public class InputValidationException extends RuntimeException {

    private final String field;

    public InputValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
