package com.onlineedu.security;

import com.onlineedu.common.Role;

public class LoginUser {
    public static final String ATTR = "loginUser";
    private final String userId;
    private final String name;
    private final Role role;

    public LoginUser(String userId, String name, Role role) {
        this.userId = userId;
        this.name = name;
        this.role = role;
    }

    public String getUserId() {
        return this.userId;
    }

    public String getName() {
        return this.name;
    }

    public Role getRole() {
        return this.role;
    }
}
