package com.rm.work_service.dto.request;

import com.rm.work_service.dto.WorkingLogDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkRequest {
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

    WorkingLogDTO workingLog;
}
