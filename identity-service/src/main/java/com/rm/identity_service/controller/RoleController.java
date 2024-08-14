package com.rm.identity_service.controller;

import com.rm.identity_service.dto.request.RoleRequest;
import com.rm.identity_service.dto.response.ApiResponse;
import com.rm.identity_service.dto.response.RoleResponse;
import com.rm.identity_service.service.RoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@RequestMapping("/role")
public class RoleController {
    RoleService roleService;
    @PostMapping()
    public ApiResponse<RoleResponse> createRole(@RequestBody RoleRequest request) {
        return  ApiResponse.<RoleResponse>builder()
                .message("Create new role successfully!")
                .result(roleService.createRole(request))
                .build();
    }
}
