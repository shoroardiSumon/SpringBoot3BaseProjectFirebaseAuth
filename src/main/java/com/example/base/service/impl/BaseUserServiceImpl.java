package com.example.base.service.impl;

import com.example.base.dto.BaseUserUpdateRequest;
import com.example.base.entity.User;
import com.example.base.exception.CustomMessagePresentException;
import com.example.base.repository.UserRepository;
import com.example.base.service.BaseUserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Implementation of the BaseUserService interface.
 * Provides common user field update functionality.
 */
@Component
@RequiredArgsConstructor
public class BaseUserServiceImpl implements BaseUserService {
    private static final Logger logger = LoggerFactory.getLogger(BaseUserServiceImpl.class);
    private final UserRepository userRepository;

    /**
     * {@inheritDoc}
     */
    @Override
    public void updateCommonUserFields(User user, BaseUserUpdateRequest request) {
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setAddress(request.getAddress());
        user.setGender(request.getGender());
        updatePhoneNumber(user, request.getPhoneNumber());
    }

    /**
     * Updates the phone number of the user.
     * If the new phone number is different from the current one, it checks for uniqueness.
     *
     * @param user           The user whose phone number is to be updated.
     * @param newPhoneNumber The new phone number to set.
     */
    private void updatePhoneNumber(User user, String newPhoneNumber) {
        if (Objects.isNull(user.getPhoneNumber()) || !user.getPhoneNumber().equals(newPhoneNumber)) {
            logger.info("Updating phone number for user: {}", user.getId());
            if (userRepository.findByPhoneNumber(newPhoneNumber).isPresent()) {
                logger.error("Phone number already in use: {}", newPhoneNumber);
                throw new CustomMessagePresentException("Phone Number Already Used");
            }
            user.setPhoneNumber(newPhoneNumber);
            user.setIsPhoneNumberVerified(false);
        }
    }
}

