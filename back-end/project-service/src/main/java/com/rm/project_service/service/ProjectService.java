package com.rm.project_service.service;

import com.rm.commonlibrary.dto.response.ApiResponse;
import com.rm.commonlibrary.enums.ErrorCode;
import com.rm.commonlibrary.exception.AppException;
import com.rm.project_service.dto.request.ProjectCreationRequest;
import com.rm.project_service.dto.response.PageResponse;
import com.rm.project_service.dto.response.ProjectResponse;
import com.rm.project_service.entity.Project;
import com.rm.project_service.mapper.ProjectMapper;
import com.rm.project_service.repository.ProjectRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class ProjectService {
    ProjectRepository projectRepository;
    ProjectMapper projectMapper;

    //create project
    public ProjectResponse createProject(ProjectCreationRequest request) {
        String dateStr = String.valueOf(request.getStartDate());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Project project = this.projectMapper.toProject(request);
        try {
            LocalDate date = LocalDate.parse(dateStr, formatter);
            project.setStartDate(date);
            log.error("Parsed date: {}", date);
        } catch (DateTimeException e) {
            e.printStackTrace();
        }
        return this.projectMapper.toProjectResponse(this.projectRepository.save(project));
    }

    //show projects by page
    public PageResponse<ProjectResponse> getProjects(int page, int size) {
        Sort sort = Sort.by("startDate").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        var pageData = projectRepository.findAll(pageable);
        return PageResponse.<ProjectResponse>builder()
                .currentPage(page)
                .pageSize(pageData.getSize())
                .totalPages(pageData.getTotalPages())
                .totalElements(pageData.getTotalElements())
                .data(pageData.getContent().stream().map(projectMapper::toProjectResponse).toList())
                .build();
    }

    //show project by project id
    public ProjectResponse getProjectById(String id) {
        Project project = this.projectRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));
        return this.projectMapper.toProjectResponse(project);
    }

    //show project by member id
    public List<ProjectResponse> getProjectsByMemberId(String id) {
        List<Project> projects = this.projectRepository.findProjectsByEmployeeId(id);
        return projects.stream().map(projectMapper::toProjectResponse).collect(Collectors.toList());
    }

    //filter project
    public Page<ProjectResponse> searchProject(String searchTerm, String status, Pageable pageable){
        Specification<Project> specification = Specification
                .where(SpecificationService.hasName(searchTerm))
                .and(SpecificationService.hasStatus(status));
        Page<Project> projects = projectRepository.findAll(specification, pageable);
        return projects.map(projectMapper::toProjectResponse);
    }




    //delete project
    public void deleteProjectById(String projectId) {
        this.projectRepository.deleteById(projectId);
    }

    //edit project
    public ProjectResponse editProject(String id, ProjectCreationRequest request) {
        Project project = this.projectRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));
        String dateStr = String.valueOf(request.getStartDate());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        if (request.getStartDate() != null) {
            try {
                LocalDate date = LocalDate.parse(dateStr, formatter);
                project.setStartDate(date);
                log.error("Parsed date: {}", date);
            } catch (DateTimeException e) {
                e.printStackTrace();
            }
        }
        this.projectMapper.updateProjectFromRequest(request, project);
        project = this.projectRepository.save(project);
        return this.projectMapper.toProjectResponse(project);
    }
}

