package com.rm.project_service.controller;

import com.rm.commonlibrary.dto.response.ApiResponse;
import com.rm.project_service.dto.request.ProjectCreationRequest;
import com.rm.project_service.dto.response.PageResponse;
import com.rm.project_service.dto.response.ProjectResponse;
import com.rm.project_service.entity.Project;
import com.rm.project_service.service.ProjectService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.shaded.com.google.protobuf.Api;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProjectController {
    ProjectService projectService;

    @PostMapping("/new-project")
    ApiResponse<ProjectResponse> createProject(@RequestBody ProjectCreationRequest request) {
        return ApiResponse.<ProjectResponse>builder()
                .message("Create new project successfully!")
                .result(this.projectService.createProject(request))
                .build();
    }

    @GetMapping("/projects")
    ApiResponse<PageResponse<ProjectResponse>> getAllProjects(@RequestParam(value = "page", required = false, defaultValue = "1") int page,
                                                              @RequestParam(value = "size", required = false, defaultValue = "10") int size){
        return ApiResponse.<PageResponse<ProjectResponse>>builder()
                .result(this.projectService.getProjects(page, size))
                .build();
    }

    @DeleteMapping("/delete/{projectId}")
    ApiResponse<String> deleteProject(@PathVariable String projectId) {
        this.projectService.deleteProjectById(projectId);
        return ApiResponse.<String>builder()
                .result("Delete project successfully!")
                .build();
    }

    @GetMapping("/{projectId}")
    ApiResponse<ProjectResponse> getProjectById(@PathVariable String projectId) {
        return ApiResponse.<ProjectResponse>builder()
                .result(this.projectService.getProjectById(projectId))
                .build();
    }

    @GetMapping("/filter")
    Page<ProjectResponse> getFilterProjects(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String status,
            Pageable pageable) {
        return projectService.searchProject(searchTerm, status, pageable);
    }

    @GetMapping("/member/{id}")
    ApiResponse<List<ProjectResponse>> getProjectByMemberId(@PathVariable String id) {
        return ApiResponse.<List<ProjectResponse>>builder()
                .result(this.projectService.getProjectsByMemberId(id))
                .build();
    }

    @PatchMapping("/edit/{projectId}")
    ApiResponse<ProjectResponse> editProject(@PathVariable String projectId, @RequestBody ProjectCreationRequest request) {
        return ApiResponse.<ProjectResponse>builder()
                .result(this.projectService.editProject(projectId, request))
                .build();
    }



}
