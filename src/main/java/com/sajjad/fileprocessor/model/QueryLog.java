package com.sajjad.fileprocessor.model;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Audit log that records every query executed on file records,
 * including the parameters used and the result count.
 */
@Entity
@Table(name = "query_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_name", length = 100)
    private String userName;

    /**
     * Query parameters serialized as JSONB for flexible storage.
     */
    @Type(JsonBinaryType.class)
    @Column(name = "query_params", columnDefinition = "jsonb")
    private Map<String, Object> queryParams;

    @Column(name = "executed_at", nullable = false)
    private LocalDateTime executedAt;

    @Column(name = "result_count")
    private Integer resultCount;

    @PrePersist
    protected void onCreate() {
        if (executedAt == null)
            executedAt = LocalDateTime.now();
    }
}
