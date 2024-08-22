package com.rm.profile_service.mapper;

import com.rm.profile_service.dto.request.UserCreationRequest;
import com.rm.profile_service.dto.response.UserResponse;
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
