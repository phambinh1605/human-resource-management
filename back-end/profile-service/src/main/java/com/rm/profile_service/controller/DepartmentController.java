package com.rm.profile_service.controller;

import com.rm.commonlibrary.dto.response.ApiResponse;
import com.rm.profile_service.dto.request.DepartmentRequest;
import com.rm.profile_service.dto.response.DepartmentResponse;
import com.rm.profile_service.service.DepartmentService;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class DepartmentController {
    DepartmentService departmentService;
    @PostMapping("new-department")
    ApiResponse<DepartmentResponse> createDepartment(@RequestBody DepartmentRequest request){
        return ApiResponse.<DepartmentResponse>builder()
                .message("Create new department success")
                .result(this.departmentService.createDepartment(request))
                .build();
    }

    @GetMapping("/department-list")
    ApiResponse<List<DepartmentResponse>> getAllDepartments() {
        return ApiResponse.<List<DepartmentResponse>>builder()
                .result(this.departmentService.getDepartmentList())
                .build();
    }

    @DeleteMapping("/delete-department/{id}")
    ApiResponse<Void> deleteDepartmentById(@PathVariable String id) {
        this.departmentService.deleteDepartment(id);
        return ApiResponse.<Void>builder()
                .message("Delete department success")
                .build();
    }

}
