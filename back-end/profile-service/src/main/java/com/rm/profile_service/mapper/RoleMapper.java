package com.rm.profile_service.mapper;

import com.rm.profile_service.dto.request.RoleRequest;
import com.rm.profile_service.dto.response.RoleResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    Role toRole(RoleRequest request);
    RoleResponse toRoleResponse(Role role);
}
