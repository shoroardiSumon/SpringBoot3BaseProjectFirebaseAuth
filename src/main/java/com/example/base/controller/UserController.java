package com.example.base.controller;

import com.example.base.dto.UserDto;
import com.example.base.dto.UserRegistrationRequest;
import com.example.base.entity.User;
import com.example.base.enums.RoleType;
import com.example.base.exception.CustomMessagePresentException;
import com.example.base.response.UserRegistrationResponse;
import com.example.base.response.UserResponse;
import com.example.base.service.UserService;
import com.example.base.utils.PaginatedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

import static com.example.base.constant.ValidatorConstants.ALREADY_EXIST;
import static com.example.base.utils.ResponseBuilder.*;

/**
 * REST controller for managing user-related operations.
 * Provides endpoints for user registration, retrieval by ID, and fetching all users.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management operations")
public class UserController {

    /**
     * Service for handling user-related business logic.
     */
    private final UserService userService;
    private final Logger logger = LoggerFactory.getLogger(UserController.class);

    /**
     * Registers a new user and sends an email verification link.
     *
     * @param request the {@link UserRegistrationRequest} containing user registration details
     * @return a {@link ResponseEntity} containing a JSON object with the registration response and success message
     * @throws CustomMessagePresentException if the email already exists
     */
    @Operation(summary = "Add a new user", description = "Add a user and send an email verification link.")
    @PostMapping("/add-user")
    public ResponseEntity<JSONObject> addUser(@Valid @RequestBody UserRegistrationRequest request) {

        logger.info("Registering new user with email: {}", request.getEmail());

        try {
            Optional<User> users = userService.findByEmailExist(request.getEmail());
            if (users.isPresent()) {
                throw new CustomMessagePresentException("This email " + ALREADY_EXIST);
            }

            UserRegistrationResponse response = userService.addUser(request);

            logger.info("User registered successfully. Email verification sent to: {}", request.getEmail());
            return ResponseEntity.ok(success(response, "User registered successfully. Email verification sent.").getJson());
        } catch (CustomMessagePresentException e) {
            logger.error("Error registering user with email: {}", request.getEmail(), e);
            return ResponseEntity.badRequest().body(error(null, e.getMessage()).getJson());
        }
    }

    /**
     * Retrieves a user by their ID.
     *
     * @param id the ID of the user to retrieve
     * @return a {@link ResponseEntity} containing a JSON object with the user details and success message
     */
    @Operation(summary = "Get user by ID")
    @GetMapping("/{id}")
    public ResponseEntity<JSONObject> getUserByID(@PathVariable Integer id) {

        logger.info("Fetching user with ID: {}", id);

        try {
            UserDto userDto = userService.getUserById(id);
            UserResponse response = UserResponse.from(userService.mapDtoToEntity(userDto));

            logger.info("Successfully retrieved user with ID: {}", id);
            return ResponseEntity.ok(success(response, "User retrieved successfully.").getJson());
        } catch (CustomMessagePresentException e) {
            logger.error("Error retrieving user with ID: {}", id, e);
            return ResponseEntity.badRequest().body(error(null, e.getMessage()).getJson());
        }
    }

    /**
     * Retrieves all users from the database.
     *
     * @return a {@link ResponseEntity} containing a JSON object with a list of user details and success message
     */
    @Operation(summary = "Get paginated list of users")
    @GetMapping
    public ResponseEntity<JSONObject> getAllUsers(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "sortName", required = false) String sortNameDirection,
            @RequestParam(value = "sortDate", required = false) String sortDateDirection,
            @RequestParam(value = "roleType", required = false) RoleType roleType,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit,
            @RequestParam(value = "offset", defaultValue = "0") Integer offset) {

        logger.info("Fetching paginated users with filters - search:{}, sortName: {}, sortDate: {}, limit: {}, offset: {}",
                search, sortNameDirection, sortDateDirection, limit, offset);

        try {
            PaginatedResponse response = userService.getAllUsers(
                    search,
                    sortNameDirection,
                    sortDateDirection,
                    roleType,
                    limit,
                    offset);
            logger.info("Successfully retrieved paginated users");
            return ResponseEntity.ok(paginatedSuccess(response).getJson());
        } catch (CustomMessagePresentException e) {
            logger.error("Error retrieving paginated users", e);
            return ResponseEntity.badRequest().body(error(null, e.getMessage()).getJson());
        }
    }

}
