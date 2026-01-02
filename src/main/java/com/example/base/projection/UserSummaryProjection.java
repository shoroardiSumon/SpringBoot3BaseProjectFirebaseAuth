package com.example.base.projection;

/**
 * Projection interface for User summary data.
 * Used for optimized queries that only need basic user information.
 */
public interface UserSummaryProjection {

    Long getId();

    String getFirstName();

    String getLastName();

    String getEmail();

    String getAvatar();

    /**
     * Returns the full name by combining first and last name.
     */
    default String getFullName() {
        String first = getFirstName() != null ? getFirstName() : "";
        String last = getLastName() != null ? getLastName() : "";
        return (first + " " + last).trim();
    }
}

