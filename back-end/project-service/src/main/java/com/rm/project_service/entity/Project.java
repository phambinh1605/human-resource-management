package com.rm.project_service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rm.commonlibrary.enums.ProjectStatus;
import com.rm.commonlibrary.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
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


    @ElementCollection
    @CollectionTable(name = "project_pm", joinColumns = @JoinColumn(name = "project_id"))
    @MapKeyColumn(name = "pm_id") // Column for pmId
    Map<String, PmInfo> pmIds = new HashMap<>(); // Store PMInfo as value instead of just status


    @ElementCollection
    @CollectionTable(name="project_employee", joinColumns = @JoinColumn(name = "project_id"))
    Set<String> employeeIds = new HashSet<>();

    @Enumerated(EnumType.STRING)
    ProjectStatus status;
    String description;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    LocalDate startDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    LocalDate endDate;
}
