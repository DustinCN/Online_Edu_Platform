package com.onlineedu.common;

public enum Role {
    STUDENT("学生"),
    TEACHER("教师");

    private final String label;

    private Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return this.label;
    }
}
