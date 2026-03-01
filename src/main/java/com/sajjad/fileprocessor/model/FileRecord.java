package com.sajjad.fileprocessor.model;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Represents one parsed row from an uploaded file.
 * The full row data is stored as JSONB for schema flexibility.
 */
@Entity
@Table(name = "file_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private UploadedFile uploadedFile;

    @Column(name = "row_index", nullable = false)
    private Integer rowIndex;

    @Column(name = "record_date")
    private LocalDate recordDate;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "status", length = 50)
    private String status;

    /**
     * Full row serialized as JSONB — supports flexible column mappings
     * across different file schemas without ALTER TABLE.
     */
    @Type(JsonBinaryType.class)
    @Column(name = "raw_data", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> rawData;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null)
            createdAt = LocalDateTime.now();
    }
}
