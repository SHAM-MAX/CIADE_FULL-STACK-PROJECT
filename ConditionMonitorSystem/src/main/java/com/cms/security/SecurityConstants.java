package com.cms.security;

public final class SecurityConstants {

    public static final String ROLE_PREFIX = "ROLE_";
    public static final String JWT_ROLES_CLAIM = "roles";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ROLE_ENGINEER = "ENGINEER";
    public static final String ROLE_OPERATOR = "OPERATOR";
    public static final String ROLE_CUSTOMER_USER = "CUSTOMER_USER";

    public static final String ADMIN_ONLY = "hasAnyRole('" + ROLE_SUPER_ADMIN + "','" + ROLE_ADMIN + "')";
    public static final String ADMIN_ENGINEER_OPERATOR =
            "hasAnyRole('" + ROLE_SUPER_ADMIN + "','" + ROLE_ADMIN + "','" + ROLE_ENGINEER + "','" + ROLE_OPERATOR + "','" + ROLE_CUSTOMER_USER + "')";
    public static final String ADMIN_ENGINEER =
            "hasAnyRole('" + ROLE_SUPER_ADMIN + "','" + ROLE_ADMIN + "','" + ROLE_ENGINEER + "')";

    private SecurityConstants() {
    }
}
