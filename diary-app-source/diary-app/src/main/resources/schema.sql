-- =====================================================
-- Boston City Campus Diary App - Database Schema
-- =====================================================

CREATE TABLE IF NOT EXISTS diary_entry (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    entry_date  DATE          NOT NULL,
    semester    VARCHAR(30)   NOT NULL,
    title       VARCHAR(200)  NOT NULL,
    description CLOB          NOT NULL,
    future_tasks CLOB,
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
