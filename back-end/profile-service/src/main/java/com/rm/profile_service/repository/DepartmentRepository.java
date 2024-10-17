package com.rm.profile_service.repository;

import com.rm.profile_service.entity.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, String> {
//    List<Department> findAllByDepartmentIdAndUsed(String id, Integer used);

    @Query("select d from Department d where d.used = 1")
    Page<Department> search(Pageable pageable);

    @Query("SELECT d from Department d LEFT JOIN FETCH d.members WHERE d.id = :id")
    Optional<Department> findByIdWithMembers(@Param("id") String id);

    List<Department> findAllByParentDepartmentId(String parentId);
}

