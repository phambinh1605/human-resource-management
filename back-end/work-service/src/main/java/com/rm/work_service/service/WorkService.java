package com.rm.work_service.service;


import com.rm.work_service.dto.WorkDTO;
import com.rm.work_service.dto.WorkingLogDTO;
import com.rm.work_service.dto.request.WorkSearchRequest;
import com.rm.work_service.entity.Work;
import com.rm.work_service.entity.WorkingLog;
import com.rm.work_service.repository.WorkRepository;
import com.rm.work_service.repository.WorkingLogRepository;
import com.rm.work_service.utils.Constants;
import com.rm.work_service.utils.ErrorApp;
import com.rm.work_service.utils.Exceptions.CustomException;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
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
                workingLogDTO.setStatusNew(payload.getStatus());
                workingLogDTO.setStatusOld(work.getStatus());
                workingLogDTO.setWorkHourNew(String.valueOf(payload.getWorkHours()));
                workingLogDTO.setWorkHourOld(String.valueOf(work.getWorkHours()));
                workingLogDTO.setDescriptionNew(payload.getDescription());
                workingLogDTO.setDescriptionOld(work.getDescription());
                workingLogService.createWorkLog(workingLogDTO, work.getId(), "Work");
            }
        } else {
            // Nếu không có id hoặc id không tồn tại thì tạo mới
            work = modelMapper.map(payload, Work.class);
            work.setId(UUID.randomUUID().toString());
            work.setUsed(1);
            WorkingLogDTO workingLogDTO = getWorkingLogDTO(payload, work);
            workingLogService.createWorkLog(workingLogDTO, work.getId(), "Work");
        }

        return workRepository.save(work);
    }


    public Work update(String id, WorkDTO payload) {
        var workTemp = workRepository.findById(id).orElseThrow(() -> new CustomException("Work not found"));
        modelMapper.typeMap(WorkDTO.class, Work.class).addMappings(mapper -> {
            mapper.skip(Work::setId); // Skip setting the ID
        });
        if (payload.getWorkingLogs() != null && !payload.getWorkingLogs().isEmpty()) {
            WorkingLog workingLogUpdate = workingLogService.update(payload.getWorkingLogs(), workTemp.getId(), "Work");
            if (workingLogUpdate != null) {
                workTemp.setStatus(workingLogUpdate.getStatusNew());
            }
        }
        return workRepository.save(workTemp);
    }

    public List<Work> updateList(List<WorkDTO> payloads) {
        List<Work> updatedWorks = new ArrayList<>();
        for (WorkDTO payload : payloads) {
            Work workTemp = workRepository.findById(payload.getId())
                    .orElseThrow(() -> new CustomException("Work with ID " + payload.getId() + " not found"));
            modelMapper.map(payload, workTemp);
            if (payload.getWorkingLogs() != null && !payload.getWorkingLogs().isEmpty()) {
                WorkingLog workingLogUpdate = workingLogService.update(payload.getWorkingLogs(), workTemp.getId(), "Work");
                if (workingLogUpdate != null) {
                    workTemp.setStatus(workingLogUpdate.getStatusNew());
                }
            }

            updatedWorks.add(workRepository.save(workTemp));
        }
        return updatedWorks;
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

    @Transactional
    public void deleteWorks(List<String> workIds){
        List<Work> works = this.workRepository.findAllByIdIn(workIds);
        List<Work> worksToUpdate = new ArrayList<>();
        for( Work w : works) {
            if(w.getUsed().equals(0)){
                throw new CustomException("Already deleted");
            }
            workingLogService.deleteByObjectId(w.getId());
            w.setUsed(0);
            worksToUpdate.add(w);
        }
        this.workRepository.saveAll(worksToUpdate);
    }

    @NotNull
    private WorkingLogDTO getWorkingLogDTO(WorkDTO payload, Work work) {
        WorkingLogDTO workingLogDTO = new WorkingLogDTO();
        workingLogDTO.setObjectId(work.getId());
        if (payload.getStatus() != null)
            workingLogDTO.setStatusNew(work.getStatus());
        else workingLogDTO.setStatusNew(null);
        if (payload.getDescription() != null)
            workingLogDTO.setDescriptionNew(work.getDescription());
        else workingLogDTO.setDescriptionNew(null);
        return workingLogDTO;
    }
}
