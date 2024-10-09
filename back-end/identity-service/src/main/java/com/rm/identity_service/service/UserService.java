package com.rm.identity_service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rm.commonlibrary.enums.ErrorCode;
import com.rm.commonlibrary.enums.UserStatus;
import com.rm.commonlibrary.exception.AppException;
import com.rm.identity_service.dto.request.UserCreationRequest;
import com.rm.identity_service.dto.response.UserResponse;
import com.rm.identity_service.entity.Role;
import com.rm.identity_service.entity.User;
import com.rm.identity_service.mapper.ProfileMapper;
import com.rm.identity_service.mapper.UserMapper;
import com.rm.identity_service.repository.RoleRepository;
import com.rm.identity_service.repository.UserRepository;
import com.rm.identity_service.repository.httpClient.ProfileClient;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class UserService {
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    UserMapper userMapper;
    RoleRepository roleRepository;
    ProfileClient profileClient;
    ProfileMapper profileMapper;
    ObjectMapper objectMapper;
    KafkaTemplate<String, String> kafkaTemplate;

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse createUser(UserCreationRequest request, MultipartFile file) throws JsonProcessingException {
        if(this.userRepository.findByUsername(request.getUsername()).isPresent())
            throw new AppException(ErrorCode.USER_EXISTED);
        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Convert RoleTypes to Roles
        Set<Role> roles = request.getRoles().stream()
                .map(roleType -> roleRepository.findByRoleType(roleType)
                        .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND))) // Error handling if role is not found
                .collect(Collectors.toSet());
        user.setRoles(roles);
        user.setUserStatus(UserStatus.ONLINE);
        user = userRepository.save(user);

        //profile handling
        var profileRequest = profileMapper.toProfileCreationRequest(request);
        profileRequest.setUserId(user.getId());
        profileRequest.setRoles(request.getRoles());
        profileRequest.setUsername(request.getUsername());
        profileRequest.setUserStatus(user.getUserStatus());
        profileRequest.setDepartmentIds(request.getDepartmentIds());
        String requestJson = objectMapper.writeValueAsString(profileRequest);
        profileClient.createProfile(requestJson,file);
        return userMapper.toUserResponse(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getUsers(){
        List<User> userList = this.userRepository.findAll();
        return userList
                .stream()
                .map(userMapper::toUserResponse)
                .toList();
    }

    //edit user credentials
    public UserResponse editUser(String userId, UserCreationRequest request) throws JsonProcessingException {
        var user = this.userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        // Update the password if it is provided in the request
        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        // Update roles only if provided in the request
        if (request.getRoles() != null) {
            // Initialize the roles if not already done
            if (user.getRoles() == null) {
                user.setRoles(new HashSet<>());
            }
            // Convert RoleTypes to Roles
            Set<Role> roles = request.getRoles().stream()
                    .map(roleType -> roleRepository.findByRoleType(roleType)
                            .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND))) // Error handling if role is not found
                    .collect(Collectors.toSet());
            user.getRoles().clear();
            user.getRoles().addAll(roles);
        }
        // Update status only if provided in the request
        if(request.getUserStatus() != null) {
            user.setUserStatus(request.getUserStatus());
        }

        // Update the username if it is provided in the request
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getUsername() != null || request.getUserStatus() != null) {
            String jsonMessage = objectMapper.writeValueAsString(Map.of(
                    "username", user.getUsername(),
                    "userId", user.getId(),
                    "userStatus", user.getUserStatus().toString()
            ));
            log.error(request.getUsername());
            log.error(request.getUserStatus().toString());
            kafkaTemplate.send("change-credential", jsonMessage);
        }
        return this.userMapper.toUserResponse(this.userRepository.save(user));
    }

    @Transactional
    public void deleteUser(String userId) {
        var user = this.userRepository.findById(userId)
                 .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        user.getRoles().clear();
            userRepository.save(user);
        try {
            this.profileClient.deleteProfile(userId);
        } catch (Exception e) {
            System.err.println("Error deleting profile: " + e.getMessage());
        }
        this.userRepository.delete(user);
    }
}
