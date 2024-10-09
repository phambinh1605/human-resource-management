package com.rm.profile_service.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rm.profile_service.entity.Department;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashSet;
import java.util.Set;
@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DepartmentResponse {
    String id;
    String departmentName;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Department parentDepartment;
    Set<String> userIds = new HashSet<>();
}
