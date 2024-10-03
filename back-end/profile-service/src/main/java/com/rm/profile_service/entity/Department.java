package com.rm.profile_service.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonInclude;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
@Entity
public class Department extends BaseEntity{
    @Id
    String id;

    String departmentName;

    String parentDepartmentId;

    @ManyToMany

    @JoinTable(
            name = "departments_members",
            joinColumns = @JoinColumn(name = "department_id"),
            inverseJoinColumns = @JoinColumn(name = "member_id")
    )
    @JsonManagedReference
    private List<UserProfile> members;

//    @Transient
//    List<DepartmentMember> departmentMembers;

}
