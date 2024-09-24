package com.rm.project_service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.rm.commonlibrary.enums.Status;
import com.rm.project_service.utils.LocalDateDeserializer;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    String projectName;
    String projectCode;
    String pmId;
    @ElementCollection

    @CollectionTable(name="project_employee", joinColumns = @JoinColumn(name = "project_id"))
    Set<String> employeeIds = new HashSet<>();
    @Enumerated(EnumType.STRING)
    Status status;
    String description;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    LocalDate startDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    LocalDate endDate;
}
