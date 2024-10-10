package com.rm.work_service.controller;

import com.rm.work_service.dto.request.WorkSearchRequest;
import com.rm.work_service.service.ReportService;
import com.rm.work_service.utils.ResponseUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportController {

    final ReportService reportService;

    @GetMapping(value = "report-mm-project", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> findMMProject(@RequestParam Map<String, Object> searchModel, Pageable pageable) {
        Object result = reportService.countMMByProject(searchModel, pageable);
        return ResponseUtils.getResponseEntity(result);
    }

    @GetMapping(value = "report-mm-year", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> findMMYear(@RequestParam Map<String, Object> searchModel) {
        Object result = reportService.countAndTotalMMByYear(searchModel);
        return ResponseUtils.getResponseEntity(result);
    }
}
