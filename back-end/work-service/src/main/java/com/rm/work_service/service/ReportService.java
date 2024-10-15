package com.rm.work_service.service;

import com.rm.work_service.dto.IMMByYearDTO;
import com.rm.work_service.dto.MMByProjectDTO;
import com.rm.work_service.dto.response.IMMByProjectResponse;
import com.rm.work_service.dto.response.IMMByYear;
import com.rm.work_service.dto.response.MMYearFinalResponse;
import com.rm.work_service.repository.WorkRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class ReportService {

    final WorkRepository workRepository;

    public Page<MMByProjectDTO> countMMByProject(Map<String, Object> searchModel, Pageable pageable) {
        String projectId = (String) searchModel.get("projectId");
        LocalDate startDate = parseDate(searchModel, "startDate");
        LocalDate endDate = parseDate(searchModel, "endDate");

        Page<IMMByProjectResponse> responses = workRepository.reportByProject(projectId, startDate, endDate, pageable);
        return responses.map(MMByProjectDTO::new);
    }

    public List<IMMByYearDTO> countMMByYear(Map<String, Object> searchModel) {
        String yearString = (String) searchModel.get("year");
        Integer year = Integer.parseInt(yearString);

        List<IMMByYear> responses = workRepository.reportByYear(year);
        var temp = responses.stream()
                .map(IMMByYearDTO::new)
                .toList();
        return temp.stream().peek(item -> {
            BigDecimal totalMM = item.getJanMM().add(item.getFebMM()).add(item.getAprMM()).add(item.getMarMM())
                    .add(item.getMayMM()).add(item.getJunMM()).add(item.getJulMM()).add(item.getAugMM()).add(item.getSepMM())
                    .add(item.getOctMM()).add(item.getNovMM()).add(item.getDecMM());
            item.setTotalMM(totalMM);
        }).collect(Collectors.toList());
    }

    public MMYearFinalResponse countAndTotalMMByYear(Map<String, Object> searchModel) {
        String yearString = (String) searchModel.get("year");
        Integer year = Integer.parseInt(yearString);

        List<IMMByYear> responses = workRepository.reportByYear(year);
        List<IMMByYearDTO> mmByYearDTOList = responses.stream()
                .map(response -> {
                    IMMByYearDTO dto = new IMMByYearDTO(response);
                    BigDecimal totalMM = dto.getJanMM().add(dto.getFebMM()).add(dto.getMarMM()).add(dto.getAprMM())
                            .add(dto.getMayMM()).add(dto.getJunMM()).add(dto.getJulMM()).add(dto.getAugMM())
                            .add(dto.getSepMM()).add(dto.getOctMM()).add(dto.getNovMM()).add(dto.getDecMM());
                    dto.setTotalMM(totalMM);
                    return dto;
                })
                .collect(Collectors.toList());
        Map<String, String> totalMMByMonth = new HashMap<>();
        totalMMByMonth.put("Jan", formatBigDecimal(responses.stream().map(IMMByYear::getJanMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Feb", formatBigDecimal(responses.stream().map(IMMByYear::getFebMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Mar", formatBigDecimal(responses.stream().map(IMMByYear::getMarMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Apr", formatBigDecimal(responses.stream().map(IMMByYear::getAprMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("May", formatBigDecimal(responses.stream().map(IMMByYear::getMayMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Jun", formatBigDecimal(responses.stream().map(IMMByYear::getJunMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Jul", formatBigDecimal(responses.stream().map(IMMByYear::getJulMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Aug", formatBigDecimal(responses.stream().map(IMMByYear::getAugMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Sep", formatBigDecimal(responses.stream().map(IMMByYear::getSepMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Oct", formatBigDecimal(responses.stream().map(IMMByYear::getOctMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Nov", formatBigDecimal(responses.stream().map(IMMByYear::getNovMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        totalMMByMonth.put("Dec", formatBigDecimal(responses.stream().map(IMMByYear::getDecMM).reduce(BigDecimal.ZERO, BigDecimal::add)));
        BigDecimal totalMM = responses.stream()
                .map(response -> response.getJanMM()
                        .add(response.getFebMM())
                        .add(response.getMarMM())
                        .add(response.getAprMM())
                        .add(response.getMayMM())
                        .add(response.getJunMM())
                        .add(response.getJulMM())
                        .add(response.getAugMM())
                        .add(response.getSepMM())
                        .add(response.getOctMM())
                        .add(response.getNovMM())
                        .add(response.getDecMM()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // Tạo đối tượng trả về
        totalMMByMonth.put("totalMM", formatBigDecimal(totalMM));
        MMYearFinalResponse response = new MMYearFinalResponse();
        response.setMmByYearDTOList(mmByYearDTOList);
        response.setTotalMMByMonth(totalMMByMonth);

        return response;
    }

    private LocalDate parseDate(Map<String, Object> searchModel, String key) {
        return Optional.ofNullable(searchModel.get(key))
                .map(Object::toString)
                .map(part -> LocalDate.parse(part.trim(), DateTimeFormatter.ISO_DATE))
                .orElse(null);
    }

    private String formatBigDecimal(BigDecimal value) {
        return value.compareTo(BigDecimal.ZERO) == 0 ? "0" : value.stripTrailingZeros().toPlainString();
    }
}
