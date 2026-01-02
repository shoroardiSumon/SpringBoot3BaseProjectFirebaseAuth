package com.example.base.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for social login request.
 */
@Data
public class SocialLoginRequest {
    @NotBlank(message = "ID token is required.")
    private String idToken;
}

