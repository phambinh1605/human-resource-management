package com.rm.work_service.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;


public interface IMMByProjectResponse {
    String getProjectId();
    String getEmployeeId();
    String getEmployeeName();
    BigDecimal getTotalWorkHours();
    Integer getWorkingDays();
    BigDecimal getTotalMD();
    BigDecimal getTotalMM();
    String getProjectName();
    String getRoleName();
    LocalDate getStartDate();
    LocalDate getEndDate();
}
