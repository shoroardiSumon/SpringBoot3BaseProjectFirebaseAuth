package com.example.base.repository;

import com.example.base.dto.UserRolesDto;
import com.example.base.enums.RoleType;
import com.example.base.response.CustomerInformationResponse;
import com.example.base.utils.PaginatedResponse;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepositoryCustom {
    /**
     * Retrieves a paginated list of users from the database with optional search and sorting capabilities.
     *
     * @param search            optional keyword for case-insensitive search on first name, last name, email, or phone number
     * @param sortNameDirection optional sorting direction for full name ("asc" or "desc")
     * @param sortDateDirection optional sorting direction for creation date ("asc" or "desc")
     * @param limit             number of records to retrieve per page (must be non-null and non-negative)
     * @param offset            number of records to skip before starting to return results (must be non-null and non-negative)
     * @return a {@link PaginatedResponse} containing filtered and sorted user data along with pagination metadata
     */
    PaginatedResponse getUsersWithLimitOffset(String search,
                                              String sortNameDirection,
                                              String sortDateDirection,
                                              RoleType roleType,
                                              Integer limit,
                                              Integer offset);

    /**
     * Retrieves customer information along with organization details for the given user ID.
     *
     * @param userId the ID of the user to retrieve information for
     * @return an Optional containing the CustomerInformationResponse if found, empty Optional otherwise
     */
    Optional<CustomerInformationResponse> getUserWithOrganization(Integer userId);

    /**
     * Finds a user by Firebase ID with their roles loaded.
     *
     * @param firebaseUserId the Firebase authentication ID
     * @return Optional containing user with roles if found, empty otherwise
     */
    UserRolesDto findUserRolesByFirebaseUserId(@Param("firebaseUserId") String firebaseUserId);

    /**
     * Counts the number of users with a specific role type.
     *
     * @param roleType the role type to filter users by
     * @return the count of users with the specified role type
     */
    Long countByRole(RoleType roleType);
}

