package com.example.shinsei.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// 申請種別を登録・更新するときの入力（04-business-rules.md R-15〜R-17）
public class RequestTypeForm {

    @NotBlank(message = "コードを入力してください")
    @Pattern(regexp = "^[A-Z_]*$", message = "コードは20文字以内の英大文字と「_」で入力してください")
    @Size(max = 20, message = "コードは20文字以内の英大文字と「_」で入力してください")
    private String code;

    @NotBlank(message = "名前を入力してください")
    @Size(max = 50, message = "名前は50文字以内で入力してください")
    private String name;

    @NotNull(message = "金額が必要かを選んでください")
    private Boolean requiresAmount;

    @NotNull(message = "期間が必要かを選んでください")
    private Boolean requiresPeriod;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getRequiresAmount() {
        return requiresAmount;
    }

    public void setRequiresAmount(Boolean requiresAmount) {
        this.requiresAmount = requiresAmount;
    }

    public Boolean getRequiresPeriod() {
        return requiresPeriod;
    }

    public void setRequiresPeriod(Boolean requiresPeriod) {
        this.requiresPeriod = requiresPeriod;
    }
}
