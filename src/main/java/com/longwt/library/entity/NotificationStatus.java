package com.longwt.library.entity;

public enum NotificationStatus {
    NOT_SENT("未发送"), SENT("已发送"), FAILED("发送失败"), NOT_CONFIGURED("未配置邮件");

    private final String label;
    NotificationStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
