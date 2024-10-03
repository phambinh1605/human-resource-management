package com.rm.project_service.dto.request;

import com.rm.commonlibrary.enums.ProjectStatus;
import com.rm.commonlibrary.enums.UserStatus;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectCreationRequest {
    String projectName;
    String projectCode;
    String pmId;
    Set<String> employeeIds;
    ProjectStatus status;
    String description;
    String startDate;
}
