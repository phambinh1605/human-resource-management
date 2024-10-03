package com.rm.profile_service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rm.commonlibrary.enums.ErrorCode;
import com.rm.commonlibrary.enums.UserStatus;
import com.rm.commonlibrary.exception.AppException;
import com.rm.profile_service.dto.request.ProfileCreationRequest;
import com.rm.profile_service.dto.response.PageResponse;
import com.rm.profile_service.dto.response.UserProfileResponse;
import com.rm.profile_service.entity.Department;
import com.rm.profile_service.entity.UserProfile;
import com.rm.profile_service.mapper.UserProfileMapper;
import com.rm.profile_service.repository.DepartmentRepository;
import com.rm.profile_service.repository.UserProfileRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

public class UserProfileService {
    UserProfileRepository userProfileRepository;
    UserProfileMapper userProfileMapper;
    UploadService uploadService;
    DepartmentRepository departmentRepository;
    ObjectMapper objectMapper;
    KafkaTemplate<String, String> kafkaTemplate;
    DepartmentService departmentService;

    //create profile
    public UserProfileResponse createProfile(ProfileCreationRequest request, MultipartFile file) throws JsonProcessingException {
        UserProfile userProfile = this.userProfileMapper.toUserProfile(request);

        //handle image
        String avatar = this.uploadService.handleSavingAvatar(file);
        userProfile.setAvatar(avatar);

        userProfile = this.userProfileRepository.save(userProfile);

        //handle saving member department
        if (request.getDepartmentIds() != null) {
            log.error(request.getDepartmentIds().toString());
            for (String dId : request.getDepartmentIds()) {
                // Calling the service for each departmentId with the userId as a singletonList
                departmentService.pushNewMember(dId, userProfile.getUserId() );
            }
        }
        return this.userProfileMapper.toUserProfileResponse(userProfile);
    }

    //show profiles by page
    public PageResponse<UserProfileResponse> showProfiles(int page, int size) {
        Sort sort = Sort.by("fullName").ascending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        var pageData = userProfileRepository.findAll(pageable);
        return PageResponse.<UserProfileResponse>builder()
                .currentPage(page)
                .pageSize(pageData.getSize())
                .totalPages(pageData.getTotalPages())
                .totalElements(pageData.getTotalElements())
                .data(pageData.getContent().stream().map(userProfileMapper::toUserProfileResponse).toList())
                .build();
    }

    //filter profiles
    public Page<UserProfileResponse> searchProfile(String userStatus, String role,String name, Pageable pageable) {
        // Create the Specification to fetch all user profiles
        Specification<UserProfile> spec = Specification
                .where(SpecificationService.hasRole(role))
                .and(SpecificationService.hasStatus(userStatus))
                .and(SpecificationService.hasName(name));
        // Use the repository to find all matching user profiles with pagination
        Page<UserProfile> userProfiles = userProfileRepository.findAll(spec, pageable);
        // Map the UserProfile entities to UserProfileResponse objects
        return userProfiles.map(userProfileMapper::toUserProfileResponse);

    }

    //get a profile
    public UserProfileResponse getProfile(String userId) {
        var userProfile = this.userProfileRepository.getUserProfileByUserId(userId);

        if (userProfile == null) {
            throw new AppException(ErrorCode.PROFILE_NOT_FOUND);
        }
        return this.userProfileMapper.toUserProfileResponse(userProfile);

    }

    //edit profile
    public UserProfileResponse editProfile(ProfileCreationRequest request, MultipartFile file, String userId) {
        var userProfile = this.userProfileRepository.getUserProfileByUserId(userId);

        if (userProfile == null) {
            throw new AppException(ErrorCode.PROFILE_NOT_FOUND);
        }

        //handle image
        if (file != null && !file.isEmpty()) {
            String newAvatar = this.uploadService.handleSavingAvatar(file);
            // Optionally delete the old avatar if needed
            String oldAvatar = userProfile.getAvatar();
            if (oldAvatar != null && !oldAvatar.equals(newAvatar)) {
                this.uploadService.handleDeleteAvatar(oldAvatar);
            }
            userProfile.setAvatar(newAvatar);
        }

        this.userProfileMapper.updateUserProfileFromRequest(request, userProfile);
        userProfile = this.userProfileRepository.save(userProfile);
        return this.userProfileMapper.toUserProfileResponse(userProfile);
    }

    //update username
    public UserProfileResponse updateCredential(String username, String userId, String userStatus) {
        var userProfile = this.userProfileRepository.getUserProfileByUserId(userId);

        if (userProfile == null) {
            throw new AppException(ErrorCode.PROFILE_NOT_FOUND);
        }
        //update
        if(username != null) {
            String oldUsername = userProfile.getUsername();
            if(oldUsername != null && !oldUsername.equals(username)){
                userProfile.setUsername(username);
            }
        }
        if(userStatus != null) {
            log.error("user status {}", userStatus);
            userProfile.setUserStatus(UserStatus.valueOf(userStatus));
        } else{
            log.error("null status");
        }
        userProfile = this.userProfileRepository.save(userProfile);
        return this.userProfileMapper.toUserProfileResponse(userProfile);
    }

    //delete profile
    public void deleteProfile(String userId) {
        var profile = this.userProfileRepository.getUserProfileByUserId(userId);

        if (profile == null) {
            throw new AppException(ErrorCode.PROFILE_NOT_FOUND);
        }
        String avatar = profile.getAvatar();
        this.uploadService.handleDeleteAvatar(avatar);
        this.userProfileRepository.delete(profile);
    }
}
