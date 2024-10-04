package com.rm.work_service.repository;

import com.rm.work_service.dto.request.WorkSearchRequest;
import com.rm.work_service.entity.Work;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkRepository extends JpaRepository<Work, String> {
    @Query("SELECT w FROM Work w " +
            "WHERE w.used = 1 " +
            "AND (:#{#request.projectId} IS NULL OR w.projectId = :#{#request.projectId}) " +
            "AND (:#{#request.text} IS NULL OR (LOWER(w.code) LIKE LOWER(CONCAT('%', :#{#request.text}, '%')) OR LOWER(w.description) LIKE LOWER(CONCAT('%', :#{#request.text}, '%')))) " +
            "AND ((:#{#request.startDate} IS NULL AND :#{#request.endDate} IS NULL) OR CAST(w.createTime AS date) BETWEEN CAST(:#{#request.startDate} AS date) AND CAST(:#{#request.endDate} AS date))")
    Page<Work> search(@Param("request") WorkSearchRequest request, Pageable pageable);

    List<Work> findAllByIdIn(List<String> ids);
}
