package com.rm.work_service.dto.response;

import java.time.LocalDateTime;

public interface TimeSheetSearchResponse {

    String getEmployeeId();

    String getFullName();

    String getRoles();

    LocalDateTime getDate();

    Boolean getHoliday();

    String getWorkHours();

    String getOtHours();
}
