package com.rm.identity_service.controller;

import com.rm.identity_service.dto.request.UserCreationRequest;
import com.rm.identity_service.dto.response.ApiResponse;
import com.rm.identity_service.dto.response.UserResponse;
import com.rm.identity_service.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;
    @PostMapping("/register")
    public ApiResponse<UserResponse> createUser(@RequestBody @Valid UserCreationRequest request ) {
        return ApiResponse.<UserResponse>builder()
                .message("Create new user successfully!")
                .result(userService.createUser(request))
                .build();
    }

    @GetMapping("/users")
    public ApiResponse<List<UserResponse>> getUsers(){
        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getUsers())
                .build();
    }



}
