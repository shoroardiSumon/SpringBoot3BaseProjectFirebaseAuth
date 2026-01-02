package com.example.base.service.impl;

import com.example.base.dto.UpdateUserRequest;
import com.example.base.entity.User;
import com.example.base.exception.CustomMessagePresentException;
import com.example.base.repository.UserRepository;
import com.example.base.response.CurrentUserResponse;
import com.example.base.service.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Implementation of the CurrentUserService interface.
 */
@Service
@RequiredArgsConstructor
public class CurrentUserServiceImpl implements CurrentUserService {

    private static final Logger logger = LoggerFactory.getLogger(CurrentUserServiceImpl.class);
    private final UserRepository userRepository;

    private static final String USER_JOIN_DATE_FORMAT = "yyyy-MM-dd";

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void setAvatar(MultipartFile file, String firebaseUserId) throws IOException {
        // Validate input
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty.");
        }

        // Retrieve user
        User user = findByFirebaseUserIdOrThrow(firebaseUserId);

        // TODO: Implement avatar upload logic

        // Save user
        userRepository.save(user);
        logger.info("Avatar updated successfully for userId: {}", firebaseUserId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public CurrentUserResponse getCurrentUser(String firebaseUserId) {
        logger.info("Fetching user data for Firebase User ID: {}", firebaseUserId);

        User user = findByFirebaseUserIdOrThrow(firebaseUserId);

        // Prepare response
        CurrentUserResponse response = new CurrentUserResponse();
        response.setId(user.getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setIsEmailVerified(user.getIsEmailVerified());
        response.setStatus(user.getUserStatus() != null ? user.getUserStatus().name() : null);
        response.setFirebaseUserId(user.getFirebaseUserId());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setJoinDate(user.getCreatedAt().format(DateTimeFormatter.ofPattern(USER_JOIN_DATE_FORMAT)));

        logger.info("Successfully fetched user data for Firebase User ID: {}", firebaseUserId);

        return response;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void updateCurrentUser(String firebaseUserId, UpdateUserRequest request) {
        logger.info("Updating user data for Firebase User ID: {}", firebaseUserId);

        User user = findByFirebaseUserIdOrThrow(firebaseUserId);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        userRepository.save(user);
        logger.info("Successfully updated user data for Firebase User ID: {}", firebaseUserId);
    }

    /**
     * Retrieve user by Firebase User ID or throw an exception.
     */
    private User findByFirebaseUserIdOrThrow(String firebaseUserId) {
        return userRepository.findByFirebaseUserId(firebaseUserId)
                .orElseThrow(() -> new CustomMessagePresentException("User does not exist for this Firebase User Id"));
    }
}

