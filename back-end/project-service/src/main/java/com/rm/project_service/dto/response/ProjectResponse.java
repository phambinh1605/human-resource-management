package com.rm.project_service.dto.response;


import com.rm.commonlibrary.enums.ProjectStatus;
import com.rm.project_service.entity.PmInfo;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectResponse {
    String id;
    String projectName;
    String projectCode;
    Map<String, PmInfo> pmIds;
    Set<String> employeeIds;
    ProjectStatus status;
    String description;
    String startDate;
    String endDate;
}
