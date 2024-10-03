package com.rm.project_service.dto.response;


import com.rm.commonlibrary.enums.ProjectStatus;
import com.rm.commonlibrary.enums.UserStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectResponse {
    String id;
    String projectName;
    String projectCode;
    String pmId;
    Set<String> employeeIds;
    ProjectStatus status;
    String description;
    String startDate;
    String endDate;
}
