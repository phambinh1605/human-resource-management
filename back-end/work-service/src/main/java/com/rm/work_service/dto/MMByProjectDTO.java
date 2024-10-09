package com.rm.work_service.dto;

import com.rm.work_service.dto.response.IMMByProjectResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MMByProjectDTO {
    private String projectId;
    private String employeeId;
    private String employeeName;
    private BigDecimal totalWorkHours;
    private Integer workingDays;
    private BigDecimal totalMD;
    private BigDecimal totalMM;
    private String projectName;
    private String roleName;
    private LocalDate startDate;
    private LocalDate endDate;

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
