CREATE TABLE api_usage_metrics (
    metric_date DATE NOT NULL,
    request_path TEXT NOT NULL,
    http_method VARCHAR(10) NOT NULL,
    response_status SMALLINT NOT NULL,
    request_count BIGINT NOT NULL DEFAULT 0,
    total_duration_ms BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (metric_date, request_path, http_method, response_status)
);

CREATE INDEX idx_api_usage_metrics_date ON api_usage_metrics (metric_date DESC);
