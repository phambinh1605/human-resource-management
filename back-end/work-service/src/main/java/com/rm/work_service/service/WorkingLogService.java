package com.rm.work_service.service;

import com.rm.work_service.dto.WorkingLogDTO;
import com.rm.work_service.entity.WorkingLog;
import com.rm.work_service.repository.WorkingLogRepository;
import com.rm.work_service.utils.Constants;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class WorkingLogService {

    final ModelMapper modelMapper;
    final WorkingLogRepository workingLogRepository;

    public void createWorkLog(WorkingLogDTO item, String objectId) {
        WorkingLog workingLog = modelMapper.map(item, WorkingLog.class);
        workingLog.setId(UUID.randomUUID().toString());
        workingLog.setObjectId(objectId);
        workingLog.setUsed(Constants.STATUS.ACTIVE.value);
        workingLogRepository.save(workingLog);
    }

    public void deleteByObjectId(String objectId){
        List<WorkingLog> workingLogs = workingLogRepository.findAllByObjectIdAndUsed(objectId, 1);
        if (!workingLogs.isEmpty()) {
            workingLogRepository.saveAll(workingLogs.stream().peek(w -> w.setUsed(0)).collect(Collectors.toList()));
        }
    }

}
