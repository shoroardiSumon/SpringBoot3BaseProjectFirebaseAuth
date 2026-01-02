package com.example.base.enums;

import lombok.Getter;

/**
 * Enum representing the different types of user roles in the system.
 */
@Getter
public enum RoleType {
    USER("USER"),
    ADMIN("ADMIN"),
    SUPER_ADMIN("SUPER_ADMIN");

    private final String label;

    RoleType(String label) {
        this.label = label;
    }
}

