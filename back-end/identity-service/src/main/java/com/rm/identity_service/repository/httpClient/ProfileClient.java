package com.rm.identity_service.repository.httpClient;

import com.rm.commonlibrary.dto.response.ApiResponse;
import com.rm.identity_service.dto.response.UserProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "profile-service")
public interface ProfileClient {
    @PostMapping(value = "/profile/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ApiResponse<UserProfileResponse> createProfile(
            @RequestPart("request") String request,
            @RequestPart(value = "avatar", required = false) MultipartFile file
    );

    @DeleteMapping("/profile/delete/{userId}")
    ApiResponse<UserProfileResponse>deleteProfile(@PathVariable String userId);

    @PatchMapping("/profile/edit/{userId}")
    ApiResponse<UserProfileResponse>editProfile(@PathVariable String userId);
}
