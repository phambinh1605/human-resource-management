package com.rm.work_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rm.work_service.dto.response.TimeSheetSearchResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TimeSheetSearchDTO {

    String employeeId;

    String fullName;

    String roles;

    LocalDateTime date;

    Boolean holiday;

    String workHours;

    String otHours;

    BigDecimal actualWorkingDays;
    BigDecimal paidHolidayDays;
    BigDecimal paidWorkingDays;

    public TimeSheetSearchDTO(TimeSheetSearchResponse response, BigDecimal actualWorkingDays, BigDecimal paidHolidayDays, BigDecimal paidWorkingDays) {
        this.employeeId = response.getEmployeeId();
        this.fullName = response.getFullName();
        this.otHours = response.getOtHours();
        this.workHours = response.getWorkHours();
        this.date = response.getDate();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            List<String> roleList = objectMapper.readValue(response.getRoles(), new TypeReference<>() {
            });
            this.roles = String.join(", ", roleList);
        } catch (Exception e) {
            this.roles = response.getRoles();
        }
        this.holiday = response.getHoliday();
        this.actualWorkingDays = actualWorkingDays;
        this.paidHolidayDays = paidHolidayDays;
        this.paidWorkingDays = paidWorkingDays;
    }
}
