package com.rm.work_service.service;

import com.rm.commonlibrary.dto.response.PageResponse;
import com.rm.work_service.dto.request.WorkRequest;
import com.rm.work_service.dto.response.WorkResponse;
import com.rm.work_service.entity.Work;
import com.rm.work_service.enums.Status;
import com.rm.work_service.enums.WorkType;
import com.rm.work_service.mapper.WorkMapper;
import com.rm.work_service.repository.WorkRepository;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Service
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class WorkService {
    WorkRepository workRepository;
    WorkMapper workMapper;
    public WorkResponse createWork(WorkRequest request) {
        Work work = this.workMapper.toWork(request);
        return this.workMapper.toWorkResponse(this.workRepository.save(work));
    }


    public PageResponse<WorkResponse> getAllWorks(int page, int size) {
        Sort sort = Sort.by("time").descending();
        Pageable pageable = PageRequest.of(page - 1 ,size, sort);
        var pageData = this.workRepository.findAll(pageable);
        return PageResponse.<WorkResponse>builder()
                .currentPage(page)
                .pageSize(pageData.getSize())
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .data(pageData.getContent().stream().map(this.workMapper::toWorkResponse).toList())
                .build();
    }

    public void deleteWorks(List<String> workIds){
        this.workRepository.deleteAllByIdIn(workIds);
    }


}
