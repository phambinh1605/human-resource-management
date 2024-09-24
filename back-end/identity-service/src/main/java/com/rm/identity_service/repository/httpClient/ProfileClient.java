package com.rm.identity_service.repository.httpClient;

import com.rm.commonlibrary.dto.response.ApiResponse;
import com.rm.identity_service.dto.response.UserProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "profile-service", url = "http://localhost:8081/profile")
public interface ProfileClient {
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ApiResponse<UserProfileResponse> createProfile(
            @RequestPart("request") String request,
            @RequestPart(value = "avatar", required = false) MultipartFile file
    );

    @DeleteMapping("delete/{userId}")
    ApiResponse<UserProfileResponse>deleteProfile(@PathVariable String userId);

    @PatchMapping("/edit/{userId}")
    ApiResponse<UserProfileResponse>editProfile(@PathVariable String userId);
}
