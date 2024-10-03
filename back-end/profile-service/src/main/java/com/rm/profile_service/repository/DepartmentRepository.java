package com.rm.profile_service.repository;

import com.rm.profile_service.entity.Department;
//import com.rm.profile_service.entity.DepartmentMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, String> {
//    List<Department> findAllByDepartmentIdAndUsed(String id, Integer used);
}

