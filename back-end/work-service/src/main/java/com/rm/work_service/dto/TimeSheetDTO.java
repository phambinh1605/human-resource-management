package com.rm.work_service.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimeSheetDTO {

    String id;

    LocalDateTime date;

    String workHours;

    String otHours;

    Boolean isHoliday;

    String employeeId;
}
