package com.rm.work_service.repository;

import com.rm.work_service.dto.request.WorkSearchRequest;
import com.rm.work_service.dto.response.IMMByProjectResponse;
import com.rm.work_service.dto.response.IMMByYear;
import com.rm.work_service.entity.Work;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkRepository extends JpaRepository<Work, String> {
    @Query("SELECT w FROM Work w " +
            "WHERE w.used = 1 " +
            "AND (:#{#request.projectId} IS NULL OR w.projectId = :#{#request.projectId}) " +
            "AND (:#{#request.text} IS NULL OR (LOWER(w.code) LIKE LOWER(CONCAT('%', :#{#request.text}, '%')) OR LOWER(w.description) LIKE LOWER(CONCAT('%', :#{#request.text}, '%')))) " +
            "AND ((:#{#request.startDate} IS NULL AND :#{#request.endDate} IS NULL) OR CAST(w.createTime AS date) BETWEEN CAST(:#{#request.startDate} AS date) AND CAST(:#{#request.endDate} AS date))" +
    "ORDER BY w.workDate DESC ")
    Page<Work> search(@Param("request") WorkSearchRequest request, Pageable pageable);

    List<Work> findAllByIdIn(List<String> ids);


    @Query(value = """
            SELECT w.project_id                                             AS projectId,
                   w.performer_id                                           AS employeeId,
                   up.full_name                                             AS employeeName,
                   SUM(DISTINCT IF(w.status = 'APPROVED', w.work_hours, 0)) AS totalWorkHours,
                   (DATEDIFF(:endDate, :startDate) + 1)
                       - (FLOOR((DATEDIFF(:endDate, :startDate) + 1) / 7) * 2)
                       - (IF(DAYOFWEEK(:startDate) = 7, 1, 0))
                       - (IF(DAYOFWEEK(:endDate) = 7, 1, 0))                AS workingDays,
                   SUM(DISTINCT IF(w.status = 'APPROVED', w.work_hours, 0)) / 8      AS totalMD,
            
                   (SUM(DISTINCT IF(w.status = 'APPROVED', w.work_hours, 0)) / 8)
                       / ((DATEDIFF(:endDate, :startDate) + 1)
                       - (FLOOR((DATEDIFF(:endDate, :startDate) + 1) / 7) * 2)
                       - (IF(DAYOFWEEK(:startDate) = 7, 1, 0))
                       - (IF(DAYOFWEEK(:endDate) = 7, 1, 0)) / 20)          AS totalMM,
                   p.project_name                                           AS projectName,
                   GROUP_CONCAT(DISTINCT r.role_type)                       AS roleName,
                   p.start_date                                             AS startDate,
                   p.end_date                                               AS endDate
            FROM work w
                     LEFT JOIN user u ON u.id = w.performer_id
                     JOIN user_profile up ON u.id = up.user_id
                     LEFT JOIN project p ON p.id = w.project_id
                     LEFT JOIN user_roles ur ON u.id = ur.user_id
                     LEFT JOIN role r ON r.id = ur.role_id
            WHERE w.used = 1
              AND w.status = 'APPROVED'
              AND (:projectId IS NULL OR w.project_id = :projectId)
              AND w.work_date BETWEEN :startDate AND :endDate
            GROUP BY w.project_id, w.performer_id""", nativeQuery = true)
    Page<IMMByProjectResponse> reportByProject(@Param("projectId") String projectId,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate, Pageable pageable);

    @Query(value = """
            SELECT w.project_id AS projectId, p.project_name AS projectName,
                 SUM(CASE WHEN MONTH(w.work_date) = 1 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-01-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-01-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-01-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-01-01'))) = 7, 1, 0))   AS JanMM,
                 SUM(CASE WHEN MONTH(w.work_date) = 2 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-02-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-02-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-02-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-02-01'))) = 7, 1, 0))   AS FebMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 3 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-03-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-03-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-03-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-03-01'))) = 7, 1, 0))   AS MarMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 4 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-04-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-04-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-04-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-04-01'))) = 7, 1, 0))   AS AprMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 5 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-05-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-05-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-05-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-05-01'))) = 7, 1, 0))   AS MayMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 6 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-06-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-06-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-06-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-06-01'))) = 7, 1, 0))   AS JunMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 7 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-07-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-07-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-07-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-07-01'))) = 7, 1, 0))   AS JulMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 8 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-08-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-08-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-08-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-08-01'))) = 7, 1, 0))   AS AugMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 9 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-09-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-09-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-09-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-09-01'))) = 7, 1, 0))   AS SepMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 10 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-10-01')))
                     - (FLOOR(DAY(LAST_DAY(CONCAT(:year, '-10-01'))) / 7) * 2)
                     - (IF(DAYOFWEEK(CONCAT(:year, '-10-01')) = 7, 1, 0))
                     - (IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-10-01'))) = 1, 1, 0))) AS OctMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 11 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-11-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-11-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-11-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-11-01'))) = 7, 1, 0))   AS NovMM,
            
                 SUM(CASE WHEN MONTH(w.work_date) = 12 THEN w.work_hours / 8 ELSE 0 END)
                     / (DAY(LAST_DAY(CONCAT(:year, '-12-01')))
                     - FLOOR(DAY(LAST_DAY(CONCAT(:year, '-12-01'))) / 7) * 2
                     - IF(DAYOFWEEK(CONCAT(:year, '-12-01')) = 7, 1, 0)
                     - IF(DAYOFWEEK(LAST_DAY(CONCAT(:year, '-12-01'))) = 7, 1, 0))   AS DecMM
            
                FROM work w
                LEFT JOIN internal.project p on p.id = w.project_id
                WHERE YEAR(w.work_date) = :year
                GROUP BY w.project_id
                ORDER BY w.project_id""", nativeQuery = true)
    List<IMMByYear> reportByYear(@Param("year") Integer year);

    // Find all works by projectId
    List<Work> findAllByProjectId(String projectI);

}
