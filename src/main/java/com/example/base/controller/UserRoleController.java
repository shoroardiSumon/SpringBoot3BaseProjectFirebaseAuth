package com.example.base.controller;

import com.example.base.dto.UserDto;
import com.example.base.exception.ResourceNotFoundException;
import com.example.base.service.UserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.example.base.utils.ResponseBuilder.*;

/**
 * Controller handling user-role related operations.
 */
@RestController
@RequestMapping("/api/v1/user-role")
@RequiredArgsConstructor
@Tag(name = "User Roles", description = "User role management API")
public class UserRoleController {

    private final UserRoleService userRoleService;
    private final Logger logger = LoggerFactory.getLogger(UserRoleController.class);

    /**
     * Assigns roles to a user.
     *
     * @param userId  the ID of the user to assign roles to
     * @param roleIds array of role IDs to assign
     * @return ResponseEntity containing success message or error details
     * @throws ResourceNotFoundException if the user or roles are not found
     */
    @PostMapping("/{userId}/roles")
    @Operation(summary = "Assign roles to a user", description = "Assigns the specified roles to the user with the given ID.")
    public ResponseEntity<JSONObject> assignRoles(@PathVariable Integer userId, @RequestBody Integer[] roleIds) {
        logger.info("Processing request to assign roles to user ID: {}", userId);
        try {
            userRoleService.assignRolesToUser(userId, roleIds);
            return ResponseEntity.ok(success(null, "Roles assigned successfully.").getJson());
        } catch (IllegalArgumentException | ResourceNotFoundException e) {
            logger.warn("Error assigning roles to user ID {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(error(null, e.getMessage()).getJson());
        }
    }

    /**
     * Retrieves a user with their associated roles.
     *
     * @param userId the ID of the user to retrieve
     * @return ResponseEntity containing the user details with roles or error details
     * @throws ResourceNotFoundException if the user is not found
     */
    @GetMapping("/{userId}")
    @Operation(summary = "Get user with roles", description = "Retrieves a user and their associated roles by user ID.")
    public ResponseEntity<JSONObject> getUser(@PathVariable Integer userId) {
        logger.info("Processing request to retrieve user with roles for ID: {}", userId);
        try {
            UserDto userDto = userRoleService.getUserWithRoles(userId);
            return ResponseEntity.ok(success(userDto, "User retrieved successfully.").getJson());
        } catch (ResourceNotFoundException e) {
            logger.warn("Error retrieving user ID {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(null, e.getMessage()).getJson());
        }
    }
}
