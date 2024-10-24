package com.rm.work_service.service;


import com.rm.work_service.dto.WorkingLogDTO;
import com.rm.work_service.dto.request.WorkRequest;
import com.rm.work_service.dto.request.WorkSearchRequest;
import com.rm.work_service.entity.Work;
import com.rm.work_service.entity.WorkingLog;
import com.rm.work_service.repository.WorkRepository;
import com.rm.work_service.repository.WorkingLogRepository;
import com.rm.work_service.utils.ErrorApp;
import com.rm.work_service.utils.Exceptions.CustomException;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Slf4j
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



    public Work create(WorkRequest request) {
        Work work;
        String previousStatus;
        if (request.getId() != null && workRepository.existsById(request.getId())) {
            // Nếu có id và tồn tại trong cơ sở dữ liệu thì lấy ra đối tượng để cập nhật
            work = workRepository.findById(request.getId()).orElseThrow(() -> new CustomException("Work not found"));
            previousStatus = work.getStatus();
            modelMapper.map(request, work);
            if (!Objects.equals(previousStatus, request.getStatus())) {
                WorkingLogDTO workingLogDTO = new WorkingLogDTO();
                workingLogDTO.setStatusNew(request.getStatus());
                workingLogDTO.setStatusOld(work.getStatus());
                workingLogDTO.setWorkHourNew(String.valueOf(request.getWorkHours()));
                workingLogDTO.setWorkHourOld(String.valueOf(work.getWorkHours()));
                workingLogDTO.setDescriptionNew(request.getDescription());
                workingLogDTO.setDescriptionOld(work.getDescription());
                workingLogService.createWorkLog(workingLogDTO, work.getId(), "Work");
            }
        } else {
            // Nếu không có id hoặc id không tồn tại thì tạo mới
            work = modelMapper.map(request, Work.class);
            work.setId(UUID.randomUUID().toString());
            work.setUsed(1);
            WorkingLogDTO workingLogDTO = getWorkingLogDTO(request, work);
            WorkingLog newWorkingLog = this.workingLogService.createWorkLog(workingLogDTO, work.getId(), "Work");
            if(newWorkingLog != null) {
                work.setStatus(newWorkingLog.getStatusNew());
                log.error(newWorkingLog.toString());
            }
        }
        return workRepository.save(work);
    }

    public List<Work> getWorksByProjectId(String id) {
        List<Work> works = this.workRepository.findAllByProjectId(id);
        works.forEach(w -> w.setWorkingLogs(workingLogRepository.findAllByObjectIdAndUsed(w.getId(), w.getUsed())));
        return works.stream().filter(w -> w.getUsed() != null && w.getUsed().equals(1)).collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('PM') or hasRole('ADMIN')")
    public Work update(String id, WorkRequest request) {
        Work workTemp = workRepository.findById(id).orElseThrow(() -> new CustomException("Work not found"));
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.typeMap(WorkRequest.class, Work.class).addMappings(mapper -> {
            mapper.skip(Work::setId);  // Prevents ModelMapper from setting the ID
        });
        workTemp.setStatus(request.getStatus());
        workTemp.setDescription(request.getDescription());
        workTemp.setWorkHours(request.getWorkHours());
        workTemp.setType(request.getType());
//        if(request.getStatus() == workTemp.getStatus())
        if (request.getWorkingLog() != null ) {
            WorkingLog workingLogUpdate = workingLogService.update(request.getWorkingLog(), workTemp.getId(), "Work");
            if (workingLogUpdate != null) {
                workTemp.setStatus(workingLogUpdate.getStatusNew());
            }
        }
        return workRepository.save(workTemp);
    }

    @PreAuthorize("hasRole('PM') or hasRole('ADMIN')")
    public List<Work> updateList(List<WorkRequest> requests) {
        List<Work> updatedWorks = new ArrayList<>();
        for (WorkRequest request : requests) {
            Work workTemp = workRepository.findById(request.getId())
                    .orElseThrow(() -> new CustomException("Work with ID " + request.getId() + " not found"));
            modelMapper.map(requests, workTemp);
            if (request.getWorkingLog() != null) {
                log.error("workingLog {}", request.getWorkingLog());
                WorkingLog workingLogUpdate = workingLogService.update(request.getWorkingLog(), workTemp.getId(), "Work");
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

    @PreAuthorize("hasRole('PM') or hasRole('ADMIN')")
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
    private WorkingLogDTO getWorkingLogDTO(WorkRequest request, Work work) {
        WorkingLogDTO workingLogDTO = new WorkingLogDTO();
        workingLogDTO.setObjectId(work.getId());
        if (request.getStatus() != null)
            workingLogDTO.setStatusNew(work.getStatus());
        else workingLogDTO.setStatusNew(null);
        if (request.getDescription() != null)
            workingLogDTO.setDescriptionNew(work.getDescription());
        else workingLogDTO.setDescriptionNew(null);
        return workingLogDTO;
    }
}
