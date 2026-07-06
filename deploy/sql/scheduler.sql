-- AI-Native Data Hub 调度中心模块建表脚本
-- PostgreSQL 16+

-- ============== 调度任务表 ==============
CREATE TABLE IF NOT EXISTS scheduler_job (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    job_name VARCHAR(100) NOT NULL,
    job_code VARCHAR(50) NOT NULL,
    job_group VARCHAR(50),
    job_type VARCHAR(20) NOT NULL,
    target_id BIGINT,
    target_type VARCHAR(50),
    cron_expression VARCHAR(100),
    description VARCHAR(500),
    status INT NOT NULL DEFAULT 1,
    misfire_policy VARCHAR(20) NOT NULL DEFAULT 'FIRE_NOW',
    concurrent INT NOT NULL DEFAULT 0,
    previous_fire_time TIMESTAMP,
    next_fire_time TIMESTAMP,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0,
    UNIQUE(tenant_id, job_code)
);

CREATE INDEX IF NOT EXISTS idx_scheduler_job_tenant ON scheduler_job(tenant_id);
CREATE INDEX IF NOT EXISTS idx_scheduler_job_group ON scheduler_job(job_group);
CREATE INDEX IF NOT EXISTS idx_scheduler_job_type ON scheduler_job(job_type);
CREATE INDEX IF NOT EXISTS idx_scheduler_job_status ON scheduler_job(status);

-- ============== 调度日志表 ==============
CREATE TABLE IF NOT EXISTS scheduler_log (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    job_id BIGINT NOT NULL,
    job_name VARCHAR(100),
    trigger_type VARCHAR(20) NOT NULL DEFAULT 'MANUAL',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    cost_ms BIGINT,
    input_data TEXT,
    output_data TEXT,
    error_message TEXT,
    retry_count INT NOT NULL DEFAULT 0,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_scheduler_log_tenant ON scheduler_log(tenant_id);
CREATE INDEX IF NOT EXISTS idx_scheduler_log_job ON scheduler_log(job_id);
CREATE INDEX IF NOT EXISTS idx_scheduler_log_status ON scheduler_log(status);
CREATE INDEX IF NOT EXISTS idx_scheduler_log_time ON scheduler_log(create_time);
