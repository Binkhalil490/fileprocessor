package com.sajjad.fileprocessor.repository;

import com.sajjad.fileprocessor.model.FileRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * JpaSpecificationExecutor enables the dynamic query engine
 * (Sprint 2) to build complex predicates at runtime.
 */
@Repository
public interface FileRecordRepository extends JpaRepository<FileRecord, Long>,
        JpaSpecificationExecutor<FileRecord> {

    List<FileRecord> findByUploadedFile_Id(Long fileId);

    List<FileRecord> findByStatus(String status);

    List<FileRecord> findByCategory(String category);
}
