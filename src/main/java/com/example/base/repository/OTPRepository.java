package com.example.base.repository;

import com.example.base.entity.OTP;
import com.example.base.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository interface for managing OTP (One-Time Password) entities.
 */
public interface OTPRepository extends JpaRepository<OTP, Integer> {

    /**
     * Finds an OTP record by its code and associated user.
     *
     * @param otpCode the OTP code to search for
     * @param user the user associated with the OTP
     * @return an {@link Optional} containing the matching OTP if found, empty otherwise
     */
    Optional<OTP> findByOtpCodeAndUser(String otpCode, User user);

    /**
     * Finds an OTP record by its associated user.
     *
     * @param user the user to search OTP records for
     * @return an {@link Optional} containing the most recent OTP for the user if found, empty otherwise
     * @apiNote Typically returns the most recent OTP when multiple exist for a user
     */
    Optional<OTP> findByUser(User user);
}
