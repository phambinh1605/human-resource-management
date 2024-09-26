package com.rm.profile_service.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DepartmentDTO {
    String id;

    String departmentName;

    String parentDepartmentId;

    List<String> memberIds;
}

