package com.example.base.repository.impl;

import com.example.base.entity.QRole;
import com.example.base.exception.CustomMessagePresentException;
import com.example.base.repository.RoleRepositoryCustom;
import com.example.base.response.RoleResponse;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementation of {@link RoleRepositoryCustom} for performing custom queries
 * on Role entities using QueryDSL.
 */
@Repository
@RequiredArgsConstructor
public class RoleRepositoryImpl implements RoleRepositoryCustom {

    private static final Logger logger = LoggerFactory.getLogger(RoleRepositoryImpl.class);

    private final JPAQueryFactory queryFactory;
    private QRole role = QRole.role;

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RoleResponse> getRoles(Integer limit, Integer offset) {
        if (limit == null || offset == null || limit < 0 || offset < 0) {
            throw new IllegalArgumentException("Limit and Offset must be non-null and non-negative.");
        }

        try {
            BooleanBuilder conditions = buildRoleConditions();

            List<Tuple> results = queryFactory
                    .select(
                            role.id,
                            role.name,
                            role.createdAt
                    )
                    .from(role)
                    .where(conditions)
                    .orderBy(role.createdAt.desc())
                    .offset(offset)
                    .limit(limit)
                    .fetch();

            return results.stream()
                    .map(tuple -> RoleResponse.builder()
                            .id(tuple.get(role.id) != null ? tuple.get(role.id) : null)
                            .name(tuple.get(role.name))
                            .createdAt(tuple.get(role.createdAt))
                            .build())
                    .collect(Collectors.toList());
        } catch (PersistenceException e) {
            logger.error("Error fetching roles: {}", e.getMessage(), e);
            throw new CustomMessagePresentException("Error fetching roles.");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Integer fetchRolesCount() {
        try {
            BooleanBuilder conditions = buildRoleConditions();

            Long count = queryFactory
                    .select(role.count())
                    .from(role)
                    .where(conditions)
                    .fetchOne();

            return Objects.requireNonNull(count, "Count should not be null").intValue();
        } catch (PersistenceException e) {
            logger.error("Error fetching role count: {}", e.getMessage(), e);
            throw new CustomMessagePresentException("Error fetching role count.");
        }
    }

    /**
     * Builds conditions for filtering roles.
     * <p>
     * Currently excludes roles that have been soft-deleted (i.e., {@code deletedAt IS NOT NULL}).
     *
     * @return a {@link BooleanBuilder} with query conditions applied
     */
    private BooleanBuilder buildRoleConditions() {
        logger.debug("Building role conditions");

        BooleanBuilder conditions = new BooleanBuilder();
        conditions.and(role.deletedAt.isNull());

        logger.debug("Final Conditions built: {}", conditions);
        return conditions;
    }
}

