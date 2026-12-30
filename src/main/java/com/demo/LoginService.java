package com.demo;

import java.util.UUID;

/** 用户登录验证 V1.0 的核心业务契约。 */
public class LoginService {
    private static final String VALID_USER = "admin";

    public String login(String username, String password) {
        if (isInvalid(username, 32) || isInvalid(password, 64)) {
            return null; // AC-3: 非法或空输入
        }
        boolean credentialsMatch = VALID_USER.equals(username) && PasswordEncoder.matches(password);
        if (credentialsMatch) {
            return "TOKEN-" + UUID.randomUUID(); // AC-1
        }
        return null; // AC-2、AC-4: 凭证不匹配
    }

    private boolean isInvalid(String value, int maxLength) {
        return value == null || value.isBlank() || value.length() > maxLength;
    }
}
