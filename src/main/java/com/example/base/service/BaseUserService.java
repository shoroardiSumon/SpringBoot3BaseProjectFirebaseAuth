package com.example.base.service;

import com.example.base.dto.BaseUserUpdateRequest;
import com.example.base.entity.User;

/**
 * Base interface for user-related services.
 * This interface can be extended by other user service interfaces to provide common functionality.
 */
public interface BaseUserService {
    /** * Updates common user fields based on the provided request.
     *
     * @param user
     * @param request
     */
    public void updateCommonUserFields(User user, BaseUserUpdateRequest request);
}

