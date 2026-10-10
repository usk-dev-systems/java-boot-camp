package com.example.shinsei.dto;

import jakarta.validation.constraints.Size;

// 承認・却下のコメント。却下のときだけ必須（R-43）なので、必須のチェックは Service で行う
public class DecisionForm {

    @Size(max = 500, message = "コメントは500文字以内で入力してください")
    private String comment;

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
