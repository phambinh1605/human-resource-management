package com.rm.project_service.dto.request;

import com.rm.commonlibrary.enums.ProjectStatus;
import com.rm.commonlibrary.enums.UserStatus;
import com.rm.project_service.entity.PmInfo;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectCreationRequest {
    String projectName;
    String projectCode;
    Map<String, PmInfo> pmIds;
    Set<String> employeeIds;
    ProjectStatus status;
    String description;
    String startDate;
}
