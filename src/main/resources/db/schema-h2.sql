-- H2 建表
DROP TABLE IF EXISTS t_resume;
CREATE TABLE t_resume (
    id              BIGINT       AUTO_INCREMENT PRIMARY KEY,
    file_name       VARCHAR(255) NOT NULL,
    file_type       VARCHAR(16)  NOT NULL,
    content_text    CLOB,
    status          VARCHAR(16)  NOT NULL,
    score           INT,
    dimensions_json CLOB,
    suggestions_json CLOB,
    summary         VARCHAR(1000),
    error_msg       VARCHAR(1000),
    retry_count     INT          NOT NULL DEFAULT 0,
    create_time     TIMESTAMP    NOT NULL,
    update_time     TIMESTAMP    NOT NULL
);
CREATE INDEX idx_status ON t_resume (status);
