package com.rm.project_service.repository;


import com.rm.project_service.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, String> {

    //Query to find projects by employeeId in the employeeIds collection
    @Query("SELECT p FROM Project p WHERE :employeeId MEMBER OF p.employeeIds")
    List<Project> findProjectsByEmployeeId(@Param("employeeId") String employeeId);

    Page<Project> findAll(Specification<Project> specification, Pageable pageable);
}
