package com.rm.work_service.service;


import com.rm.work_service.dto.WorkDTO;
import com.rm.work_service.dto.WorkingLogDTO;
import com.rm.work_service.dto.request.WorkSearchRequest;
import com.rm.work_service.entity.Work;
import com.rm.work_service.repository.WorkRepository;
import com.rm.work_service.repository.WorkingLogRepository;
import com.rm.work_service.utils.ErrorApp;
import com.rm.work_service.utils.Exceptions.CustomException;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class WorkService {

    final WorkRepository workRepository;
    final ModelMapper modelMapper;
    final WorkingLogService workingLogService;
    final WorkingLogRepository workingLogRepository;

    public Page<Work> search(WorkSearchRequest request) {
        Pageable pageable = (request.getPage() != null && request.getSize() != null) ?
                PageRequest.of(request.getPage(), request.getSize()) : PageRequest.of(0, 10);
        return workRepository.search(request, pageable);
    }


    public Work create(WorkDTO payload) {
        Work work;
        String previousStatus = null;
        if (payload.getId() != null && workRepository.existsById(payload.getId())) {
            // Nếu có id và tồn tại trong cơ sở dữ liệu thì lấy ra đối tượng để cập nhật
            work = workRepository.findById(payload.getId()).orElseThrow(() -> new CustomException("Work not found"));
            previousStatus = work.getStatus();
            modelMapper.map(payload, work);
            if (!Objects.equals(previousStatus, payload.getStatus())) {
                WorkingLogDTO workingLogDTO = new WorkingLogDTO();
                workingLogDTO.setObjectName("Work");
                workingLogDTO.setStatusNew(payload.getStatus());
                workingLogDTO.setStatusOld(work.getStatus());
                workingLogDTO.setWorkHourNew(String.valueOf(payload.getWorkHours()));
                workingLogDTO.setWorkHourOld(String.valueOf(work.getWorkHours()));
                workingLogDTO.setDescriptionNew(payload.getDescription());
                workingLogDTO.setDescriptionOld(work.getDescription());
                workingLogService.createWorkLog(workingLogDTO, work.getId());
            }
        } else {
            // Nếu không có id hoặc id không tồn tại thì tạo mới
            work = modelMapper.map(payload, Work.class);
            work.setId(UUID.randomUUID().toString());
            work.setUsed(1);
            WorkingLogDTO workingLogDTO = getWorkingLogDTO(payload, work);
            workingLogService.createWorkLog(workingLogDTO, work.getId());
        }

        return workRepository.save(work);
    }


    public Work update(String id, WorkDTO payload) {
        var workTemp = workRepository.findById(id).orElseThrow(() -> new CustomException("Work not found"));
        modelMapper.map(payload, workTemp);
        return workRepository.save(workTemp);
    }

    public Work findById(String id) {
        Work work = workRepository.findById(id).orElseThrow(() -> new CustomException(ErrorApp.NOT_FOUND));
        work.setWorkingLogs(workingLogRepository.findAllByObjectIdAndUsed(id, work.getUsed()));
        return work;
    }

    public Work delete(String id) {
        Work work = workRepository.findById(id).orElseThrow(() -> new CustomException(ErrorApp.NOT_FOUND));
        if (work.getUsed().equals(0)) {
            throw new CustomException("Already deleted");
        }
        workingLogService.deleteByObjectId(id);
        work.setUsed(0);
        return workRepository.save(work);
    }

    @NotNull
    private WorkingLogDTO getWorkingLogDTO(WorkDTO payload, Work work) {
        WorkingLogDTO workingLogDTO = new WorkingLogDTO();
        workingLogDTO.setObjectId(work.getId());
        workingLogDTO.setObjectName("Work");
        if (payload.getStatus() != null)
            workingLogDTO.setStatusNew(work.getStatus());
        else workingLogDTO.setStatusNew(null);
        if (payload.getDescription() != null)
            workingLogDTO.setDescriptionNew(work.getDescription());
        else workingLogDTO.setDescriptionNew(null);
        return workingLogDTO;
    }
}
