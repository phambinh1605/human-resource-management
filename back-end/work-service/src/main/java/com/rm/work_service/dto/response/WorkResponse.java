package com.rm.work_service.dto.response;

import com.rm.work_service.dto.WorkingLogDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkResponse {
    String id;

    String code;

    Integer type;

    Double workHours;

    LocalDateTime workDate;

    LocalDateTime reportDate;

    LocalDateTime approveDate;

    String projectId;

    String performerId;

    String createId;

    String approveId;

    String status;

    String description;

    List<WorkingLogDTO> workingLogs;
}
