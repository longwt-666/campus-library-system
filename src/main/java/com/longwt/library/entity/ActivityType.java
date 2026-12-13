package com.longwt.library.entity;

public enum ActivityType {
    BROWSE("浏览图书"), SUBMIT("提交借阅"), CONFIRM("确认借阅"), RETURN("归还图书"), CANCEL("取消借阅");

    private final String label;
    ActivityType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
