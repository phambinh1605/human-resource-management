package com.rm.profile_service.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class Department extends BaseEntity{
    @Id
    String id;

    String departmentName;

    String parentDepartmentId;

    @Transient
    List<DepartmentMember> departmentMembers;
}
