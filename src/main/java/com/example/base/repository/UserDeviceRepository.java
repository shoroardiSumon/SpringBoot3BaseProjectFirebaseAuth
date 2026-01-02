package com.example.base.repository;

import com.example.base.entity.UserDevices;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserDeviceRepository extends JpaRepository<UserDevices, Integer> {
    /**
     * Finds a user device by user ID and FCM token.
     *
     * @param userId   the ID of the user
     * @param fcmToken the FCM token of the device
     * @return an Optional containing the UserDevice if found, empty otherwise
     */
    Optional<UserDevices> findByUserIdAndFcmToken(Integer userId, String fcmToken);
}

