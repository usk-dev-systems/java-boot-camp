package com.example.shinsei.dto;

import java.util.List;

// エラーのときの形（03-api.md）。画面は fieldErrors があるかどうかで「このアプリのエラー」かを見分ける
public class ErrorResponse {

    private final int status;
    private final String message;
    private final List<FieldErrorResponse> fieldErrors;

    public ErrorResponse(int status, String message, List<FieldErrorResponse> fieldErrors) {
        this.status = status;
        this.message = message;
        this.fieldErrors = fieldErrors;
    }

    public static ErrorResponse of(int status, String message) {
        return new ErrorResponse(status, message, List.of());
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<FieldErrorResponse> getFieldErrors() {
        return fieldErrors;
    }
}
