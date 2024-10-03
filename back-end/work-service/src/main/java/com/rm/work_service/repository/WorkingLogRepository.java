package com.rm.work_service.repository;

import com.rm.work_service.entity.WorkingLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkingLogRepository extends JpaRepository<WorkingLog, String> {

    List<WorkingLog> findAllByObjectIdAndUsed(String id, Integer used);
}
