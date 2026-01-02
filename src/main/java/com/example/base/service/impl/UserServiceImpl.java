package com.example.base.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.example.base.dto.UserDto;
import com.example.base.dto.UserRegistrationRequest;
import com.example.base.entity.OTP;
import com.example.base.entity.Role;
import com.example.base.entity.User;
import com.example.base.enums.RoleType;
import com.example.base.enums.UserStatus;
import com.example.base.exception.CustomMessagePresentException;
import com.example.base.exception.ResourceNotFoundException;
import com.example.base.repository.OTPRepository;
import com.example.base.repository.RoleRepository;
import com.example.base.repository.UserRepository;
import com.example.base.response.SMSResponse;
import com.example.base.response.UserRegistrationResponse;
import com.example.base.service.UserService;
import com.example.base.utils.CommonDataHelper;
import com.example.base.utils.PaginatedResponse;
import io.micrometer.common.util.StringUtils;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static com.example.base.constant.ValidatorConstants.EXPIRE_HOURS;
import static com.example.base.constant.ValidatorConstants.EXPIRE_MINUTES;

/**
 * Service implementation for user-related operations including OTP generation, validation,
 * and SMS communication. Handles the complete OTP lifecycle from generation to verification.
 * Implementation of the {@link UserService} interface for managing user-related operations.
 * Provides functionality for user retrieval, registration, and data mapping, integrated with Firebase authentication.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    private static final String OTP_MESSAGE_TEMPLATE = "%s is your One Time Password (OTP).";
    private static final String LOGIN_REQUEST_BODY = "{\"username\":\"admin\",\"password\":\"1234\"}";
    private static final String SMS_REQUEST_BODY_TEMPLATE = "{\"contacts\": [\"%s\"], \"content\": \"%s\", \"language\": \"ENGLISH\"}";
    private static final long MINUTES_TO_MILLIS = 60L * 1000L;
    private static final long HOURS_TO_MILLIS = 60L * 60L * 1000L;
    private static final int MAX_OTP_ATTEMPTS = 3;
    private static final int OTP_UPPER_BOUND = 10000;

    private final UserRepository userRepository;
    private final OTPRepository otpRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final CommonDataHelper commonDataHelper;

    private final RoleRepository roleRepository;

    private final FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    @Value("${api.ami.sms-login-api-url}")
    private String smsLoginApiUrl;
    @Value("${api.ami.sms-send-api-url}")
    private String smsSendApiUrl;

    /**
     * Finds a user by their email address.
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the found {@link User}, or empty if no user is found
     */
    @Override
    public Optional<User> findByEmailExist(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserDto getUserById(Integer id) {
        logger.info("Fetching user by ID: {}", id);
        User user = userRepository.findById(id).orElseThrow(() -> {
            logger.error("User not found with ID: {}", id);
            return new ResourceNotFoundException("User not found with ID: " + id);
        });
        return mapToDto(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaginatedResponse getAllUsers(
            String search,
            String sortNameDirection,
            String sortDateDirection,
            RoleType roleType,
            Integer limit,
            Integer offset
    ) {
        logger.info("Service: Fetching users with filters search{}, sortName{}, sortDate{}, limit: {}, offset: {}",
                search, sortNameDirection, sortDateDirection, limit, offset);
        return userRepository.getUsersWithLimitOffset(search, sortNameDirection, sortDateDirection, roleType, limit, offset);
    }


    /**
     * Validates the provided OTP code against the stored OTP for the given Firebase user.
     *
     * @param otpCode        the OTP code to validate
     * @param firebaseUserId the Firebase user ID to validate against
     * @return true if OTP is valid and not expired
     * @throws CustomMessagePresentException if OTP is invalid, expired, or user not found
     */
    @Override
    public boolean validationOtpAPi(String otpCode, @NotNull String firebaseUserId) {
        User user = findByFirebaseUserIdOrThrow(firebaseUserId);
        Optional<OTP> otpOptional = otpRepository.findByOtpCodeAndUser(otpCode, user);

        if (otpOptional.isEmpty()) {
            logger.error("Invalid OTP for user: {}", firebaseUserId);
            throw new CustomMessagePresentException("Invalid OTP");
        }

        OTP otp = otpOptional.get();

        if (isOtpExpired(otp.getOtpExpiration())) {
            logger.error("OTP expired for user: {}", firebaseUserId);
            throw new CustomMessagePresentException("OTP has expired");
        }

        if (isValidOtp(otp.getOtpCode(), otpCode)) {
            clearOtpAndVerifyUser(otp, user);
            return true;
        }

        logger.error("Invalid OTP code for user: {}", firebaseUserId);
        throw new CustomMessagePresentException("Invalid OTP");
    }

    /**
     * Regenerates a new OTP for the given mobile number and sends it via SMS.
     *
     * @param mobile the mobile number to send OTP to
     * @return true if OTP was successfully regenerated and sent
     * @throws CustomMessagePresentException if mobile is invalid, user is already verified,
     *                                       or rate limit exceeded
     */
    @Override
    public boolean regenerateOptAPi(String mobile) {
        validateMobileInput(mobile);

        User user = findUserByMobile(mobile);
        validateUserNotAlreadyVerified(user);

        Optional<OTP> otpOptional = otpRepository.findByUser(user);

        if (otpOptional.isPresent()) {
            OTP existingOtp = otpOptional.get();
            validateOtpRateLimit(existingOtp);
            updateExistingOtp(existingOtp, mobile);
        } else {
            createNewOtp(user, mobile);
        }

        return true;
    }

    /**
     * Generates and sends a new OTP to the user's registered phone number.
     *
     * @param firebaseUserId the Firebase user ID to send OTP to
     * @return true if OTP was successfully generated and sent
     * @throws CustomMessagePresentException if phone number not found or SMS sending failed
     */
    @Override
    public boolean sendOtpAPi(String firebaseUserId) {
        User user = findByFirebaseUserIdOrThrow(firebaseUserId);

        if (user.getPhoneNumber() == null) {
            throw new CustomMessagePresentException("Phone number not found for user");
        }

        String otpCode = generateOtpCode();

        if (!sendSMSOTP(user.getPhoneNumber(), otpCode)) {
            throw new CustomMessagePresentException("Failed to send OTP");
        }

        saveNewOtp(user, otpCode);
        return true;
    }

    /**
     * Validates that the mobile number input is not blank.
     *
     * @param mobile the mobile number to validate
     * @throws CustomMessagePresentException if mobile number is blank
     */
    private void validateMobileInput(String mobile) {
        if (StringUtils.isBlank(mobile)) {
            logger.error("Mobile number is required");
            throw new CustomMessagePresentException("Mobile number is required");
        }
    }

    /**
     * Retrieves user by mobile number or throws exception if not found.
     *
     * @param mobile the mobile number to search for
     * @return the found User entity
     * @throws CustomMessagePresentException if no user found with the mobile number
     */
    private User findUserByMobile(String mobile) {
        return userRepository.findByPhoneNumber(mobile)
                .orElseThrow(() -> new CustomMessagePresentException("Invalid mobile number"));
    }

    /**
     * Validates that the user's phone number is not already verified.
     *
     * @param user the user to check
     * @throws CustomMessagePresentException if user is already verified
     */
    private void validateUserNotAlreadyVerified(User user) {
        if (Boolean.TRUE.equals(user.getIsPhoneNumberVerified())) {
            logger.info("User already verified: {}", user.getPhoneNumber());
            throw new CustomMessagePresentException("User already verified");
        }
    }

    /**
     * Validates OTP rate limiting constraints.
     *
     * @param existingOtp the existing OTP entity to validate against
     * @throws CustomMessagePresentException if rate limit exceeded or max attempts reached
     */
    private void validateOtpRateLimit(OTP existingOtp) {
        long currentTime = System.currentTimeMillis();

        // Check if within expiration window
        if (existingOtp.getOtpExpiration() > currentTime) {
            long timeDifference = existingOtp.getOtpExpiration() - currentTime;
            String waitTime = formatWaitTime(timeDifference);
            logger.error("Rate limit exceeded. Wait time: {}", waitTime);
            throw new CustomMessagePresentException("Please wait " + waitTime + " before requesting a new OTP");
        }

        // Check if user exceeded max attempts and needs to wait longer
        if (existingOtp.getOtpCount() >= MAX_OTP_ATTEMPTS) {
            long blockEndTime = existingOtp.getOtpExpiration() + (EXPIRE_HOURS * HOURS_TO_MILLIS);
            if (blockEndTime > currentTime) {
                long timeDifference = blockEndTime - currentTime;
                String waitTime = formatWaitTime(timeDifference);
                logger.error("Max attempts exceeded. Block time: {}", waitTime);
                throw new CustomMessagePresentException("Maximum attempts exceeded. Please wait " + waitTime);
            }
            // Reset count if block period has passed
            existingOtp.setOtpCount(0);
        }
    }

    /**
     * Updates an existing OTP with a new code and extends its expiration.
     *
     * @param existingOtp the OTP entity to update
     * @param mobile      the mobile number to send the new OTP to
     * @throws CustomMessagePresentException if SMS sending fails
     */
    private void updateExistingOtp(OTP existingOtp, String mobile) {
        String otpCode = generateOtpCode();

        if (!sendSMSOTP(mobile, otpCode)) {
            throw new CustomMessagePresentException("Failed to send OTP");
        }

        long otpExpiration = System.currentTimeMillis() + (EXPIRE_MINUTES * MINUTES_TO_MILLIS);
        existingOtp.setOtpCode(otpCode);
        existingOtp.setOtpExpiration(otpExpiration);
        existingOtp.setOtpCount(existingOtp.getOtpCount() + 1);
        otpRepository.save(existingOtp);
    }

    /**
     * Creates a new OTP for the given user and mobile number.
     *
     * @param user   the user to create OTP for
     * @param mobile the mobile number to send OTP to
     * @throws CustomMessagePresentException if SMS sending fails
     */
    private void createNewOtp(User user, String mobile) {
        String otpCode = generateOtpCode();

        if (!sendSMSOTP(mobile, otpCode)) {
            throw new CustomMessagePresentException("Failed to send OTP");
        }

        saveNewOtp(user, otpCode);
    }

    /**
     * Checks if OTP has expired based on current time.
     *
     * @param expirationTime the OTP expiration timestamp
     * @return true if OTP has expired, false otherwise
     */
    private boolean isOtpExpired(long expirationTime) {
        return expirationTime < System.currentTimeMillis();
    }

    /**
     * Validates that the provided OTP matches the stored OTP.
     *
     * @param storedOtp   the stored OTP code
     * @param providedOtp the OTP code provided by user
     * @return true if OTP codes match, false otherwise
     */
    private boolean isValidOtp(String storedOtp, String providedOtp) {
        return storedOtp != null && storedOtp.equals(providedOtp);
    }

    /**
     * Clears the used OTP and marks user's phone as verified.
     *
     * @param otp  the OTP entity to clear
     * @param user the user to mark as verified
     */
    private void clearOtpAndVerifyUser(OTP otp, User user) {
        otp.setOtpCode(null);
        otpRepository.save(otp);

        user.setIsPhoneNumberVerified(true);
        userRepository.save(user);
    }

    /**
     * Generates a random 4-digit OTP code.
     *
     * @return the generated OTP code
     */
    private String generateOtpCode() {
        SecureRandom secureRandom = new SecureRandom();
        return String.format("%04d", secureRandom.nextInt(OTP_UPPER_BOUND));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserRegistrationResponse addUser(UserRegistrationRequest request) {
        try {
            FirebaseToken decodedToken = verifyToken(request.getIdToken());
            User savedUser = addOrUpdateUser(decodedToken, request);

            logger.info("User successfully saved with ID: {}", savedUser.getId());

            return UserRegistrationResponse.builder()
                    .id(savedUser.getId())
                    .firstName(savedUser.getFirstName())
                    .lastName(savedUser.getLastName())
                    .email(savedUser.getEmail())
                    .isEmailVerified(savedUser.getIsEmailVerified())
                    .firebaseUserId(savedUser.getFirebaseUserId())
                    .build();
        } catch (FirebaseAuthException e) {
            logger.error("Error occurred during user registration: {}", e.getMessage(), e);
            throw new CustomMessagePresentException(e.getMessage());
        }
    }

    /**
     * Adds a new user or updates an existing user based on Firebase token and request data.
     *
     * @param decodedToken the decoded Firebase token containing user authentication details
     * @param request      the {@link UserRegistrationRequest} containing additional user details
     * @return the saved or updated {@link User} entity
     * @throws IllegalArgumentException if the email is missing or empty in the Firebase token
     */
    private User addOrUpdateUser(FirebaseToken decodedToken, UserRegistrationRequest request) {
        String email = decodedToken.getEmail();
        boolean isEmailVerified = decodedToken.isEmailVerified();
        String firebaseUserId = decodedToken.getUid();

        if (email == null || email.isEmpty()) {
            logger.error("Email is missing in the ID token.");
            throw new IllegalArgumentException("Email is required but not provided by the provider.");
        }

        Optional<User> existingUser = userRepository.findByFirebaseUserId(firebaseUserId);

        User user = existingUser.orElseGet(User::new);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setFirebaseUserId(firebaseUserId);
        user.setEmail(email);
        user.setIsEmailVerified(isEmailVerified);
        user.setUserStatus(isEmailVerified ? UserStatus.Active : UserStatus.Inactive);

        if (request.getRoleIds() != null) {
            logger.info("Assigning roles to user with Firebase ID: {}. Roles: {}", firebaseUserId, request.getRoleIds());
            Set<Role> roles = new HashSet<>();
            for (Integer roleId : request.getRoleIds()) {
                Role role = roleRepository.findById(roleId)
                        .orElseThrow(() -> new ResourceNotFoundException("Role not found with ID: "
                                + roleId));
                roles.add(role);
            }
            user.setRoles(roles);
        }

        return userRepository.save(user);
    }

    /**
     * Verifies a Firebase ID token.
     *
     * @param idToken the Firebase ID token to verify
     * @return the decoded {@link FirebaseToken}
     * @throws FirebaseAuthException if the token verification fails
     */
    private FirebaseToken verifyToken(@NotBlank(message = "idToken is required") String idToken) throws FirebaseAuthException {
        FirebaseToken decodedToken = firebaseAuth.verifyIdToken(idToken);
        logger.info("Successfully verified ID token: {}", idToken);
        return decodedToken;
    }

    /**
     * Maps a {@link User} entity to a {@link UserDto}.
     *
     * @param user the {@link User} entity to map
     * @return the mapped {@link UserDto}
     */
    private UserDto mapToDto(User user) {
        return UserDto.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .firebaseUserId(user.getFirebaseUserId())
                .build();
    }

    /**
     * Maps a {@link UserDto} to a {@link User} entity.
     *
     * @param userDto the {@link UserDto} to map
     * @return the mapped {@link User} entity
     */
    public User mapDtoToEntity(UserDto userDto) {
        User user = new User();
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setEmail(userDto.getEmail());
        user.setFirebaseUserId(userDto.getFirebaseUserId());
        return user;
    }

    /**
     * Creates and saves a new OTP record for the user.
     *
     * @param user    the user to create OTP for
     * @param otpCode the OTP code to store
     */
    private void saveNewOtp(User user, String otpCode) {
        OTP otp = new OTP();
        long otpExpiration = System.currentTimeMillis() + (EXPIRE_MINUTES * UserServiceImpl.MINUTES_TO_MILLIS);
        otp.setUser(user);
        otp.setOtpCode(otpCode);
        otp.setOtpExpiration(otpExpiration);
        otp.setOtpCount(1);
        otpRepository.save(otp);
    }

    /**
     * Sends OTP code to the specified mobile number via SMS.
     *
     * @param mobile  the mobile number to send to
     * @param otpCode the OTP code to send
     * @return true if SMS was successfully sent, false otherwise
     */
    private boolean sendSMSOTP(String mobile, String otpCode) {
        try {
            String token = authenticateAndGetToken();
            return sendSmsWithToken(mobile, otpCode, token);
        } catch (Exception e) {
            logger.error("Failed to send SMS OTP to: {}", mobile, e);
            return false;
        }
    }

    /**
     * Authenticates with the SMS service and retrieves an access token.
     *
     * @return the authentication token
     * @throws RuntimeException if authentication fails
     */
    private String authenticateAndGetToken() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> request = new HttpEntity<>(LOGIN_REQUEST_BODY, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(smsLoginApiUrl, request, String.class);

            SMSResponse loginResponse = objectMapper.readValue(response.getBody(), SMSResponse.class);

            if (loginResponse.getObj() == null || loginResponse.getObj().getToken() == null) {
                throw new RuntimeException("Failed to obtain authentication token");
            }

            return loginResponse.getObj().getToken();
        } catch (Exception e) {
            logger.error("Failed to authenticate with SMS service", e);
            throw new RuntimeException("SMS service authentication failed", e);
        }
    }

    /**
     * Sends SMS using the provided authentication token.
     *
     * @param mobile  the mobile number to send to
     * @param otpCode the OTP code to send
     * @param token   the authentication token
     * @return true if SMS was successfully sent, false otherwise
     */
    private boolean sendSmsWithToken(String mobile, String otpCode, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(token);

            String message = String.format(OTP_MESSAGE_TEMPLATE, otpCode);
            String requestBody = String.format(SMS_REQUEST_BODY_TEMPLATE, mobile, message);

            HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(smsSendApiUrl, request, String.class);

            SMSResponse smsResponse = objectMapper.readValue(response.getBody(), SMSResponse.class);
            return smsResponse.isSuccess();
        } catch (Exception e) {
            logger.error("Failed to send SMS to: {}", mobile, e);
            return false;
        }
    }

    /**
     * Formats milliseconds into a human-readable wait time string.
     *
     * @param timeDifferenceMillis the time difference in milliseconds
     * @return formatted string (e.g., "1 hour and 30 minutes")
     */
    private String formatWaitTime(long timeDifferenceMillis) {
        long hours = timeDifferenceMillis / HOURS_TO_MILLIS;
        long minutes = (timeDifferenceMillis % HOURS_TO_MILLIS) / MINUTES_TO_MILLIS;
        long seconds = (timeDifferenceMillis % MINUTES_TO_MILLIS) / 1000;

        StringBuilder waitTime = new StringBuilder();
        if (hours > 0) {
            waitTime.append(hours).append(" hour").append(hours > 1 ? "s" : "");
        }
        if (minutes > 0) {
            if (!waitTime.isEmpty()) waitTime.append(" and ");
            waitTime.append(minutes).append(" minute").append(minutes > 1 ? "s" : "");
        }
        if (seconds > 0 || waitTime.isEmpty()) {
            if (!waitTime.isEmpty()) waitTime.append(" and ");
            waitTime.append(seconds).append(" second").append(seconds != 1 ? "s" : "");
        }

        return waitTime.toString();
    }

    /**
     * Retrieves user by Firebase User ID or throws an exception.
     *
     * @param firebaseUserId the Firebase user ID to search for
     * @return the found User entity
     * @throws CustomMessagePresentException if no user found with the Firebase ID
     */
    private User findByFirebaseUserIdOrThrow(String firebaseUserId) {
        return userRepository.findByFirebaseUserId(firebaseUserId)
                .orElseThrow(() -> new CustomMessagePresentException("User does not exist for this Firebase User Id"));
    }
}

