package com.rm.work_service.controller;


import com.rm.commonlibrary.dto.response.ApiResponse;
import com.rm.commonlibrary.dto.response.PageResponse;
import com.rm.work_service.dto.request.WorkRequest;
import com.rm.work_service.dto.response.WorkResponse;
import com.rm.work_service.service.WorkService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorkController {
    WorkService workService;

    @PostMapping("/new-work")
    ApiResponse<WorkResponse> createWork (@RequestBody WorkRequest request) {
        return ApiResponse.<WorkResponse>builder()
                .message("Create work success")
                .result(this.workService.createWork(request))
                .build();
    }

    @GetMapping("/works")
    ApiResponse<PageResponse<WorkResponse>> getAllWorks(
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<WorkResponse>>builder()
                .result(this.workService.getAllWorks(page,size))
                .build();
    }

    @DeleteMapping("/delete")
    ApiResponse<Void> deleteWorks (@RequestBody List<String> workIds) {
        this.workService.deleteWorks(workIds);
        return ApiResponse.<Void>builder()
                .message("Delete works successfully!")
                .build();
    }

}
