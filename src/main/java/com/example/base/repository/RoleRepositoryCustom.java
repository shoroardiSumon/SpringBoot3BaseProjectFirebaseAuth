package com.example.base.repository;

import com.example.base.response.RoleResponse;

import java.util.List;

/**
 * Custom repository interface for performing advanced and paginated operations
 * on active (non-deleted) {@code Role} entities.
 */
public interface RoleRepositoryCustom {

    /**
     * Retrieves a paginated list of active roles.
     *
     * @param limit  the maximum number of roles to retrieve
     * @param offset the starting index for pagination
     * @return a list of {@link RoleResponse} representing active roles
     */
    List<RoleResponse> getRoles(Integer limit, Integer offset);

    /**
     * Retrieves the total count of active roles.
     *
     * @return the total number of active (non-deleted) roles
     */
    Integer fetchRolesCount();
}

