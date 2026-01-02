package com.example.base.repository.impl;

import com.example.base.dto.UserDto;
import com.example.base.dto.UserRolesDto;
import com.example.base.entity.*;
import com.example.base.enums.RoleType;
import com.example.base.exception.CustomMessagePresentException;
import com.example.base.repository.UserRepositoryCustom;
import com.example.base.response.CustomerInformationResponse;
import com.example.base.response.MediaStorageResponse;
import com.example.base.utils.CommonDataHelper;
import com.example.base.utils.PaginatedResponse;
import com.example.base.utils.PaginationParameters;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Slf4j
public class UserRepositoryImpl implements UserRepositoryCustom {

    private final JPAQueryFactory queryFactory;
    private final CommonDataHelper commonDataHelper;
    private final QUser user = QUser.user;
    private final QRole role = QRole.role;
    private final QCountry country = QCountry.country;
    private final QOrganization organization = QOrganization.organization;
    private final QBusinessType businessType = QBusinessType.businessType;
    private final QMediaStorage mediaStorage = QMediaStorage.mediaStorage;
    private final QOrganizationUser organizationUser = QOrganizationUser.organizationUser;


    /**
     * {@inheritDoc}
     */
    @Override
    public PaginatedResponse getUsersWithLimitOffset(
            String search,
            String sortNameDirection,
            String sortDateDirection,
            RoleType roleType,
            Integer limit,
            Integer offset) {

        log.info("Fetching users with filter search{}, sortName{}, sortDate{}, roleType{}, limit: {}, offset: {}",
                search,
                sortNameDirection,
                sortDateDirection,
                roleType,
                limit,
                offset);

        if (limit == null || offset == null || limit < 0 || offset < 0) {
            throw new IllegalArgumentException("Limit and Offset must be non-null and non-negative.");
        }

        Map<String, Object> maps = new HashMap<>();
        PaginatedResponse response = new PaginatedResponse();

        try {
            QUser user = QUser.user;
            QRole role = QRole.role;

            // Build where conditions - now buildRoleCondition uses EXISTS subquery
            BooleanBuilder whereClause = buildConditions(search);
            whereClause.and(buildRoleCondition(roleType));

            // Get total count with role filtering
            long totalCount = queryFactory
                    .selectFrom(user)
                    .where(whereClause)
                    .fetchCount();

            List<OrderSpecifier<?>> orderSpecifiers = buildOrderSpecifiers(sortNameDirection, sortDateDirection);

            // Fetch users with role filtering
            List<Tuple> tuples = queryFactory
                    .select(
                            user.firebaseUserId,
                            user.firstName,
                            user.lastName,
                            user.email,
                            user.createdAt,
                            user.id,
                            role.id
                    )
                    .from(user)
                    .leftJoin(user.roles, role) // Join roles to filter by role type
                    .where(whereClause)
                    .orderBy(orderSpecifiers.toArray(new OrderSpecifier[0]))
                    .offset(offset)
                    .limit(limit)
                    .fetch();

            // Group tuples by user ID to combine roles for each user
            Map<Integer, List<Tuple>> groupedByUser = tuples.stream()
                    .collect(Collectors.groupingBy(tuple -> tuple.get(user.id)));

            List<UserDto> userDtos = groupedByUser.values().stream()
                    .map(userTuples -> {
                        Tuple firstTuple = userTuples.get(0); // Get user info from first tuple

                        // Collect all role IDs for this user
                        Integer[] roleIds = userTuples.stream()
                                .map(tuple -> tuple.get(role.id))
                                .filter(Objects::nonNull) // Handle potential nulls
                                .toArray(Integer[]::new);

                        return UserDto.builder()
                                .firstName(firstTuple.get(user.firstName))
                                .lastName(firstTuple.get(user.lastName))
                                .email(firstTuple.get(user.email))
                                .firebaseUserId(firstTuple.get(user.firebaseUserId))
                                .id(firstTuple.get(user.id))
                                .roleIds(roleIds)
                                .build();
                    })
                    .collect(Collectors.toList());

            PaginationParameters.getData(maps, offset, totalCount, limit, userDtos);
            commonDataHelper.getCommonData(maps, response, userDtos);

            return response;

        } catch (PersistenceException e) {
            log.error("Error fetching users: {}", e.getMessage(), e);
            throw new CustomMessagePresentException("Error fetching users.");
        }
    }

