package com.rm.profile_service.service;

import com.rm.profile_service.dto.request.RoleRequest;
import com.rm.profile_service.dto.response.RoleResponse;
import com.rm.profile_service.mapper.RoleMapper;
import com.rm.profile_service.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RoleService {
    RoleRepository roleRepository;
    RoleMapper roleMapper;

    public RoleResponse createRole(RoleRequest request) {
        Role role = roleMapper.toRole(request);
        if(roleRepository.existsByRoleType(role.getRoleType())){
            return null;
        }
        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

}
