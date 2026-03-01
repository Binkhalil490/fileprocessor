package com.sajjad.fileprocessor.service.impl;

import com.sajjad.fileprocessor.model.FileRecord;
import com.sajjad.fileprocessor.model.UploadedFile;
import com.sajjad.fileprocessor.repository.FileRecordRepository;
import com.sajjad.fileprocessor.repository.UploadedFileRepository;
import com.sajjad.fileprocessor.service.FileParserService;
import com.sajjad.fileprocessor.util.ExcelParser;
import com.sajjad.fileprocessor.util.CsvParser;
import com.sajjad.fileprocessor.util.HtmlParser;
import com.sajjad.fileprocessor.util.TextParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileParserServiceImpl implements FileParserService {

    private final UploadedFileRepository uploadedFileRepository;
    private final FileRecordRepository fileRecordRepository;
    private final ExcelParser excelParser;
    private final CsvParser csvParser;
    private final HtmlParser htmlParser;
    private final TextParser textParser;

    @Override
    @Transactional
    public UploadedFile upload(MultipartFile file, String uploader) {
        String originalName = file.getOriginalFilename();
        UploadedFile.FileType fileType = detectType(originalName);

        // Persist the file metadata record
        UploadedFile uploadedFile = UploadedFile.builder()
                .fileName(originalName)
                .fileType(fileType)
                .uploadedBy(uploader)
                .status(UploadedFile.ProcessingStatus.PENDING)
                .build();
        uploadedFile = uploadedFileRepository.save(uploadedFile);

        // Parse and persist rows
        try {
            List<FileRecord> records = switch (fileType) {
                case EXCEL -> excelParser.parse(file, uploadedFile);
                case CSV -> csvParser.parse(file, uploadedFile);
                case HTML -> htmlParser.parse(file, uploadedFile);
                case TEXT -> textParser.parse(file, uploadedFile);
            };
            fileRecordRepository.saveAll(records);
            uploadedFile.setStatus(UploadedFile.ProcessingStatus.PROCESSED);
        } catch (Exception e) {
            log.error("Parsing failed for file [{}]: {}", originalName, e.getMessage(), e);
            uploadedFile.setStatus(UploadedFile.ProcessingStatus.FAILED);
        }

        return uploadedFileRepository.save(uploadedFile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileRecord> reparse(Long uploadedFileId) {
        return fileRecordRepository.findByUploadedFile_Id(uploadedFileId);
    }

    // -------------------------------------------------------------------------

    private UploadedFile.FileType detectType(String fileName) {
        if (fileName == null)
            return UploadedFile.FileType.TEXT;
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".xlsx") || lower.endsWith(".xls"))
            return UploadedFile.FileType.EXCEL;
        if (lower.endsWith(".csv"))
            return UploadedFile.FileType.CSV;
        if (lower.endsWith(".html") || lower.endsWith(".htm"))
            return UploadedFile.FileType.HTML;
        return UploadedFile.FileType.TEXT;
    }
}
