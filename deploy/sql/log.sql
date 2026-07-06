-- AI-Native Data Hub 日志中心（Log Center）模块建表脚本
-- PostgreSQL 16+

-- ============== 日志记录表 ==============
CREATE TABLE IF NOT EXISTS log_record (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    log_type VARCHAR(20) NOT NULL,
    module_name VARCHAR(50),
    action_name VARCHAR(100),
    user_id BIGINT,
    username VARCHAR(50),
    request_method VARCHAR(10),
    request_url VARCHAR(500),
    request_params TEXT,
    response_status INT,
    cost_ms BIGINT,
    ip VARCHAR(50),
    user_agent VARCHAR(500),
    error_message TEXT,
    extras_json TEXT,
    log_time TIMESTAMP,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_log_record_tenant ON log_record(tenant_id);
CREATE INDEX IF NOT EXISTS idx_log_record_type ON log_record(log_type);
CREATE INDEX IF NOT EXISTS idx_log_record_user ON log_record(user_id);
CREATE INDEX IF NOT EXISTS idx_log_record_module ON log_record(module_name);
CREATE INDEX IF NOT EXISTS idx_log_record_time ON log_record(log_time);
