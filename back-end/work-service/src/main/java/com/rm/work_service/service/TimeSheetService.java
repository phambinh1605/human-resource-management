package com.rm.work_service.service;

import com.rm.work_service.dto.TimeSheetDTO;
import com.rm.work_service.dto.TimeSheetSearchDTO;
import com.rm.work_service.dto.request.TimeSheetSearchRequest;
import com.rm.work_service.dto.response.TimeSheetSearchResponse;
import com.rm.work_service.entity.TimeSheet;
import com.rm.work_service.repository.TimeSheetRepository;
import com.rm.work_service.utils.Exceptions.CustomException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TimeSheetService {

    TimeSheetRepository timeSheetRepository;
    ModelMapper modelMapper;

    public List<TimeSheet> create(List<TimeSheetDTO> payloads) {
        List<TimeSheet> timeSheets = payloads.stream().map(dto -> {
            TimeSheet temp;
            if (dto.getId() == null) {
                temp = modelMapper.map(dto, TimeSheet.class);
                temp.setId(UUID.randomUUID().toString());
            } else {
                temp = timeSheetRepository.findById(dto.getId())
                        .orElseThrow(() -> new CustomException("TimeSheet not found with id: " + dto.getId()));
                modelMapper.map(dto, temp);
            }
            temp.setUsed(1);
            return temp;
        }).collect(Collectors.toList());

        return timeSheetRepository.saveAll(timeSheets);
    }

    public Object search(TimeSheetSearchRequest request) {
        if (request.getPage() == null || request.getSize() == null) {
            List<TimeSheetSearchResponse> responses = timeSheetRepository.searchWithoutPagination(request);
            return responses.stream()
                    .map(TimeSheetSearchDTO::new)
                    .collect(Collectors.toList());
        } else {

            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            Page<TimeSheetSearchResponse> responses = timeSheetRepository.search(request, pageable);
            return responses.map(TimeSheetSearchDTO::new);
        }
    }

}