    /**
     * Builds dynamic search conditions for filtering users by full name or email.
     * Converts the input search string to lowercase and applies partial matching (LIKE)
     * against the concatenated full name (firstName + lastName) and email fields.
     *
     * @param search the search term to filter users (can be null or empty)
     * @return a {@link BooleanBuilder} representing the search conditions
     */
    private BooleanBuilder buildConditions(String search) {
        BooleanBuilder builder = new BooleanBuilder();

        if (search != null && !search.trim().isEmpty()) {
            String term = "%" + search.toLowerCase().trim() + "%";
            builder.andAnyOf(
                    user.firstName.concat(" ").concat(user.lastName).lower().like(term),
                    user.email.lower().like(term)
            );
        }
        return builder;
    }

    /**
     * Builds role-based filtering conditions for users using QueryDSL EXISTS subquery.
     * Special handling for ADMIN role type - shows all admin users.
     *
     * @param roleType the role type to filter by (can be null)
     * @return a {@link BooleanBuilder} representing the role-based conditions
     */
    private BooleanBuilder buildRoleCondition(RoleType roleType) {
        BooleanBuilder builder = new BooleanBuilder();

        if (roleType != null) {
            QUser user = QUser.user;
            QRole role = QRole.role;

            // Create alias for subquery to avoid conflicts
            QRole subRole = new QRole("subRole");
            QUser subUser = new QUser("subUser");

            if (roleType == RoleType.ADMIN) {
                // Special case: show all admin users
                List<String> adminRoleLabels = getAllAdminRoles().stream()
                        .map(RoleType::getLabel)
                        .collect(Collectors.toList());

                BooleanExpression existsCondition = JPAExpressions
                        .selectOne()
                        .from(subUser)
                        .join(subUser.roles, subRole)
                        .where(subUser.id.eq(user.id).and(subRole.name.in(adminRoleLabels)))
                        .exists();

                builder.and(existsCondition);
            } else {
                // Exact match for specific roles
                BooleanExpression existsCondition = JPAExpressions
                        .selectOne()
                        .from(subUser)
                        .join(subUser.roles, subRole)
                        .where(subUser.id.eq(user.id).and(subRole.name.eq(roleType.getLabel())))
                        .exists();

                builder.and(existsCondition);
            }
        }
        return builder;
    }

    /**
     * Returns all role types that are considered admin roles.
     *
     * @return List of admin role types
     */
    private List<RoleType> getAllAdminRoles() {
        return Arrays.asList(
                RoleType.ADMIN,
                RoleType.SYSTEM_ADMIN,
                RoleType.FINANCE_ADMIN,
                RoleType.MODERATOR,
                RoleType.HR_ADMIN,
                RoleType.SUPER_ADMIN
        );
    }

