package com.rm.identity_service.mapper;

import com.rm.identity_service.dto.request.ProfileCreationRequest;
import com.rm.identity_service.dto.request.UserCreationRequest;
import com.rm.identity_service.dto.response.UserResponse;
import com.rm.identity_service.entity.Role;
import com.rm.identity_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "roles", ignore = true)
    User toUser(UserCreationRequest request);
    @Mapping(target = "roles", expression = "java(mapRoles(user.getRoles()))")
    UserResponse toUserResponse(User user);

    // Custom mapping logic for roles
    default Set<String> mapRoles(Set<Role> roles) {
        return roles.stream()
                .map(role -> role.getRoleType().name())
                .collect(Collectors.toSet());
    }
}
