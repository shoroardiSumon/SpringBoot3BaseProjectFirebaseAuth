package com.example.base.service.impl;

import com.example.base.dto.UserDto;
import com.example.base.entity.Role;
import com.example.base.entity.User;
import com.example.base.exception.ResourceNotFoundException;
import com.example.base.repository.RoleRepository;
import com.example.base.repository.UserRepository;
import com.example.base.service.UserRoleService;
import com.example.base.utils.UserRoleHelper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of the UserRoleService interface for managing user-role associations.
 */
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleHelper userRoleHelper;
    private final Logger logger = LoggerFactory.getLogger(UserRoleServiceImpl.class);

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void assignRolesToUser(Integer userId, Integer[] roleIds) {
        logger.info("Assigning roles to user ID: {}", userId);
        if (roleIds == null || roleIds.length == 0) {
            logger.error("Role IDs cannot be empty for user ID: {}", userId);
            throw new IllegalArgumentException("Role IDs cannot be empty");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User not found with ID: " + userId);
                });
        List<Role> roles = roleRepository.findAllById(List.of(roleIds));
        if (roles.size() != roleIds.length) {
            logger.error("One or more roles not found for user ID: {}", userId);
            throw new ResourceNotFoundException("One or more roles not found");
        }
        user.getRoles().clear(); // Optional: Clear existing roles
        user.getRoles().addAll(roles);

        userRoleHelper.setUserRoleToFirebaseClaims(user);

        userRepository.save(user);
        logger.info("Successfully assigned roles to user ID: {}", userId);
    }

    /**
     /**
     * {@inheritDoc}
     */
    @Override
    public UserDto getUserWithRoles(Integer userId) {
        logger.info("Retrieving user with roles for ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User not found with ID: " + userId);
                });

        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setRoleIds(user.getRoles().stream()
                .map(Role::getId)
                .toArray(Integer[]::new));
        logger.info("Successfully retrieved user with roles for ID: {}", userId);
        return userDto;
    }
}
