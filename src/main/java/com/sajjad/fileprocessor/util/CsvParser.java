package com.sajjad.fileprocessor.util;

import com.opencsv.CSVReader;
import com.sajjad.fileprocessor.model.FileRecord;
import com.sajjad.fileprocessor.model.UploadedFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

/**
 * Parses CSV files using OpenCSV.
 * First row is treated as headers.
 */
@Component
@Slf4j
public class CsvParser {

    public List<FileRecord> parse(MultipartFile file, UploadedFile uploadedFile) throws Exception {
        List<FileRecord> records = new ArrayList<>();

        try (CSVReader reader = new CSVReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String[] headers = reader.readNext();
            if (headers == null)
                return records;

            String[] row;
            int rowIndex = 1;
            while ((row = reader.readNext()) != null) {
                Map<String, Object> rawData = new LinkedHashMap<>();
                String category = null;
                String status = null;
                LocalDate recordDate = null;

                for (int i = 0; i < headers.length; i++) {
                    String value = i < row.length ? row[i].trim() : "";
                    rawData.put(headers[i].trim(), value);

                    String lh = headers[i].toLowerCase().trim();
                    if (lh.equals("category"))
                        category = value;
                    if (lh.equals("status"))
                        status = value;
                    if (lh.contains("date") && !value.isEmpty()) {
                        try {
                            recordDate = LocalDate.parse(value);
                        } catch (Exception ignored) {
                        }
                    }
                }

                records.add(FileRecord.builder()
                        .uploadedFile(uploadedFile)
                        .rowIndex(rowIndex++)
                        .recordDate(recordDate)
                        .category(category)
                        .status(status)
                        .rawData(rawData)
                        .build());
            }
        }
        log.info("CsvParser: parsed {} rows from [{}]", records.size(), file.getOriginalFilename());
        return records;
    }
}
