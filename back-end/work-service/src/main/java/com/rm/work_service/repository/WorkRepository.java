package com.rm.work_service.repository;

import com.rm.work_service.entity.Work;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface WorkRepository extends MongoRepository<Work, String> {
    void deleteAllByIdIn(List<String> ids);
}
