package com.rm.identity_service.service;

import com.rm.identity_service.dto.request.UserCreationRequest;
import com.rm.identity_service.dto.response.UserResponse;
import com.rm.identity_service.entity.Role;
import com.rm.identity_service.entity.User;
import com.rm.identity_service.enums.ErrorCode;
import com.rm.identity_service.exception.AppException;
import com.rm.identity_service.mapper.UserMapper;
import com.rm.identity_service.repository.RoleRepository;
import com.rm.identity_service.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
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
        if(this.userRepository.findByUsername(user.getUsername()).isPresent())
            throw new AppException(ErrorCode.USER_EXISTED);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // Convert RoleTypes to Roles
        Set<Role> roles = request.getRoles().stream()
                .map(roleRepository::findByRoleType)
                .collect(Collectors.toSet());
        user.setRoles(roles);
        return userMapper.toUserResponse(userRepository.save(user));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getUsers(){
        List<User> userList = this.userRepository.findAll();
        return userList
                .stream()
                .map(userMapper::toUserResponse)
                .toList();
    }



}
