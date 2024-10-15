package com.rm.work_service.controller;

import com.rm.work_service.dto.request.WorkSearchRequest;
import com.rm.work_service.service.ExportService;
import com.rm.work_service.service.ReportService;
import com.rm.work_service.utils.ResponseUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportController {

    final ReportService reportService;
    final ExportService exportService;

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

    @SneakyThrows
    @GetMapping(value = "/report-mm-year/export-excel", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> getResultReportExcel(@RequestParam Map<String, Object> searchModel) {
        ByteArrayOutputStream file = exportService.exportExcelReportMMByYear(searchModel);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report1.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(file.toByteArray());
    }
}
