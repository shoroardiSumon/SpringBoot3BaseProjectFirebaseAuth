package com.example.base.service.impl;

import com.example.base.dto.RoleDto;
import com.example.base.entity.Role;
import com.example.base.exception.ResourceNotFoundException;
import com.example.base.repository.RoleRepository;
import com.example.base.response.RoleResponse;
import com.example.base.service.RoleService;
import com.example.base.utils.CommonDataHelper;
import com.example.base.utils.PaginatedResponse;
import com.example.base.utils.PaginationParameters;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service implementation for managing roles.
 * <p>
 * Provides methods to create, update, retrieve, delete, and paginate roles.
 * Utilizes {@link RoleRepository} for database operations and
 * {@link CommonDataHelper} for assembling common response data.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    private final CommonDataHelper commonDataHelper;
    private final RoleRepository roleRepository;
    private final Logger logger = LoggerFactory.getLogger(RoleServiceImpl.class);

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public RoleDto createRole(RoleDto roleDto) {
        String roleName = roleDto.getName().trim().toUpperCase();
        logger.info("Creating new role with name : {}", roleName);

        // Check if role already exists
        if (roleRepository.existsByName(roleName)) {
            throw new IllegalArgumentException("Role with name '" + roleName + "' already exists.");
        }

        // Create and save new role
        Role role = new Role();
        role.setName(roleName);
        Role savedRole = roleRepository.save(role);

        logger.info("Successfully created role with ID: {}", savedRole.getId());
        return mapToDto(savedRole);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void updateRole(Integer id, RoleDto roleDto) {
        logger.info("Updating role with ID: {}", id);

        // Retrieve the existing role
        Role role = findRoleById(id);

        // Update the role fields
        role.setName(roleDto.getName());

        // Persist the updated role
        roleRepository.save(role);
        logger.info("Successfully updated role with ID: {}", id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public RoleDto getRoleById(Integer id) {
        logger.info("Retrieving role with ID: {}", id);

        Role role = findRoleById(id);

        logger.info("Successfully retrieved role with ID: {}", id);
        return mapToDto(role);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PaginatedResponse getRoles(Integer limit, Integer offset) {
        logger.info("Service: Fetching roles with limit: {}, offset: {}", limit, offset);

        PaginatedResponse response = new PaginatedResponse();
        Map<String, Object> map = new HashMap<>();

        // Fetch roles and total count
        List<RoleResponse> roleResponses = roleRepository.getRoles(limit, offset);
        Integer totalCount = roleRepository.fetchRolesCount();

        // Populate response data with pagination and common data
        PaginationParameters.getData(map, offset, Long.valueOf(totalCount), limit, roleResponses);
        commonDataHelper.getCommonData(map, response, roleResponses);

        return response;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteRole(Integer id) {
        logger.info("Deleting role with ID: {}", id);

        Role role = findRoleById(id);
        role.setDeletedAt(OffsetDateTime.now());
        roleRepository.save(role);
        logger.info("Successfully deleted role with ID: {}", id);
    }

    /**
     * Helper method to find a role by ID ensuring it is not deleted.
     *
     * @param id The ID of the role
     * @return The found Role entity
     * @throws ResourceNotFoundException if the role does not exist or is deleted
     */
    private Role findRoleById(Integer id) {
        return roleRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with ID: " + id));
    }

    /**
     * Helper method to map Role entity to RoleDto.
     *
     * @param role The Role entity to map
     * @return The mapped RoleDto
     */
    private RoleDto mapToDto(Role role) {
        RoleDto roleDto = new RoleDto();
        roleDto.setId(Long.valueOf(role.getId()));
        roleDto.setName(role.getName());
        return roleDto;
    }
}

