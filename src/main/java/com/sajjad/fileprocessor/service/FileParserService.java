package com.sajjad.fileprocessor.service;

import com.sajjad.fileprocessor.model.FileRecord;
import com.sajjad.fileprocessor.model.UploadedFile;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

/**
 * Handles file upload, type detection, parsing, and persistence.
 */
public interface FileParserService {

    /**
     * Upload and parse a file. Stores the UploadedFile record and
     * all parsed FileRecord rows into the database.
     *
     * @param file     the multipart file received from the UI
     * @param uploader username or email of the uploader
     * @return the persisted UploadedFile with its generated id
     */
    UploadedFile upload(MultipartFile file, String uploader);

    /**
     * Re-parse an already uploaded file by its id.
     *
     * @param uploadedFileId the id of the UploadedFile to re-parse
     * @return the list of parsed FileRecord rows
     */
    List<FileRecord> reparse(Long uploadedFileId);
}
