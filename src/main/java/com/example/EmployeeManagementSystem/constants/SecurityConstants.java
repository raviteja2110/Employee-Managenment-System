package com.example.EmployeeManagementSystem.constants;

public final class SecurityConstants {
    
    // API Endpoints
    public static final String DEPARTMENTS_API = "/api/departments/**";
    public static final String EMPLOYEES_API = "/api/employees";
    public static final String EMPLOYEES_DETAIL_API = "/api/employees/**";
    public static final String LEAVES_API = "/api/leaves";
    public static final String LEAVES_DETAIL_API = "/api/leaves/**";
    
    // Roles
    public static final String ADMIN_ROLE = "ADMIN";
    public static final String USER_ROLE = "USER";
    
    // User credentials
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "password";
    public static final String USER_USERNAME = "user";
    public static final String USER_PASSWORD = "password";
}
