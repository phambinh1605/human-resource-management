package com.rm.identity_service.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rm.commonlibrary.dto.response.ApiResponse;
import com.rm.identity_service.dto.request.UserCreationRequest;
import com.rm.identity_service.dto.response.UserResponse;
import com.rm.identity_service.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserController {
    UserService userService;
    ObjectMapper objectMapper;


    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<UserResponse> createUser(
            @RequestPart("request") String request,
            @RequestPart(value = "avatar", required = false) MultipartFile file) throws JsonProcessingException {

            // Convert JSON string to UserCreationRequest object
            UserCreationRequest userCreationRequest = objectMapper.readValue(request, UserCreationRequest.class);
            // Call the service to create the user
            UserResponse userResponse = userService.createUser(userCreationRequest, file);
            return ApiResponse.<UserResponse>builder()
                    .message("Create new user successfully!")
                    .result(userResponse)
                    .build();
    }

    @GetMapping("/users")
    public ApiResponse<List<UserResponse>> getUsers(){
        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getUsers())
                .build();
    }

    @DeleteMapping("/delete/{userId}")
    public ApiResponse<UserResponse> deleteUser(@PathVariable String userId) {
        this.userService.deleteUser(userId);
        return ApiResponse.<UserResponse>builder()
                .message("Delete user success")
                .build();
    }


    @PatchMapping("/edit/{userId}")
    public ApiResponse<UserResponse> editUser(@PathVariable String userId, @RequestBody UserCreationRequest request) throws JsonProcessingException {
        return ApiResponse.<UserResponse>builder()
                .message("Change credential success")
                .result(this.userService.editUser(userId, request))
                .build();
    }



}
