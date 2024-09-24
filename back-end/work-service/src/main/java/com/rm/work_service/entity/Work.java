package com.rm.work_service.entity;

import com.rm.work_service.enums.Status;
import com.rm.work_service.enums.WorkType;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.Instant;


@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Document(value = "work")
public class Work {
    @MongoId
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
