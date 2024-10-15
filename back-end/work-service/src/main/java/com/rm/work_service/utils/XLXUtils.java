package com.rm.work_service.utils;

import com.rm.work_service.utils.jxls_command.AutoRowHeightCommand;
import lombok.experimental.UtilityClass;
import org.apache.commons.jexl3.JexlBuilder;
import org.apache.commons.jexl3.JexlEngine;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jxls.builder.xls.XlsCommentAreaBuilder;
import org.jxls.common.Context;
import org.jxls.expression.JexlExpressionEvaluator;
import org.jxls.transform.Transformer;
import org.jxls.transform.poi.PoiTransformer;
import org.jxls.util.JxlsHelper;


import java.io.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class XLXUtils {
    public static void exportExcel(InputStream is, OutputStream os, Map<String, Object> model) throws IOException {
        exportExcel(is, os, model, new HashMap<>());
    }

    public static void exportExcel(InputStream is, OutputStream os, Map<String, Object> model, Map<String, Object> functionMap) throws IOException {
        Context context = PoiTransformer.createInitialContext();
        if (model != null) {
            for (String key : model.keySet()) {
                context.putVar(key, model.get(key));
            }
        }
        JxlsHelper jxlsHelper = JxlsHelper.getInstance();
        jxlsHelper.setHideTemplateSheet(true);
        jxlsHelper.setDeleteTemplateSheet(true);
        Transformer transformer = jxlsHelper.createTransformer(is, os);
        XlsCommentAreaBuilder.addCommandMapping("autoSize", AutoRowHeightCommand.class);
        if (!functionMap.isEmpty()) {
            JexlExpressionEvaluator evaluator = (JexlExpressionEvaluator) transformer.getTransformationConfig().getExpressionEvaluator();
            JexlEngine customJexlEngine = new JexlBuilder().namespaces(functionMap).create();
            evaluator.setJexlEngine(customJexlEngine);
        }
        jxlsHelper.processTemplate(context, transformer);
    }

    public ByteArrayOutputStream autoSizeColumnsAllSheet(byte[] input, Integer startRow, Integer startCol) throws IOException {
        try (
                var output = new ByteArrayOutputStream();
                var inputWb = new ByteArrayInputStream(input);
                Workbook workbook = new XSSFWorkbook(inputWb)
        ) {
            int numberOfSheets = workbook.getNumberOfSheets();
            for (int idx = 0; idx < numberOfSheets; idx++) {
                Sheet sheet = workbook.getSheetAt(idx);
                if (sheet.getPhysicalNumberOfRows() > 0) {
                    int numColumns = sheet.getRow(startRow).getLastCellNum(); // Số cột trong sheet
                    int[] columnWidths = new int[numColumns];
                    // Mảng để lưu độ rộng tối đa của từng cột
                    for (int i = 0; i < numColumns; i++) {
                        for (int j = Math.max(0, startRow); j <= sheet.getLastRowNum(); j++) {
                            Row row = sheet.getRow(j);
                            if (row != null) {
                                Cell cell = row.getCell(i);
                                if (cell != null) {
                                    int length;
                                    if (cell.getCellType() == CellType.STRING) {
                                        String cellValue = cell.getStringCellValue();

                                        // this is quite important part. In some excel spreadsheet you can have a values with line-breaks. It'll be cool to handle that scenario :)
                                        String[] arr = cellValue.split("\n"); // if cell contains complex value with line breaks, calculate only the longest line
                                        length = Arrays.stream(arr).map(String::length).max(Integer::compareTo).get();
                                    } else {
                                        length = cell.toString().length();
                                    }
                                    if (columnWidths[i] < length) { // if the current cell value is the longest one, save it to an array
                                        columnWidths[i] = length;
                                    }
                                    if (length > 38 * 1.45f) {
                                        row.setHeight((short) -1);
                                    }
                                }
                            }
                        }
                    }
                    for (int i = Math.max(0, startCol); i < columnWidths.length; i++) {
                        int width = (int) (columnWidths[i] * 1.1) * 256; // 1.45f <- you can change this value
                        try {

                            sheet.setColumnWidth(i, width + 1000);
                        } catch (IllegalArgumentException e) {
                            sheet.setColumnWidth(i, 38 * 256);
                        }
                    }
                }
            }
            workbook.write(output);
            return output;
        }
    }

    public ByteArrayOutputStream autoSizeColumnsAllSheetV2(byte[] input, Integer startRow, Integer startCol) throws IOException {
        try (
                var output = new ByteArrayOutputStream();
                var inputWb = new ByteArrayInputStream(input);
                Workbook workbook = new XSSFWorkbook(inputWb)
        ) {
            int numberOfSheets = workbook.getNumberOfSheets();
            for (int idx = 0; idx < numberOfSheets; idx++) {
                Sheet sheet = workbook.getSheetAt(idx);
                if (sheet.getPhysicalNumberOfRows() > 0) {
                    try {
                        int numColumns = sheet.getRow(startRow).getLastCellNum() - startCol; // Số cột trong sheet
                        int[] columnWidths = new int[numColumns];
                        for (int i = 0; i < numColumns; i++) {
                            for (int j = Math.max(0, startRow); j <= sheet.getLastRowNum(); j++) {
                                Row row = sheet.getRow(j);
                                if (row != null) {
                                    Cell cell = row.getCell(i + startCol);
                                    if (cell != null) {
                                        cell.removeCellComment();
                                        int length;
                                        if (cell.getCellType() == CellType.STRING) {
                                            String cellValue = cell.getStringCellValue();
                                            if (!cellValue.isEmpty()) {
                                                String[] arr = cellValue.split("\n"); // if cell contains complex value with line breaks, calculate only the longest line
                                                length = Arrays.stream(arr).map(String::length).max(Integer::compareTo).get();
                                            } else {
                                                length = 0;
                                            }
                                        } else {
                                            length = cell.toString().length();
                                        }
                                        if (columnWidths[i] < length) {
                                            columnWidths[i] = length;
                                        }
                                        if (length > 30) {
                                            row.setHeight((short) -1);
                                        }
                                    }
                                }
                            }
                        }
                        for (int i = 0; i < columnWidths.length; i++) {
                            int width = (int) (columnWidths[i] * 1.75f) * 256;
                            width = Math.max(width, 15 * 256);
                            try {
                                sheet.setColumnWidth(i + startCol, Math.min(width, 50 * 256));
                            } catch (IllegalArgumentException e) {
                                sheet.setColumnWidth(i + startCol, 50 * 256);
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
            workbook.write(output);
            return output;
        }
    }
}