    /**
     * Builds a list of QueryDSL order specifiers based on user-specified sorting directions.
     * If no sorting direction is provided, defaults to sorting by created date descending.
     *
     * @param sortNameDirection sorting direction for full name ("asc" or "desc"), nullable
     * @param sortDateDirection sorting direction for creation date ("asc" or "desc"), nullable
     * @return list of {@link OrderSpecifier} for QueryDSL queries
     */
    private List<OrderSpecifier<?>> buildOrderSpecifiers(String sortNameDirection, String sortDateDirection) {
        List<OrderSpecifier<?>> orders = new ArrayList<>();
        // Name sorting
        if (sortNameDirection != null) {
            Order nameOrder = "asc".equalsIgnoreCase(sortNameDirection) ? Order.ASC : Order.DESC;
            orders.add(new OrderSpecifier<>(nameOrder, user.firstName.concat(" ").concat(user.lastName)));
        }
        // Date sorting
        if (sortDateDirection != null) {
            Order dateOrder = "asc".equalsIgnoreCase(sortDateDirection) ? Order.ASC : Order.DESC;
            orders.add(new OrderSpecifier<>(dateOrder, user.createdAt));
        }
        // Default sorting if none specified
        if (orders.isEmpty()) {
            orders.add(user.createdAt.desc());
        }
        return orders;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<CustomerInformationResponse> getUserWithOrganization(Integer userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("User ID must be a positive number");
        }

        try {
            Tuple result = queryFactory
                    .select(
                            user.id,
                            user.firstName,
                            user.lastName,
                            user.email,
                            user.address,
                            user.gender,
                            user.phoneNumber,
                            user.identificationType,
                            user.identificationNumber,
                            user.zipCode,
                            country.countryCode,
                            organization.id,
                            organization.name,
                            organization.email,
                            organization.phoneNumber,
                            organization.address,
                            organization.tradeLicense,
                            organization.websiteUrl,
                            businessType.id,
                            businessType.name
                    )
                    .from(user)
                    .leftJoin(organizationUser).on(organizationUser.user.id.eq(user.id))
                    .leftJoin(organization).on(organization.id.eq(organizationUser.organization.id))
                    .leftJoin(businessType).on(businessType.id.eq(organization.businessType.id))
                    .leftJoin(country).on(user.country.countryCode.eq(country.countryCode))
                    .where(user.id.eq(userId))
                    .orderBy(organization.createdAt.desc())
                    .fetchFirst();

            if (result == null) {
                return Optional.empty();
            }

            CustomerInformationResponse response = CustomerInformationResponse.builder()
                    .firstName(result.get(user.firstName))
                    .lastName(result.get(user.lastName))
                    .email(result.get(user.email))
                    .address(result.get(user.address))
                    .gender(result.get(user.gender))
                    .phoneNumber(result.get(user.phoneNumber))
                    .identificationType(result.get(user.identificationType))
                    .identificationNumber(result.get(user.identificationNumber))
                    .zipCode(result.get(user.zipCode))
                    .countryCode(result.get(country.countryCode))
                    .organizationId(result.get(organization.id))
                    .organizationName(result.get(organization.name))
                    .organizationEmail(result.get(organization.email))
                    .organizationPhoneNumber(result.get(organization.phoneNumber))
                    .organizationAddress(result.get(organization.address))
                    .tradeLicense(result.get(organization.tradeLicense))
                    .websiteUrl(result.get(organization.websiteUrl))
                    .businessTypeId(result.get(businessType.id))
                    .businessTypeName(result.get(businessType.name))
                    .build();

            // Fetch media storage
            List<MediaStorageResponse> mediaStorageResponse = queryFactory
                    .select(Projections.constructor(
                            MediaStorageResponse.class,
                            mediaStorage.referenceType,
                            mediaStorage.externalId,
                            mediaStorage.url
                    ))
                    .from(mediaStorage)
                    .where(mediaStorage.referenceId.eq(userId))
                    .fetch();

            // Rebuild the response with the additional fields that couldn't be set in the initial builder
            response = response.toBuilder()
                    .mediaStorage(mediaStorageResponse)
                    .build();
            return Optional.of(response);
        } catch (PersistenceException e) {
            log.error("Error fetching user with organization details: {}", e.getMessage(), e);
            throw new CustomMessagePresentException("Error fetching user details.");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserRolesDto findUserRolesByFirebaseUserId(String firebaseUserId) {
        List<Tuple> results = queryFactory
                .select(
                        user.id,
                        role.name
                )
                .from(user)
                .leftJoin(user.roles, role)  // Join through the relationship
                .where(user.firebaseUserId.eq(firebaseUserId))
                .fetch();

        if (results.isEmpty()) {
            return null;
        }

        Integer userId = results.get(0).get(user.id);
        Set<String> roleNames = results.stream()
                .map(tuple -> tuple.get(role.name))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return new UserRolesDto(userId, roleNames);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Long countByRole(RoleType roleType) {
        return queryFactory
                .select(user.count())
                .from(user)
                .where(JPAExpressions
                        .selectOne()
                        .from(role)
                        .where(
                                user.roles.contains(role),
                                role.name.eq(roleType.name())
                        )
                        .exists())
                .fetchOne();
    }

}

