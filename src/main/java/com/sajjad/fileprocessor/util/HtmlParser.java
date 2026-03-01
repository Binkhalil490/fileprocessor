package com.sajjad.fileprocessor.util;

import com.sajjad.fileprocessor.model.FileRecord;
import com.sajjad.fileprocessor.model.UploadedFile;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Parses HTML files using Jsoup.
 * Finds the first
 * <table>
 * element; first
 * <tr>
 * is treated as headers.
 */
@Component
@Slf4j
public class HtmlParser {

    public List<FileRecord> parse(MultipartFile file, UploadedFile uploadedFile) throws Exception {
        List<FileRecord> records = new ArrayList<>();
        byte[] bytes = file.getBytes();
        Document doc = Jsoup.parse(new String(bytes, StandardCharsets.UTF_8));

        Element table = doc.selectFirst("table");
        if (table == null) {
            log.warn("HtmlParser: no <table> found in [{}]", file.getOriginalFilename());
            return records;
        }

        Elements rows = table.select("tr");
        if (rows.isEmpty())
            return records;

        // Header row
        List<String> headers = new ArrayList<>();
        for (Element th : rows.get(0).select("th, td")) {
            headers.add(th.text().trim());
        }

        // Data rows
        for (int i = 1; i < rows.size(); i++) {
            Elements cells = rows.get(i).select("td");
            Map<String, Object> rawData = new LinkedHashMap<>();
            String category = null, status = null;

            for (int j = 0; j < headers.size(); j++) {
                String value = j < cells.size() ? cells.get(j).text().trim() : "";
                rawData.put(headers.get(j), value);
                String lh = headers.get(j).toLowerCase();
                if (lh.equals("category"))
                    category = value;
                if (lh.equals("status"))
                    status = value;
            }

            records.add(FileRecord.builder()
                    .uploadedFile(uploadedFile)
                    .rowIndex(i)
                    .category(category)
                    .status(status)
                    .rawData(rawData)
                    .build());
        }
        log.info("HtmlParser: parsed {} rows from [{}]", records.size(), file.getOriginalFilename());
        return records;
    }
}
