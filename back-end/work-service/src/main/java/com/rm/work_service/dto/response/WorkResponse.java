package com.rm.work_service.dto.response;
import com.rm.work_service.enums.Status;
import com.rm.work_service.enums.WorkType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkResponse {
    String id;
    String workCode;
    WorkType workType;
    String workContent;
    String workHour;
    String projectId;
    String doerId;
    String approverId;
    Status status;
    Instant declareTime;
    Instant workTime;
    Instant rejectTime;
    Instant acceptTime;
}
