package com.example.base.controller;

import com.example.base.dto.RoleDto;
import com.example.base.exception.CustomMessagePresentException;
import com.example.base.exception.ResourceNotFoundException;
import com.example.base.service.RoleService;
import com.example.base.utils.PaginatedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.example.base.utils.ResponseBuilder.*;

/**
 * RoleController handles all HTTP requests related to role management operations such as
 * creating, retrieving, updating, and deleting roles.
 */
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Roles", description = "Role management API")
public class RoleController {

    private final RoleService roleService;
    private final Logger logger = LoggerFactory.getLogger(RoleController.class);

    /**
     * Creates a new role in the system.
     *
     * @param roleDto the RoleDto containing role information to be created
     * @return ResponseEntity containing the created role data and success message,
     * or error message in case of duplicate role name
     */
    @PostMapping
    @Operation(summary = "Create a new role", description = "Creates a new role with the provided details.")
    public ResponseEntity<JSONObject> createRole(@RequestBody @Valid RoleDto roleDto) {
        logger.info("Processing request to create role");
        try {
            RoleDto createdRole = roleService.createRole(roleDto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(success(createdRole, "Role created successfully.").getJson());
        } catch (CustomMessagePresentException e) {
            logger.warn("Error creating role: {}", e.getMessage());
            return ResponseEntity.badRequest().body(error(null, e.getMessage()).getJson());
        }
    }

    /**
     * Retrieves a list of roles with optional pagination.
     *
     * @param limit  the maximum number of roles to return (optional)
     * @param offset the number of roles to skip before starting to return results (optional)
     * @return ResponseEntity containing the list of roles and pagination details,
     * or an error message in case of failure
     */
    @GetMapping
    @Operation(summary = "Retrieve all roles", description = "Retrieves a paginated list of roles.")
    public ResponseEntity<JSONObject> getRoles(
            @RequestParam(value = "limit", required = false) Integer limit,
            @RequestParam(value = "offset", required = false) Integer offset) {
        logger.info("Fetching roles with limit: {}, offset: {}", limit, offset);
        try {
            PaginatedResponse response = roleService.getRoles(limit, offset);
            logger.info("Successfully retrieved roles");
            return ResponseEntity.ok(paginatedSuccess(response).getJson());
        } catch (CustomMessagePresentException e) {
            logger.error("Error while retrieving roles: {}", e.getMessage());
            return ResponseEntity.badRequest().body(error(null, e.getMessage()).getJson());
        }
    }

    /**
     * Retrieves a specific role by its ID.
     *
     * @param id the ID of the role to be retrieved
     * @return ResponseEntity containing the requested role information,
     * or an error message if the role is not found
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get role by ID", description = "Retrieves a specific role by ID.")
    public ResponseEntity<JSONObject> getRoleById(@PathVariable("id") Integer id) {
        logger.info("Processing request to get role ID {}", id);
        try {
            RoleDto role = roleService.getRoleById(id);
            return ResponseEntity.ok(success(role, "Role retrieved successfully.").getJson());
        } catch (ResourceNotFoundException e) {
            logger.warn("Error retrieving role ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(null, e.getMessage()).getJson());
        }
    }

    /**
     * Updates the details of an existing role based on the given ID.
     *
     * @param id      the ID of the role to be updated
     * @param roleDto the updated role information
     * @return ResponseEntity containing success message,
     * or an error message if the role is not found or already exists
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a role", description = "Updates an existing role with the provided details.")
    public ResponseEntity<JSONObject> updateRole(
            @PathVariable("id") Integer id,
            @RequestBody @Valid RoleDto roleDto) {
        logger.info("Processing request to update role ID {}", id);
        try {
            roleService.updateRole(id, roleDto);
            return ResponseEntity.ok(success(null, "Role updated successfully.").getJson());
        } catch (CustomMessagePresentException | ResourceNotFoundException e) {
            logger.warn("Error updating role ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(error(null, e.getMessage()).getJson());
        }
    }

    /**
     * Soft-deletes a role by setting its deleted timestamp.
     *
     * @param id the ID of the role to be deleted
     * @return ResponseEntity containing a success message,
     * or an error message if the role is not found
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a role", description = "Soft-deletes a role by setting the DeletedAt timestamp.")
    public ResponseEntity<JSONObject> deleteRole(@PathVariable("id") Integer id) {
        logger.info("Processing request to delete role ID {}", id);
        try {
            roleService.deleteRole(id);
            return ResponseEntity.ok(success(null, "Role deleted successfully.").getJson());
        } catch (ResourceNotFoundException e) {
            logger.warn("Error deleting role ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(error(null, e.getMessage()).getJson());
        }
    }
}
