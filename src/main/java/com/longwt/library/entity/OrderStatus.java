package com.longwt.library.entity;

public enum OrderStatus {
    PENDING("待确认"), BORROWING("借阅中"), RETURNED("已归还"), CANCELLED("已取消");

    private final String label;
    OrderStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
