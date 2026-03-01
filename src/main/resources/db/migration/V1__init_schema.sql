-- =============================================================
-- V1 — Initial schema for File Processing Microservice
-- =============================================================

-- --------------------------------
-- uploaded_files
-- --------------------------------
CREATE TABLE IF NOT EXISTS uploaded_files (
    id          BIGSERIAL    PRIMARY KEY,
    file_name   VARCHAR(255) NOT NULL,
    file_type   VARCHAR(20)  NOT NULL,
    uploaded_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    uploaded_by VARCHAR(100),
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
);

-- --------------------------------
-- file_records
-- --------------------------------
CREATE TABLE IF NOT EXISTS file_records (
    id          BIGSERIAL    PRIMARY KEY,
    file_id     BIGINT       NOT NULL REFERENCES uploaded_files(id) ON DELETE CASCADE,
    row_index   INT          NOT NULL,
    record_date DATE,
    category    VARCHAR(100),
    status      VARCHAR(50),
    raw_data    JSONB        NOT NULL DEFAULT '{}',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- --------------------------------
-- query_log
-- --------------------------------
CREATE TABLE IF NOT EXISTS query_log (
    id           BIGSERIAL   PRIMARY KEY,
    user_name    VARCHAR(100),
    query_params JSONB,
    executed_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    result_count INT
);

-- =============================================================
-- Indexes for query performance
-- =============================================================
CREATE INDEX IF NOT EXISTS idx_file_records_file_id   ON file_records(file_id);
CREATE INDEX IF NOT EXISTS idx_file_records_date      ON file_records(record_date);
CREATE INDEX IF NOT EXISTS idx_file_records_status    ON file_records(status);
CREATE INDEX IF NOT EXISTS idx_file_records_category  ON file_records(category);
CREATE INDEX IF NOT EXISTS idx_file_records_raw_gin   ON file_records USING GIN(raw_data);
CREATE INDEX IF NOT EXISTS idx_uploaded_files_type    ON uploaded_files(file_type);
CREATE INDEX IF NOT EXISTS idx_uploaded_files_status  ON uploaded_files(status);
