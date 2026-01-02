package com.example.base.service;

import com.example.base.dto.UserDto;
import com.example.base.exception.ResourceNotFoundException;

/**
 * Service interface for managing user-role associations.
 * Provides operations to assign roles to users and retrieve user role details.
 */
public interface UserRoleService {

    /**
     * Assigns roles to a user.
     *
     * @param userId  the ID of the user to assign roles to
     * @param roleIds array of role IDs to assign
     * @throws ResourceNotFoundException if the user or roles are not found
     * @throws IllegalArgumentException  if the role IDs array is empty or null
     */
    void assignRolesToUser(Integer userId, Integer[] roleIds);

    /**
     * Retrieves a user with their associated roles.
     *
     * @param userId the ID of the user to retrieve
     * @return the user DTO with associated role IDs
     * @throws ResourceNotFoundException if the user is not found
     */
    UserDto getUserWithRoles(Integer userId);
}
