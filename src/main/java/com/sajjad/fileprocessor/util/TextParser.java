package com.sajjad.fileprocessor.util;

import com.sajjad.fileprocessor.model.FileRecord;
import com.sajjad.fileprocessor.model.UploadedFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Parses plain-text files.
 * Each non-empty line is stored as a single FileRecord
 * with rawData = {"line": <content>}.
 */
@Component
@Slf4j
public class TextParser {

    public List<FileRecord> parse(MultipartFile file, UploadedFile uploadedFile) throws Exception {
        List<FileRecord> records = new ArrayList<>();
        int rowIndex = 1;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank())
                    continue;
                Map<String, Object> rawData = new LinkedHashMap<>();
                rawData.put("line", line.trim());
                records.add(FileRecord.builder()
                        .uploadedFile(uploadedFile)
                        .rowIndex(rowIndex++)
                        .rawData(rawData)
                        .build());
            }
        }
        log.info("TextParser: parsed {} lines from [{}]", records.size(), file.getOriginalFilename());
        return records;
    }
}
