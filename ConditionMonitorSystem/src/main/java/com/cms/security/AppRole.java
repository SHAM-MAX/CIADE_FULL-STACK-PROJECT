package com.cms.security;

import java.util.Arrays;

public enum AppRole {
    SUPER_ADMIN,
    ADMIN,
    ENGINEER,
    OPERATOR,
    CUSTOMER_USER;

    public String authority() {
        return SecurityConstants.ROLE_PREFIX + name();
    }

    public static AppRole fromName(String roleName) {
        return Arrays.stream(values())
                .filter(role -> role.name().equalsIgnoreCase(roleName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported role: " + roleName));
    }
}
