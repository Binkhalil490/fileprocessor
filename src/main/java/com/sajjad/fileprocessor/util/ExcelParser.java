package com.sajjad.fileprocessor.util;

import com.sajjad.fileprocessor.model.FileRecord;
import com.sajjad.fileprocessor.model.UploadedFile;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/**
 * Parses .xlsx and .xls files using Apache POI.
 * First row is treated as headers; subsequent rows become FileRecord entries.
 */
@Component
@Slf4j
public class ExcelParser {

    public List<FileRecord> parse(MultipartFile file, UploadedFile uploadedFile) throws Exception {
        List<FileRecord> records = new ArrayList<>();
        String name = file.getOriginalFilename();
        boolean isXlsx = name != null && name.toLowerCase().endsWith(".xlsx");

        try (InputStream is = file.getInputStream();
                Workbook workbook = isXlsx ? new XSSFWorkbook(is) : new HSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null)
                return records;

            // Build header list
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(cell.getStringCellValue().trim());
            }

            // Parse data rows
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null)
                    continue;

                Map<String, Object> rawData = new LinkedHashMap<>();
                LocalDate recordDate = null;
                String category = null;
                String status = null;

                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    String header = headers.get(j);
                    Object value = getCellValue(cell);
                    rawData.put(header, value);

                    // Map well-known column names
                    String lh = header.toLowerCase();
                    if ((lh.contains("date") || lh.equals("date")) && cell.getCellType() == CellType.NUMERIC
                            && DateUtil.isCellDateFormatted(cell)) {
                        recordDate = cell.getDateCellValue().toInstant()
                                .atZone(ZoneId.systemDefault()).toLocalDate();
                    }
                    if (lh.equals("category"))
                        category = String.valueOf(value);
                    if (lh.equals("status"))
                        status = String.valueOf(value);
                }

                records.add(FileRecord.builder()
                        .uploadedFile(uploadedFile)
                        .rowIndex(i)
                        .recordDate(recordDate)
                        .category(category)
                        .status(status)
                        .rawData(rawData)
                        .build());
            }
        }
        log.info("ExcelParser: parsed {} rows from [{}]", records.size(), name);
        return records;
    }

    private Object getCellValue(Cell cell) {
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getDateCellValue().toString()
                    : cell.getNumericCellValue();
            case BOOLEAN -> cell.getBooleanCellValue();
            case FORMULA -> cell.getCachedFormulaResultType() == CellType.NUMERIC
                    ? cell.getNumericCellValue()
                    : cell.getStringCellValue();
            default -> "";
        };
    }
}
