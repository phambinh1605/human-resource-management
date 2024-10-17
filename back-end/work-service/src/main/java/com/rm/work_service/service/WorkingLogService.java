package com.rm.work_service.service;

import com.rm.work_service.dto.WorkingLogDTO;
import com.rm.work_service.entity.WorkingLog;
import com.rm.work_service.repository.WorkingLogRepository;
import com.rm.work_service.utils.Constants;
import com.rm.work_service.utils.ErrorApp;
import com.rm.work_service.utils.Exceptions.CustomException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Slf4j
public class WorkingLogService {

    final ModelMapper modelMapper;
    final WorkingLogRepository workingLogRepository;

    public WorkingLog createWorkLog(WorkingLogDTO item, String objectId, String objectName) {
        WorkingLog workingLog = modelMapper.map(item, WorkingLog.class);
        workingLog.setObjectId(objectId);
        workingLog.setObjectName(objectName);
        workingLog.setUsed(Constants.STATUS.ACTIVE.value);
        return workingLogRepository.save(workingLog);
    }

    public void deleteByObjectId(String objectId){
        List<WorkingLog> workingLogs = workingLogRepository.findAllByObjectIdAndUsed(objectId, 1);
        if (!workingLogs.isEmpty()) {
            workingLogRepository.saveAll(workingLogs.stream().peek(w -> w.setUsed(0)).collect(Collectors.toList()));
        }
    }

    public WorkingLog update(WorkingLogDTO payload, String objectId, String objectName) {
        WorkingLog workingLog = modelMapper.map(payload, WorkingLog.class);
        workingLog.setId(UUID.randomUUID().toString());
        workingLog.setObjectId(objectId);
        workingLog.setObjectName(objectName);
        workingLog.setUsed(Constants.STATUS.ACTIVE.value);
        return workingLogRepository.save(workingLog);
    }

//    public WorkingLog update(List<WorkingLogDTO> payload, String objectId, String objectName) {
//        List<WorkingLog> allWorkLog = workingLogRepository
//                .findAllByObjectIdAndUsed(objectId, Constants.STATUS.ACTIVE.value);
//        List<WorkingLog> createdOrUpdatedWorkLog = new ArrayList<>();
//        if (payload == null || payload.isEmpty()) {
//            createdOrUpdatedWorkLog.addAll(allWorkLog.stream().peek(e -> e.setUsed(0)).toList());
//        } else {
//            List<WorkingLog> listToDelete = allWorkLog.stream()
//                    .filter(workingLog -> payload.stream()
//                            .noneMatch(workingLogDTO -> workingLogDTO.getId() != null && Objects.equals(workingLog.getId(), workingLogDTO.getId())))
//                    .toList();
//
//            listToDelete.forEach(workingLog -> workingLog.setUsed(0));
//            createdOrUpdatedWorkLog.addAll(listToDelete);
//
//            List<WorkingLog> workingLogs = payload.stream()
//                    .map(item -> (item.getId() != null && !item.getId().isEmpty()) ? updateWorkLog(item, objectId) : createWorkLog(item, objectId, objectName))
//                    .toList();
//            if (!workingLogs.isEmpty()) {
//                workingLogs.get(0).setStatusOld(null);
//                workingLogs.get(0).setDescriptionOld(null);
//                workingLogs.get(0).setWorkHourOld(null);
//            }
//            for (int i = 1; i < workingLogs.size(); i++) {
//                workingLogs.get(i).setStatusOld(workingLogs.get(i - 1).getStatusNew());
//                workingLogs.get(i).setDescriptionOld(workingLogs.get(i - 1).getDescriptionNew());
//                workingLogs.get(i).setWorkHourOld(workingLogs.get(i - 1).getWorkHourNew());
//            }
//            createdOrUpdatedWorkLog.addAll(workingLogs);
//        }
//        List<WorkingLog> savedWorkLogs = workingLogRepository.saveAll(createdOrUpdatedWorkLog);
//
//        return savedWorkLogs.stream()
//                .max(Comparator.comparing(WorkingLog::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder())))
//                .orElse(null);
//    }

    private WorkingLog updateWorkLog(WorkingLogDTO workingLogDTO, String objectId) {
        WorkingLog workingLog = workingLogRepository.findById(workingLogDTO.getId()).orElseThrow(() -> new CustomException(ErrorApp.NOT_FOUND));
        workingLog.setObjectId(objectId);
        workingLog.setObjectName(workingLog.getObjectName());
        workingLog.setWorkHourNew(workingLogDTO.getWorkHourNew());
        workingLog.setStatusNew(workingLogDTO.getStatusNew());
        workingLog.setDescriptionNew(workingLogDTO.getDescriptionNew());
        workingLog.setUsed(Constants.STATUS.ACTIVE.value);
        workingLog.setNote(workingLogDTO.getNote());
        return workingLog;
    }
}
