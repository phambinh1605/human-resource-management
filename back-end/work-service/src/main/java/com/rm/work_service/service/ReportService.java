package com.rm.work_service.service;

import com.rm.work_service.dto.IMMByYearDTO;
import com.rm.work_service.dto.MMByProjectDTO;
import com.rm.work_service.dto.response.IMMByProjectResponse;
import com.rm.work_service.dto.response.IMMByYear;
import com.rm.work_service.repository.WorkRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class ReportService {

    final WorkRepository workRepository;

    public List<MMByProjectDTO> countMMByProject(Map<String, Object> searchModel) {
        String projectId = (String) searchModel.get("projectId");
        LocalDate startDate = parseDate(searchModel, "startDate");
        LocalDate endDate = parseDate(searchModel, "endDate");

        List<IMMByProjectResponse> responses = workRepository.reportByProject(projectId, startDate, endDate);
        return responses.stream()
                .map(MMByProjectDTO::new)
                .collect(Collectors.toList());
    }

    public List<IMMByYearDTO> countMMByYear(Map<String, Object> searchModel) {
        String yearString = (String) searchModel.get("year");
        Integer year = Integer.parseInt(yearString);

        List<IMMByYear> responses = workRepository.reportByYear(year);
        return responses.stream()
                .map(IMMByYearDTO::new)
                .collect(Collectors.toList());
    }

    private LocalDate parseDate(Map<String, Object> searchModel, String key) {
        return Optional.ofNullable(searchModel.get(key))
                .map(Object::toString)
                .map(part -> LocalDate.parse(part.trim(), DateTimeFormatter.ISO_DATE))
                .orElse(null);
    }
}
