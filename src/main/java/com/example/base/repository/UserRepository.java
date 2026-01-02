package com.example.base.repository;

import com.example.base.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link User} entities.
 * Provides CRUD operations and custom query methods for user management.
 * Extends {@link JpaRepository} for JPA functionality and
 * {@link QuerydslPredicateExecutor} for type-safe queries.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer>, QuerydslPredicateExecutor<User>, UserRepositoryCustom {

    /**
     * Finds a user by their email address.
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the user if found, empty otherwise
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds a user by their Firebase User ID.
     *
     * @param firebaseUserId the Firebase User ID to search for
     * @return an {@link Optional} containing the user if found, empty otherwise
     */
    Optional<User> findByFirebaseUserId(String firebaseUserId);

    /**
     * Checks whether a user exists with the given email address.
     *
     * @param email the email address to check
     * @return true if a user exists with the given email, false otherwise
     */
    boolean existsByEmail(String email);


    /**
     * Finds a user by their phoneNumber.
     *
     * @param phoneNumber the phoneNumber to search for
     * @return an {@link Optional} containing the user if found, empty otherwise
     */
    Optional<User> findByPhoneNumber(String phoneNumber);

    /**
     * Finds a user by their Firebase User ID, eagerly fetching associated roles.
     *
     * @param firebaseUserId the Firebase User ID to search for
     * @return an {@link Optional} containing the user with roles if found, empty otherwise
     */
    @Query("SELECT u FROM User u " +
            "LEFT JOIN FETCH u.roles " +
            "WHERE u.firebaseUserId = :firebaseUserId")
    Optional<User> findByFirebaseUserIdWithRoles(@Param("firebaseUserId") String firebaseUserId);

    /**
     * Finds distinct users by their role name.
     *
     * @param roleType the role name to search for
     * @return a list of distinct users with the specified role
     */
    List<User> findDistinctByRoles_Name(String roleType);

    /**
     * Find all super admins who are active.
     *
     * @return list of active super admins
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.name = 'SUPER_ADMIN' AND u.chatUserStatus = ACTIVE")
    List<User> findAllActiveSuperAdmins();
}
