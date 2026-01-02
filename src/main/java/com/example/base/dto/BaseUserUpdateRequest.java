package com.example.base.dto;

import com.example.base.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public abstract class BaseUserUpdateRequest {
    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String lastName;

    private String address;

    private Gender gender;

    @Size(max = 16)
    @Pattern(regexp = "^\\+?[0-9\\s-]+$")
    private String phoneNumber;
}

