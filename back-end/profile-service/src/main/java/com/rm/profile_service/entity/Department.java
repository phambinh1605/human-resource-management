package com.rm.profile_service.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    String departmentName;

    @ManyToOne(fetch =  FetchType.LAZY)
    @JoinColumn(name = "parent_department_id")
    Department parentDepartment;

    @ElementCollection
    @CollectionTable(name = "department_member", joinColumns = @JoinColumn(name = "department_id"))
    @Column(name = "member_id")
    private Set<String> userIds = new HashSet<>(); // Store user IDs as strings
}
