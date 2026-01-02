package com.example.base.service;

import com.example.base.dto.UserDto;
import com.example.base.dto.UserRegistrationRequest;
import com.example.base.entity.User;
import com.example.base.enums.RoleType;
import com.example.base.response.UserRegistrationResponse;
import com.example.base.utils.PaginatedResponse;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

/**
 * Service interface for managing user-related operations.
 */
public interface UserService {

    /**
     * Checks if a user exists by their email address and returns an optional user entity.
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the {@link User} if found, or empty if not found
     */
    Optional<User> findByEmailExist(String email);

    /**
     * Retrieves a user by their ID and maps it to a DTO.
     *
     * @param id the ID of the user to retrieve
     * @return the {@link UserDto} containing the user's details
     */
    UserDto getUserById(Integer id);

    /**
     * Retrieves a paginated list of users from the database with optional search and sorting criteria.
     *
     * @param search            optional search keyword to filter users by first name, last name, email, or phone number
     * @param sortNameDirection sorting direction for full name; accepts "asc" or "desc" (optional)
     * @param sortDateDirection sorting direction for created date; accepts "asc" or "desc" (optional)
     * @param limit             maximum number of users to retrieve
     * @param offset            number of users to skip (used for pagination)
     * @return a {@link PaginatedResponse} containing a list of {@link UserDto} and pagination metadata
     */
    PaginatedResponse getAllUsers(
            String search,
            String sortNameDirection,
            String sortDateDirection,
            RoleType roleType,
            Integer limit,
            Integer offset);


    /**
     * Registers a new user or updates an existing one based on the provided request data.
     *
     * @param request the {@link UserRegistrationRequest} containing user registration details
     * @return a {@link UserRegistrationResponse} with the registered user's details
     */
    UserRegistrationResponse addUser(UserRegistrationRequest request);

    /**
     * Maps a {@link UserDto} to a {@link User} entity.
     *
     * @param userDto the {@link UserDto} to map
     * @return the mapped {@link User} entity
     */
    User mapDtoToEntity(UserDto userDto);

    /**
     * Validates user's OTP code.
     */
    boolean validationOtpAPi(String otpCode, @NotNull String firebaseUserId);

    /**
     * Generates new OTP for mobile number.
     */
    boolean regenerateOptAPi(String mobile);

    /**
     * Sends OTP to user's registered device.
     */
    boolean sendOtpAPi(@NotNull String firebaseUserId);

}
