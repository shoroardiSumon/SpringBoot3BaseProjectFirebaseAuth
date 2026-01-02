package com.example.base.service;

import com.example.base.dto.RoleDto;
import com.example.base.utils.PaginatedResponse;
import org.springframework.stereotype.Service;

/**
 * Service interface for managing roles.
 * Provides CRUD operations for roles with pagination support.
 */
@Service
public interface RoleService {

    /**
     * Creates a new role.
     *
     * @param roleDto DTO containing details of the role to create
     * @return The created role as a DTO
     */
    RoleDto createRole(RoleDto roleDto);

    /**
     * Updates an existing role by ID.
     *
     * @param id      The ID of the role to update
     * @param roleDto DTO containing updated role details
     */
    void updateRole(Integer id, RoleDto roleDto);

    /**
     * Retrieves a role by its ID.
     *
     * @param id The ID of the role to retrieve
     * @return The role as a DTO
     */
    RoleDto getRoleById(Integer id);

    /**
     * Retrieves a paginated list of roles.
     *
     * @param limit  The maximum number of roles to retrieve
     * @param offset The starting offset for pagination
     * @return PaginatedResponse containing roles and pagination metadata
     */
    PaginatedResponse getRoles(Integer limit, Integer offset);

    /**
     * Soft deletes a role by its ID.
     *
     * @param id The ID of the role to delete
     */
    void deleteRole(Integer id);
}

