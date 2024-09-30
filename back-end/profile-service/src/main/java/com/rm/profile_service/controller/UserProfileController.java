package com.rm.profile_service.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rm.commonlibrary.dto.response.ApiResponse;
import com.rm.commonlibrary.enums.ErrorCode;
import com.rm.commonlibrary.enums.RoleType;
import com.rm.commonlibrary.exception.AppException;
import com.rm.profile_service.dto.request.ProfileCreationRequest;
import com.rm.profile_service.dto.response.PageResponse;
import com.rm.profile_service.dto.response.UserProfileResponse;
import com.rm.profile_service.service.UserProfileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Nullable;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Slf4j
public class UserProfileController {
    @Value("${file.storage.path}")
    String fileStoragePath;

    final UserProfileService userProfileService;
    final ObjectMapper objectMapper;

    //register new profile
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ApiResponse<UserProfileResponse> createProfile(
            @RequestPart("request") String request,
            @RequestPart(value = "avatar", required = false) MultipartFile file) throws JsonProcessingException {
        ProfileCreationRequest profileCreationRequest = objectMapper.readValue(request, ProfileCreationRequest.class);
        return ApiResponse.<UserProfileResponse>builder()
                .message("Create new profile successfully")
                .result(userProfileService.createProfile(profileCreationRequest, file))
                .build();
    }


    //get list profile
    @GetMapping("/profiles")
    ApiResponse<PageResponse<UserProfileResponse>> showAllProfiles(
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10") int size
    ){
        return ApiResponse.<PageResponse<UserProfileResponse>>builder()
                .result(userProfileService.showProfiles(page, size))
                .build();
    }
    //filter
    @GetMapping("/filter")
    public Page<UserProfileResponse> getFilterProfiles(@RequestParam(required = false) String status,
                                                       @RequestParam(required = false) String role,
                                                       @RequestParam(required = false) String name,
                                                       Pageable pageable) {
        return userProfileService.searchProfile(status, role, name, pageable);
    }

    //get profile
    @GetMapping("/{userId}")
    UserProfileResponse getProfile(@PathVariable String userId ) {
        return this.userProfileService.getProfile(userId);
    }

    //edit profile
    @PatchMapping("/edit/{userId}")
    ApiResponse<UserProfileResponse> editProfile(@PathVariable String userId,
                                    @RequestPart(value = "request", required = false) String request,
                                    @RequestPart(value = "avatar", required = false) MultipartFile file) throws JsonProcessingException {
        ProfileCreationRequest profileCreationRequest = objectMapper.readValue(request, ProfileCreationRequest.class);
        return ApiResponse.<UserProfileResponse>builder()
                .message("Update user infor succesfully")
                .result(this.userProfileService.editProfile(profileCreationRequest, file, userId))
                .build();
    }

    //delete profile
    @DeleteMapping("delete/{userId}")
    ApiResponse<UserProfileResponse> deleteProfile(@PathVariable String userId) {
        this.userProfileService.deleteProfile(userId);
        return ApiResponse.<UserProfileResponse>builder()
                .message("Delete profile success!")
                        .build();
    }

    //show img
    @GetMapping("/img/{imgPath}")
    public ResponseEntity<?> getImage(@PathVariable String imgPath) {
        try {
            Path basePath = Paths.get(fileStoragePath);
            Path imagePath = basePath.resolve(imgPath);
            Resource resource = new UrlResource(imagePath.toUri());
            if(resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving image: " + e.getMessage());
        }
    }


    //kafka communication
    @KafkaListener(topics = "change-credential")
    public ApiResponse<UserProfileResponse> listen(String message) {
        try{
            JsonNode jsonNode = objectMapper.readTree(message);
            // Extract userId and other fields
            String userId = jsonNode.get("userId").asText();
            String username = jsonNode.get("username").asText();
            String userStatus = jsonNode.get("userStatus").asText();
            return ApiResponse.<UserProfileResponse>builder()
                    .result(this.userProfileService.updateCredential(username, userId, userStatus))
                    .message("Update username success")
                    .build();
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }
}
