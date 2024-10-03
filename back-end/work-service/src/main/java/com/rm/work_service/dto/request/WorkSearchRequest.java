package com.rm.work_service.dto.request;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkSearchRequest {

    String projectId;

    String text;

    LocalDate startDate;

    LocalDate endDate;

    Integer page;

    Integer size;

}
