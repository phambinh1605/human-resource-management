package com.rm.profile_service.repository;

import com.rm.profile_service.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, String> {
    List<Department> findAllByParentDepartment(Department department);
}
