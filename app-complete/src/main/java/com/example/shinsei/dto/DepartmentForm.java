package com.example.shinsei.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// 部署を登録・更新するときの入力（04-business-rules.md R-10〜R-12）
public class DepartmentForm {

    @NotBlank(message = "部署コードを入力してください")
    @Pattern(regexp = "^[A-Za-z0-9]*$", message = "部署コードは10文字以内の英数字で入力してください")
    @Size(max = 10, message = "部署コードは10文字以内の英数字で入力してください")
    private String code;

    @NotBlank(message = "部署名を入力してください")
    @Size(max = 50, message = "部署名は50文字以内で入力してください")
    private String name;

    // 任意。入れる場合は数字4桁（null は通る）
    @Pattern(regexp = "^\\d{4}$", message = "内線番号は数字4桁で入力してください")
    private String extension;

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

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }
}
