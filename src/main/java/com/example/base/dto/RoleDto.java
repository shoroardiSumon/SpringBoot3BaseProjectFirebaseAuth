package com.example.base.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) for transferring Role data between layers.
 * <p>
 * This DTO is used to encapsulate role information such as the unique identifier and name.
 * It includes validation constraints to ensure data integrity.
 */
@Getter
@Setter
public class RoleDto {

    /**
     * Unique identifier of the role.
     * <p>
     * This field is optional during role creation but used for update and retrieval operations.
     */
    private Long id;

    /**
     * Name of the role.
     * <p>
     * Must not be blank and cannot exceed 255 characters.
     */
    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    private String name;
}

