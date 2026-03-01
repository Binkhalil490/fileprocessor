package com.sajjad.fileprocessor.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Represents a file uploaded by the user.
 * Tracks metadata such as name, type, status, and upload time.
 */
@Entity
@Table(name = "uploaded_files")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UploadedFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    /**
     * File type — one of: EXCEL, CSV, HTML, TEXT
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "file_type", nullable = false, length = 20)
    private FileType fileType;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "uploaded_by", length = 100)
    private String uploadedBy;

    /**
     * Processing status — PENDING, PROCESSED, FAILED
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProcessingStatus status;

    @PrePersist
    protected void onCreate() {
        if (uploadedAt == null)
            uploadedAt = LocalDateTime.now();
        if (status == null)
            status = ProcessingStatus.PENDING;
    }

    public enum FileType {
        EXCEL, CSV, HTML, TEXT
    }

    public enum ProcessingStatus {
        PENDING, PROCESSED, FAILED
    }
}
