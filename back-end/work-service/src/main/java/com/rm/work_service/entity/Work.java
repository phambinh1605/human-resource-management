package com.rm.work_service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Entity
public class Work extends BaseEntity {

    @Id
    String id;

    String code;

    Integer type;

    Integer workHours;

    @JsonFormat(pattern = "dd/MM/YYYY")
    LocalDate workDate;

    @JsonFormat(pattern = "dd/MM/YYYY")
    LocalDate reportDate;

    @JsonFormat(pattern = "dd/MM/YYYY")
    LocalDate approveDate;

    String projectId;

    String performerId;

    String createId;

    String approveId;

    String status;

    String description;

    @Transient
    List<WorkingLog> workingLogs;
}
