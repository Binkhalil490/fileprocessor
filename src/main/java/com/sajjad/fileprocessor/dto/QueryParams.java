package com.sajjad.fileprocessor.dto;

import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

/**
 * Data Transfer Object for query filter parameters.
 * Bound from the query form in the UI.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueryParams {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateTo;

    private String status;

    private String category;

    /** Full-text keyword search across rawData JSONB. */
    private String keyword;

    /** Filter by the originating file's type (EXCEL, CSV, HTML, TEXT). */
    private String fileType;
}
