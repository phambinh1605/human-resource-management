package com.rm.identity_service.repository;

import com.rm.identity_service.entity.Role;
import com.rm.identity_service.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByRoleType(RoleType roleType);
    boolean existsByRoleType(RoleType roleType);
}
