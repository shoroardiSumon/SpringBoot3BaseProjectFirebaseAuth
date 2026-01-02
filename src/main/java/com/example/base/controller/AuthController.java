package com.example.base.controller;

import com.google.firebase.auth.FirebaseAuthException;
import com.example.base.annotation.ValidEmail;
import com.example.base.dto.LoginRequest;
import com.example.base.dto.UserRegistrationRequest;
import com.example.base.entity.User;
import com.example.base.exception.CustomMessagePresentException;
import com.example.base.response.CheckEmailResponse;
import com.example.base.response.CheckOTPResponse;
import com.example.base.response.LoginResponse;
import com.example.base.response.UserRegistrationResponse;
import com.example.base.service.AuthService;
import com.example.base.service.CheckEmailService;
import com.example.base.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

import static com.example.base.constant.ValidatorConstants.ALREADY_EXIST;
import static com.example.base.utils.ResponseBuilder.error;
import static com.example.base.utils.ResponseBuilder.success;
import static org.springframework.http.ResponseEntity.ok;

/**
 * Controller for handling user authentication operations such as registration, login, and email verification.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "API for user operations")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final CheckEmailService checkEmailService;
    private final UserService userService;

    /**
     * Registers a new user and sends an email verification link.
     *
     * @param request the user registration request containing user details
     * @return ResponseEntity containing a JSON object with the registration response and success message
     * @throws CustomMessagePresentException if the email is already registered
     */
    @Operation(summary = "Register a new user", description = "Registers a user and sends an email verification link.")
    @PostMapping("/register")
    public ResponseEntity<JSONObject> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        Optional<User> users = userService.findByEmailExist(request.getEmail());
        if (users.isPresent()) throw new CustomMessagePresentException("This email " + ALREADY_EXIST);
        UserRegistrationResponse response = authService.registerUser(request);
        return ok(success(response, "User registered successfully. Email verification sent.").getJson());
    }

    /**
     * Resends a verification email to an existing user.
     *
     * @param email the email address to resend the verification link to
     * @return ResponseEntity containing a JSON object with the verification link or an error message
     */
    @Operation(summary = "Resend email verification link", description = "Resends a verification email to an existing user.")
    @PostMapping("/resend-verification")
    public ResponseEntity<JSONObject> resendVerificationEmail(@RequestParam String email) {
        try {
            String verificationLink = authService.resendVerificationEmail(email);
            logger.info("Verification email link successfully generated for: {}", email);
            return ok(success(verificationLink).getJson());
        } catch (CustomMessagePresentException ex) {
            logger.error("Error while resending verification email for {}: {}", email, ex.getMessage(), ex);
            return ResponseEntity.badRequest().body(error(null, ex.getMessage()).getJson());
        }
    }

    /**
     * Authenticates a user using a social login ID token.
     *
     * @param request the login request containing the ID token
     * @return ResponseEntity containing a JSON object with the login response and success message
     */
    @Operation(summary = "Authenticate user", description = "Handles user login")
    @PostMapping("/login")
    public ResponseEntity<JSONObject> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        try {
            LoginResponse loginResponse = authService.login(request.getIdToken(), request.getDeviceInfo());
            logger.info("Social login successfully processed for ID token.");

            authService.setIdTokenInCookie(loginResponse.getIdToken(), response, false);
            logger.info("ID token set as a secure HTTP-only cookie");

            return ok(success(loginResponse, "User successfully authenticated and saved.").getJson());
        } catch (CustomMessagePresentException ex) {
            logger.error("Error during social login: {}", ex.getMessage(), ex);
            return ResponseEntity.badRequest().body(error(null, ex.getMessage()).getJson());
        }
    }

    /**
     * Checks if an email is already registered in the system.
     *
     * @param email the email address to check
     * @return ResponseEntity containing a JSON object with the email existence check result
     * @throws IllegalArgumentException if the email format is invalid
     * @throws DataAccessException      if a database error occurs
     */
    @Operation(summary = "Check if Email is Already Registered", description = "Verifies whether the given email exists in the system.")
    @GetMapping("/check-email")
    public ResponseEntity<JSONObject> checkEmail(@RequestParam @Valid @ValidEmail String email) {
        try {
            boolean exists = checkEmailService.emailExists(email);
            CheckEmailResponse response = new CheckEmailResponse();
            response.setExists(exists);
            return ok(success(response, "Email existence check successful.").getJson());
        } catch (IllegalArgumentException e) {
            logger.error("Invalid email provided: {}", email, e);
            return ResponseEntity.badRequest().body(error("Invalid email format.").getJson());
        } catch (DataAccessException e) {
            logger.error("Database error while checking email: {}", email, e);
            return ResponseEntity.badRequest().body(error("Database error. Please try again later.").getJson());
        }
    }

    /**
     * Endpoint for phone number verification after OTP validation.
     * Flow:
     * 1. Mobile app completes Firebase OTP verification
     * 2. Submits the generated ID token here
     * 3. Backend marks the associated phone number as verified
     *
     * @param request Contains Firebase ID token from successful OTP verification
     * @return JSON response with operation status
     * @apiNote Requires valid Firebase ID token with phone authentication claims
     */
    @Operation(summary = "Confirm Phone Verification",
            description = "Finalizes phone verification " +
                    "process after successful OTP validation"
    )
    @PostMapping("/verify-otp")
    public ResponseEntity<JSONObject> verifyOTP(@Valid @RequestBody LoginRequest request) {
        try {
            logger.info("Updating user phone number is verified data ");
            authService.verifyPhoneNumber(request);
            return ok(success(null, "User phone number is verified").getJson());
        } catch (CustomMessagePresentException e) {
            logger.error("Error updating data: {}", e.getMessage());
            return ResponseEntity.badRequest().body(error(null, e.getMessage()).getJson());
        }
    }

    /**
     * Verifies if a Firebase ID token is valid.
     *
     * @param request the login request containing the Firebase ID token
     * @return a response entity containing a JSON object with the verification result (true if valid, otherwise)
     */
    @Operation(summary = "Verify Firebase ID token", description = "Checks if the provided Firebase ID token is valid.")
    @PostMapping("/verify-token")
    public ResponseEntity<JSONObject> verifyToken(@Valid @RequestBody LoginRequest request) {
        try {
            authService.verifyToken(request.getIdToken());
            logger.info("Token verification successful for ID token");
            return ok(success(null, "Token is valid.").getJson());
        } catch (FirebaseAuthException e) {
            logger.warn("Token verification failed for ID token: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(error("Invalid or expired token.").getJson());
        }
    }


    /**
     * Refreshes a Firebase ID token and sets it as a secure HTTP-only cookie.
     *
     * @param request  the login request containing the Firebase ID token
     * @param response the HTTP response to set the cookie
     * @return a response entity containing a JSON object with the refresh result
     */
    @Operation(summary = "Refresh Firebase ID token", description = "Verifies and refreshes the Firebase ID token, setting it as a secure HTTP-only cookie.")
    @PostMapping("/refresh-token")
    public ResponseEntity<JSONObject> refreshToken(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        try {
            authService.verifyToken(request.getIdToken());
            logger.info("Token verification successful for ID token.");

            authService.setIdTokenInCookie(request.getIdToken(), response, false);
            logger.info("ID token set as a secure HTTP-only cookie.");

            return ResponseEntity.ok(success(null, "Token refreshed and set successfully.").getJson());

        } catch (FirebaseAuthException e) {
            logger.warn("Token verification failed for ID token: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(error("Invalid or expired token.").getJson());
        }
    }

    /**
     * Logs out the user by clearing the idToken cookie.
     *
     * @param response the HTTP response to clear the cookie
     * @return ResponseEntity containing a JSON object with the logout success message
     */
    @Operation(summary = "Logout user", description = "Clears the idToken cookie to log out the user.")
    @PostMapping("/logout")
    public ResponseEntity<JSONObject> logout(HttpServletResponse response) {
        authService.setIdTokenInCookie(null, response, true);
        logger.info("User logged out successfully, idToken cookie cleared.");

        return ok(success(null, "User logged out successfully.").getJson());
    }

    /**
     * Validates a One-Time Password (OTP) code for a user.
     * This endpoint verifies if the provided OTP code matches the one generated for the authenticated user.
     * The user is identified by their Firebase UID from the authentication context.
     *
     * @param firebaseUserId The authenticated user's Firebase UID (injected via @AuthenticationPrincipal)
     * @param otpCode        The OTP code to validate (4 digit code typically)
     * @return ResponseEntity containing:
     * - success: boolean indicating if OTP is valid
     * - message: validation result description
     * @throws IllegalArgumentException if the OTP format is invalid
     * @throws DataAccessException      if there's a database error during validation
     * @apiNote The OTP code should be used within its validity period (typically 2 minutes)
     */
    @Operation(summary = "Verified OTP", description = "Verifies if the provided OTP code is valid for the authenticated user.")
    @PostMapping("/validate-otp")
    public ResponseEntity<JSONObject> validationOtpAPi(@AuthenticationPrincipal @NotNull String firebaseUserId,
                                                       @RequestParam String otpCode) {
        try {
            boolean exists = userService.validationOtpAPi(otpCode, firebaseUserId);
            CheckOTPResponse response = new CheckOTPResponse();
            response.setExists(exists);
            return ok(success(response, "OTP validate successful.").getJson());
        } catch (IllegalArgumentException e) {
            logger.error("Invalid OTP provided: {}", otpCode, e);
            return ResponseEntity.badRequest().body(error("Invalid OTP format.").getJson());
        } catch (DataAccessException e) {
            logger.error("Database error while checking OTP: {}", otpCode, e);
            return ResponseEntity.badRequest().body(error("Database error. Please try again later.").getJson());
        }
    }

    /**
     * Regenerates a new One-Time Password (OTP) for the given mobile number.
     * This endpoint invalidates any existing OTP for the mobile number and generates a new one,
     * typically sending it via SMS to the user's device.
     *
     * @param mobile The mobile number in international format (e.g., 8801516787654)
     * @return ResponseEntity containing:
     * - success: boolean indicating if OTP regeneration was successful
     * - message: operation result description
     * @throws IllegalArgumentException if the mobile number format is invalid
     * @throws DataAccessException      if there's a database error during OTP regeneration
     * @apiNote Rate limiting should be applied to prevent OTP spam
     */
    @Operation(summary = "Regenerate OTP", description = "Generates a new OTP for the specified mobile number and invalidates previous OTP.")
    @PostMapping("/regenerate-otp")
    public ResponseEntity<JSONObject> regenerateOptAPi(@RequestParam String mobile) {
        try {
            boolean exists = userService.regenerateOptAPi(mobile);
            CheckOTPResponse response = new CheckOTPResponse();
            response.setExists(exists);
            return ok(success(response, "Regenerate OTP successful.").getJson());
        } catch (IllegalArgumentException e) {
            logger.error("Invalid Regenerate OTP provided: {}", mobile, e);
            return ResponseEntity.badRequest().body(error("Invalid OTP format.").getJson());
        } catch (DataAccessException e) {
            logger.error("Database error while checking OTP: {}", mobile, e);
            return ResponseEntity.badRequest().body(error("Database error. Please try again later.").getJson());
        }
    }

    /**
     * Sends a One-Time Password (OTP) to the authenticated user's registered mobile number.
     * This endpoint generates a new OTP and sends it to the user's mobile number associated
     * with their Firebase account. Typically used during login or sensitive operations.
     *
     * @param firebaseUserId The authenticated user's Firebase UID (injected via @AuthenticationPrincipal)
     * @return ResponseEntity containing:
     * - success: boolean indicating if OTP was sent successfully
     * - message: operation result description
     * @throws IllegalArgumentException if the user's mobile number is not registered
     * @throws DataAccessException      if there's a database error during OTP generation
     * @apiNote The OTP delivery method (SMS, email, etc.) depends on system configuration
     */
    @Operation(summary = "Send OTP", description = "Generates and sends a new OTP to the authenticated user's registered mobile number.")
    @PostMapping("/send-otp")
    public ResponseEntity<JSONObject> sendOtpAPi(@AuthenticationPrincipal @NotNull String firebaseUserId) {
        try {
            boolean exists = userService.sendOtpAPi(firebaseUserId);
            CheckOTPResponse response = new CheckOTPResponse();
            response.setExists(exists);
            return ok(success(response, "OTP Send successful.").getJson());
        } catch (IllegalArgumentException e) {
            logger.error("Invalid request for Firebase UID: {}", firebaseUserId, e);
            return ResponseEntity.badRequest().body(error("Invalid OTP format.").getJson());
        } catch (DataAccessException e) {
            logger.error("Database error while sending OTP for UID: {}", firebaseUserId, e);
            return ResponseEntity.badRequest().body(error("Database error. Please try again later.").getJson());
        }
    }
}
