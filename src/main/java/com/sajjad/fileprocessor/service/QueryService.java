package com.sajjad.fileprocessor.service;

import com.sajjad.fileprocessor.model.FileRecord;
import com.sajjad.fileprocessor.dto.QueryParams;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Sprint 2 — Dynamic query engine.
 * Builds JPA Specifications from user-supplied filter parameters.
 */
public interface QueryService {

    /**
     * Search file records using dynamic filters.
     *
     * @param params   filter parameters (date range, status, category, keyword)
     * @param pageable pagination and sorting info
     * @return page of matching FileRecord rows
     */
    Page<FileRecord> search(QueryParams params, Pageable pageable);
}
