package com.rm.profile_service.entity;



import lombok.*;
import lombok.experimental.FieldDefaults;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;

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
