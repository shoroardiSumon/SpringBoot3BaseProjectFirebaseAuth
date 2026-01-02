package com.example.base.service;

import com.example.base.dto.LoginRequest;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.example.base.dto.DeviceInfo;
import com.example.base.dto.LoginRequest;
import com.example.base.dto.UserRegistrationRequest;
import com.example.base.response.LoginResponse;
import com.example.base.response.UserRegistrationResponse;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Service interface for user authentication and registration.
 */
public interface AuthService {

    /**
     * Registers a new user and sends a verification email.
     *
     * @param request User registration request data.
     * @return User registration response.
     */
    UserRegistrationResponse registerUser(UserRegistrationRequest request);

    /**
     * Sends an email verification link to an existing user.
     *
     * @param email Email of the user.
     * @return email verification link
     */
    String resendVerificationEmail(String email);

    /**
     * Authenticates a user using a Firebase ID token.
     *
     * @param idToken The Firebase ID token.
     * @param deviceInfo Device information containing FCM token and optional device name.
     * @return LoginResponse containing authentication details.
     */
    LoginResponse login(String idToken, DeviceInfo deviceInfo);

    /**
     * Verifies a user's phone number using a Firebase ID token.
     *
     * This method performs the following steps:
     *
     *    Validates the Firebase ID token
     *     Retrieves the corresponding user by Firebase UID
     *     Ensures the user has a registered phone number
     *     Marks the phone number as verified (if not already verified)
     *
     *
     * @param request the login request containing the Firebase ID token
     */
    void verifyPhoneNumber(LoginRequest request);

    /**
     * Verifies a Firebase ID token and returns the decoded token information.
     *
     * @param idToken The Firebase ID token to verify
     * @return Decoded Firebase token containing user information
     * @throws FirebaseAuthException If the token is invalid, expired, or verification fails
     */
    FirebaseToken verifyToken(String idToken) throws FirebaseAuthException;

    /**
     * Creates and configures an HTTP-only cookie for the idToken.
     *
     * @param idToken   The ID token to set in the cookie, or null to clear the cookie (for logout).
     * @param response  The HTTP response to add the cookie to.
     * @param isLogout  Flag to indicate if the cookie should be cleared (for logout).
     */
    void setIdTokenInCookie(String idToken, HttpServletResponse response, boolean isLogout);
}
