package com.example.base.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.example.base.entity.Role;
import com.example.base.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
public class UserRoleHelper {

    /**
     * Helper: Check if user is admin
     */
    public boolean isAdminUser(User user) {
        if (user == null || user.getRoles() == null) return false;
        return user.getRoles().stream()
                .anyMatch(role -> "SUPER_ADMIN".equalsIgnoreCase(role.getName()));
    }

    /**
     * Helper: Check if user is specialist
     */
    public boolean isSpecialistUser(User user) {
        if (user == null || user.getRoles() == null) return false;
        return user.getRoles().stream()
                .anyMatch(role -> "SPECIALIST".equalsIgnoreCase(role.getName()));
    }

    /**
     * Helper: Check if user is customer
     */
    public boolean isCustomerUser(User user) {
        if (user == null || user.getRoles() == null) return false;
        return user.getRoles().stream()
                .anyMatch(role -> "CUSTOMER".equalsIgnoreCase(role.getName()));
    }

    /**
     * Set user roles to Firebase custom claims
     */
    public void setUserRoleToFirebaseClaims(User user) {
        if(!user.getRoles().isEmpty()) {
            Map<String, Object> claims = new HashMap<>();

            // Convert Role entities to role names (strings)
            List<String> roleNames = user.getRoles().stream()
                    .map(Role::getName)  // Assuming Role has getName() method
                    .collect(Collectors.toList());

            claims.put("role", roleNames);

            try {
                FirebaseAuth.getInstance().setCustomUserClaims(user.getFirebaseUserId(), claims);
                log.info("Firebase custom claims set for user {}: {}", user.getFirebaseUserId(), roleNames);
            } catch (FirebaseAuthException e) {
                log.error("Failed to set Firebase custom claims for user: {}", user.getFirebaseUserId(), e);
                throw new RuntimeException("Failed to set user roles", e);
            }
        }
    }
}

