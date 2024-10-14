package com.rm.work_service.dto;

import com.rm.work_service.dto.response.IMMByProjectResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MMByProjectDTO {
    String projectId;
    String employeeId;
    String employeeName;
    BigDecimal totalWorkHours;
    Integer workingDays;
    BigDecimal totalMD;
    BigDecimal totalMM;
    String projectName;
    String roleName;
    LocalDate startDate;
    LocalDate endDate;

    public MMByProjectDTO(IMMByProjectResponse response) {
        this.projectId = response.getProjectId();
        this.employeeId = response.getEmployeeId();
        this.employeeName = response.getEmployeeName();
        this.totalWorkHours = response.getTotalWorkHours();
        this.workingDays = response.getWorkingDays();
        this.totalMM = response.getTotalMM();
        this.totalMD = response.getTotalMD();
        this.projectName = response.getProjectName();
        this.roleName = response.getRoleName();
        this.startDate = response.getStartDate();
        this.endDate = response.getEndDate();
    }
}
