package com.rm.work_service.service;

import com.rm.work_service.dto.IMMByYearDTO;
import com.rm.work_service.dto.response.MMYearFinalResponse;
import com.rm.work_service.utils.XLXUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExportService {

    ReportService reportService;
    ExportExcelService exportExcelService;

    public ByteArrayOutputStream exportExcelReportMMByYear(Map<String, Object> searchModel) throws IOException {
        Map<String, Object> data = countAndTotalMMByYear(searchModel);
        MMYearFinalResponse list = reportService.countAndTotalMMByYear(searchModel);
        data.put("projectName", list.getMmByYearDTOList());
        data.put("sum", list.getTotalMMByMonth());
        String template = "report_mm_year.xlsx";
        return XLXUtils.autoSizeColumnsAllSheetV2(exportExcelService.downloadXlsUtils(template, data).toByteArray(), 3, 16);
    }

    private Map<String, Object> countAndTotalMMByYear(Map<String, Object> searchModel) {
        Map<String, Object> data = new HashMap<>();
        MMYearFinalResponse list = reportService.countAndTotalMMByYear(searchModel);
        data.put("data", list);
        data.put("year", searchModel.get("year"));
        return data;
    }
}
