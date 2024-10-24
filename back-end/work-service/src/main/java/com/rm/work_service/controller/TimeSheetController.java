package com.rm.work_service.controller;

import com.rm.work_service.dto.TimeSheetDTO;
import com.rm.work_service.dto.request.TimeSheetSearchRequest;
import com.rm.work_service.service.TimeSheetService;
import com.rm.work_service.utils.ResponseUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimeSheetController {

    final TimeSheetService timeSheetService;

    @PostMapping(value = "time-sheet", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> create(@RequestBody List<TimeSheetDTO> dto) {
        Object result = timeSheetService.create(dto);
        return ResponseUtils.getResponseEntity(result);
    }

    @GetMapping(value = "time-sheet/page", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> search(TimeSheetSearchRequest request) {
        Object result = timeSheetService.searchV2(request);
        return ResponseUtils.getResponseEntity(result);
    }

    //find by date
    @GetMapping(value = "time-sheet/date", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> searchByDate(String date) {
        Object result = timeSheetService.searchTimeSheetsByDate(date);
        return ResponseUtils.getResponseEntity(result);
    }
}
