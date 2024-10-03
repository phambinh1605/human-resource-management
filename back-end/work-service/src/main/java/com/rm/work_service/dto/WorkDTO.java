package com.rm.work_service.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkDTO {

    String id;

    String code;

    Integer type;

    Integer workHours;

    LocalDate workDate;

    LocalDate reportDate;

    LocalDate approveDate;

    String projectId;

    String performerId;

    String createId;

    String approveId;

    String status;

    String description;

    List<WorkingLogDTO> workingLogs;
}
