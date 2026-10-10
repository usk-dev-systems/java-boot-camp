package com.example.shinsei.entity;

public enum HistoryAction {

    APPLY("申請"),
    APPROVE("承認"),
    REJECT("却下"),
    WITHDRAW("取り下げ");

    private final String label;

    HistoryAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
