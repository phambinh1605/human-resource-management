package com.rm.identity_service.service;

import com.rm.identity_service.dto.request.UserCreationRequest;
import com.rm.identity_service.dto.response.UserResponse;
import com.rm.identity_service.entity.Role;
import com.rm.identity_service.entity.User;
import com.rm.identity_service.mapper.UserMapper;
import com.rm.identity_service.repository.RoleRepository;
import com.rm.identity_service.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserService {
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    UserMapper userMapper;
    RoleRepository roleRepository;
    public UserResponse createUser(UserCreationRequest request) {
        User user = userMapper.toUser(request);
        user.setUpdatedAt(Instant.now());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // Convert RoleTypes to Roles
        Set<Role> roles = request.getRoleTypes().stream()
                .map(roleRepository::findByRoleType)
                .collect(Collectors.toSet());
        user.setRoles(roles);
        return userMapper.toUserResponse(userRepository.save(user));
    }



}
