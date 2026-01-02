package com.example.base.repository;

import com.example.base.response.NotificationResponse;

import java.util.List;

/**
 * Custom repository interface for Notification entity.
 * Provides methods to find notifications by recipient ID and read status,
 * with pagination and sorting capabilities.
 */
public interface NotificationRepositoryCustom {
    /**
     * Finds notifications by recipient ID and read status.
     *
     * @param recipientId   the ID of the recipient
     * @param isRead        the read status of the notifications
     * @param sortDirection the direction to sort the results (asc/desc)
     * @param limit         the maximum number of results to return
     * @param offset        the offset for pagination
     * @return a list of NotificationResponse objects matching the criteria
     */
    List<NotificationResponse> findByRecipientIdAndReadStatus(Integer recipientId, Boolean isRead,
                                                              String sortDirection, Integer limit, Integer offset);

    /**
     * Counts the number of notifications for a recipient based on read status.
     *
     * @param recipientId the ID of the recipient
     * @param isRead      the read status of the notifications
     * @return the count of notifications matching the criteria
     */
    Long countByRecipientIdAndReadStatus(Integer recipientId, Boolean isRead);
}


