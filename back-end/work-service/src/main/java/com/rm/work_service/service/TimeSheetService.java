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

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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

//    public Object search(TimeSheetSearchRequest request) {
//        if (request.getPage() == null || request.getSize() == null) {
//            List<TimeSheetSearchResponse> responses = timeSheetRepository.searchWithoutPagination(request);
//            return responses.stream()
//                    .map(TimeSheetSearchDTO::new)
//                    .collect(Collectors.toList());
//        } else {
//
//            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
//            Page<TimeSheetSearchResponse> responses = timeSheetRepository.search(request, pageable);
//            return responses.map(TimeSheetSearchDTO::new);
//        }
//    }

    public Object searchV2(TimeSheetSearchRequest request) {
        // Tìm kiếm dữ liệu không phân trang
        if (request.getPage() == null || request.getSize() == null) {
            List<TimeSheetSearchResponse> responses = timeSheetRepository.searchWithoutPagination(request);

            // Nhóm theo employeeId để tính các số liệu tổng
            Map<String, List<TimeSheetSearchResponse>> groupedByEmployeeId = responses.stream()
                    .collect(Collectors.groupingBy(TimeSheetSearchResponse::getEmployeeId));

            // Tính toán tổng và ánh xạ sang DTO
            return groupedByEmployeeId.entrySet().stream()
                    .flatMap(entry -> {
                        List<TimeSheetSearchResponse> employeeTimeSheets = entry.getValue();
                        String employeeId = entry.getKey();

                        // Tính actualWorkingDays (số ngày công thực tế đi làm)
                        BigDecimal actualWorkingDays = BigDecimal.valueOf(employeeTimeSheets.stream()
                                .filter(ts -> new BigDecimal(ts.getWorkHours()).compareTo(BigDecimal.ZERO) > 0 && !ts.getHoliday())
                                .count());

                        // Tính paidHolidayDays (số ngày nghỉ lễ tính lương)
                        BigDecimal paidHolidayDays = BigDecimal.valueOf(employeeTimeSheets.stream()
                                .filter(ts -> ts.getHoliday() && new BigDecimal(ts.getWorkHours()).compareTo(BigDecimal.ZERO) > 0)
                                .count());

                        // Tính paidWorkingDays (số ngày công tính lương trong tháng)
                        BigDecimal paidWorkingDays = BigDecimal.valueOf(employeeTimeSheets.stream()
                                .filter(ts -> {
                                    LocalDateTime date = ts.getDate();
                                    DayOfWeek dayOfWeek = date.getDayOfWeek();
                                    // Tính số ngày từ Thứ 2 đến Thứ 6
                                    return dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY;
                                })
                                .count());

                        // Trả về từng bản ghi với tổng số liệu
                        return employeeTimeSheets.stream()
                                .map(response -> new TimeSheetSearchDTO(
                                        response,
                                        actualWorkingDays,
                                        paidHolidayDays,
                                        paidWorkingDays
                                ));
                    })
                    .collect(Collectors.toList());
        } else {
            // Tìm kiếm dữ liệu có phân trang
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            Page<TimeSheetSearchResponse> responses = timeSheetRepository.search(request, pageable);

            // Tính toán cho từng bản ghi có phân trang
            return responses.map(response -> {
                // Nhóm các bản ghi theo employeeId để tính tổng
                List<TimeSheetSearchResponse> employeeTimeSheets = Collections.singletonList(response);

                // Tính actualWorkingDays
                BigDecimal actualWorkingDays = BigDecimal.valueOf(employeeTimeSheets.stream()
                        .filter(ts -> new BigDecimal(ts.getWorkHours()).compareTo(BigDecimal.ZERO) > 0 && !ts.getHoliday())
                        .count());

                // Tính paidHolidayDays
                BigDecimal paidHolidayDays = BigDecimal.valueOf(employeeTimeSheets.stream()
                        .filter(ts -> ts.getHoliday() && new BigDecimal(ts.getWorkHours()).compareTo(BigDecimal.ZERO) > 0)
                        .count());

                // Tính paidWorkingDays
                BigDecimal paidWorkingDays = BigDecimal.valueOf(employeeTimeSheets.stream()
                        .filter(ts -> {
                            LocalDateTime date = ts.getDate();
                            DayOfWeek dayOfWeek = date.getDayOfWeek();
                            return dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY;
                        })
                        .count());

                // Trả về TimeSheetSearchDTO cho từng bản ghi
                return new TimeSheetSearchDTO(
                        response,
                        actualWorkingDays,
                        paidHolidayDays,
                        paidWorkingDays
                );
            });
        }
    }


}
