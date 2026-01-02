package com.example.base.constant;

/**
 * Constants for application messages.
 */
public final class MessageConstants {

    private MessageConstants() {
        // Private constructor to prevent instantiation
    }

    // ==================== Success Messages ====================
    public static final String SUCCESS = "Operation completed successfully";
    public static final String CREATED = "Resource created successfully";
    public static final String UPDATED = "Resource updated successfully";
    public static final String DELETED = "Resource deleted successfully";

    // ==================== Error Messages ====================
    public static final String INTERNAL_SERVER_ERROR = "An unexpected error occurred. Please try again later";
    public static final String BAD_REQUEST = "Invalid request. Please check your input";
    public static final String UNAUTHORIZED = "You are not authorized to perform this action";
    public static final String FORBIDDEN = "Access denied";
    public static final String NOT_FOUND = "Resource not found";
    public static final String CONFLICT = "Resource already exists";

    // ==================== Validation Messages ====================
    public static final String FIELD_REQUIRED = "%s is required";
    public static final String FIELD_INVALID = "%s is invalid";
    public static final String FIELD_TOO_SHORT = "%s must be at least %d characters";
    public static final String FIELD_TOO_LONG = "%s must not exceed %d characters";

    // ==================== Auth Messages ====================
    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String LOGOUT_SUCCESS = "Logout successful";
    public static final String INVALID_CREDENTIALS = "Invalid email or password";
    public static final String TOKEN_EXPIRED = "Session expired. Please login again";
    public static final String TOKEN_INVALID = "Invalid token";
    public static final String PASSWORD_CHANGED = "Password changed successfully";

    // ==================== User Messages ====================
    public static final String USER_NOT_FOUND = "User not found";
    public static final String USER_CREATED = "User created successfully";
    public static final String USER_UPDATED = "User updated successfully";
    public static final String USER_DELETED = "User deleted successfully";
    public static final String EMAIL_ALREADY_EXISTS = "Email already exists";
    public static final String USERNAME_ALREADY_EXISTS = "Username already exists";

    // ==================== Role Messages ====================
    public static final String ROLE_NOT_FOUND = "Role not found";
    public static final String ROLE_ASSIGNED = "Role assigned successfully";
    public static final String ROLE_REMOVED = "Role removed successfully";
}



