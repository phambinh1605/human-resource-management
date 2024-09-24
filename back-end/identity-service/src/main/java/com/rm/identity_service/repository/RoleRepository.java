package com.rm.identity_service.repository;

import com.rm.commonlibrary.enums.RoleType;
import com.rm.identity_service.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRoleType(RoleType roleType);
    boolean existsByRoleType(RoleType roleType);
}
