package com.sajjad.fileprocessor.repository;

import com.sajjad.fileprocessor.model.UploadedFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UploadedFileRepository extends JpaRepository<UploadedFile, Long> {

    List<UploadedFile> findByFileType(UploadedFile.FileType fileType);

    List<UploadedFile> findByStatus(UploadedFile.ProcessingStatus status);

    List<UploadedFile> findByUploadedBy(String uploadedBy);
}
