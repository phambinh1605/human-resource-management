package com.rm.project_service.dto.response;


import com.rm.commonlibrary.enums.Status;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.time.LocalDate;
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
    Status status;
    String description;
    String startDate;
    String endDate;
}
