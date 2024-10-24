package com.rm.work_service.repository;

import com.rm.work_service.dto.request.TimeSheetSearchRequest;
import com.rm.work_service.dto.response.TimeSheetSearchResponse;
import com.rm.work_service.entity.TimeSheet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimeSheetRepository extends JpaRepository<TimeSheet, String> {

    @Query(value = """
            SELECT ts.employee_id as employeeId,
                   up.full_name as fullName,
                   up.roles as roles,
                   ts.date as date,
                   ts.is_holiday as holiday,
                   ts.work_hours as workHours,
                   ts.ot_hours as otHours
            FROM time_sheet ts
            LEFT JOIN user_profile up ON ts.employee_id = up.user_id
            WHERE ts.used = 1
            AND (:#{#request.employeeId} IS NULL OR ts.employee_id = :#{#request.employeeId})
            AND (:#{#request.month} IS NULL OR MONTH(ts.date) = :#{#request.month})
            AND (:#{#request.year} IS NULL OR YEAR(ts.date) = :#{#request.year})
            ORDER BY full_name
            """, nativeQuery = true)
    Page<TimeSheetSearchResponse> search(@Param("request") TimeSheetSearchRequest request, Pageable pageable);

    @Query(value = """
            SELECT ts.employee_id as employeeId,
                   up.full_name as fullName,
                   up.roles as roles,
                   ts.date as date,
                   ts.is_holiday as holiday,
                   ts.work_hours as workHours,
                   ts.ot_hours as otHours
            FROM time_sheet ts
            LEFT JOIN user_profile up ON ts.employee_id = up.user_id
            WHERE ts.used = 1
            AND (:#{#request.employeeId} IS NULL OR ts.employee_id = :#{#request.employeeId})
            AND (:#{#request.month} IS NULL OR MONTH(ts.date) = :#{#request.month})
            AND (:#{#request.year} IS NULL OR YEAR(ts.date) = :#{#request.year})
            ORDER BY full_name
            """, nativeQuery = true)
    List<TimeSheetSearchResponse> searchWithoutPagination(@Param("request") TimeSheetSearchRequest request);

    @Query("SELECT t FROM TimeSheet t WHERE t.employeeId = :employeeId AND DATE(t.date) = :date")
    Optional<TimeSheet> findByEmployeeIdAndDate(@Param("employeeId") String employeeId, @Param("date") LocalDate date);

    @Query("SELECT t FROM TimeSheet t WHERE DATE(t.date) = :date")
    List<TimeSheet> findByDate(@Param("date") LocalDate date);
}
