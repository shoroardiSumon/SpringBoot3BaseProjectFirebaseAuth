package com.example.base.repository;

import com.example.base.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for {@link Role} entity.
 * <p>
 * Provides standard CRUD operations and custom queries for active (non-deleted) roles.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Integer>, RoleRepositoryCustom {

    /**
     * Finds a specific active (not soft-deleted) role by its ID.
     *
     * @param id the unique ID of the role
     * @return an {@link Optional} containing the role if found and not soft-deleted
     */
    Optional<Role> findByIdAndDeletedAtIsNull(Integer id);

    /**
     * Finds a specific active (not soft-deleted) role by its name.
     *
     * @param name the unique name of the role
     * @return an {@link Optional} containing the role if found and not soft-deleted
     */
    Optional<Role> findByNameAndDeletedAtIsNull(String name);


    boolean existsByName(String name);
}

