package com.rm.work_service.dto.request;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimeSheetSearchRequest {

    String employeeId;

    Integer day;

    Integer month;

    Integer year;

    Integer page;

    Integer size;


}
