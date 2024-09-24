package com.rm.project_service.mapper;


import com.rm.project_service.dto.request.ProjectCreationRequest;
import com.rm.project_service.dto.response.ProjectResponse;
import com.rm.project_service.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProjectMapper {
    @Mapping(target = "startDate", ignore = true)
    Project toProject(ProjectCreationRequest request);

    ProjectResponse toProjectResponse(Project project);

    @Mapping(target = "startDate", ignore = true)
    void updateProjectFromRequest(ProjectCreationRequest request, @MappingTarget Project project);

}
