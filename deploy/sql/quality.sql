-- AI-Native Data Hub 数据质量（Data Quality）模块建表脚本
-- PostgreSQL 16+

-- ============== 质量规则表 ==============
CREATE TABLE IF NOT EXISTS quality_rule (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    rule_name VARCHAR(100) NOT NULL,
    rule_code VARCHAR(50) NOT NULL,
    rule_type VARCHAR(20) NOT NULL,
    datasource_id BIGINT,
    schema_name VARCHAR(100),
    table_name VARCHAR(200),
    column_name VARCHAR(200),
    rule_expr TEXT,
    threshold NUMERIC(5,2),
    severity VARCHAR(20),
    status INT NOT NULL DEFAULT 1,
    description VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_quality_rule_tenant ON quality_rule(tenant_id);
CREATE INDEX IF NOT EXISTS idx_quality_rule_type ON quality_rule(rule_type);
CREATE INDEX IF NOT EXISTS idx_quality_rule_datasource ON quality_rule(datasource_id);
CREATE INDEX IF NOT EXISTS idx_quality_rule_table ON quality_rule(table_name);

-- ============== 质量检查任务表 ==============
CREATE TABLE IF NOT EXISTS quality_task (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    task_name VARCHAR(100) NOT NULL,
    task_code VARCHAR(50) NOT NULL,
    rule_ids VARCHAR(500),
    schedule_cron VARCHAR(100),
    status INT NOT NULL DEFAULT 1,
    last_execute_time TIMESTAMP,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_quality_task_tenant ON quality_task(tenant_id);

-- ============== 任务执行日志表 ==============
CREATE TABLE IF NOT EXISTS quality_task_log (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    task_id BIGINT NOT NULL,
    rule_id BIGINT NOT NULL,
    rule_name VARCHAR(100),
    check_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_count BIGINT,
    error_count BIGINT,
    pass_rate NUMERIC(5,2),
    cost_ms BIGINT,
    error_sample TEXT,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    error_message TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_quality_task_log_tenant ON quality_task_log(tenant_id);
CREATE INDEX IF NOT EXISTS idx_quality_task_log_task ON quality_task_log(task_id);
CREATE INDEX IF NOT EXISTS idx_quality_task_log_rule ON quality_task_log(rule_id);

-- ============== 质量报告表 ==============
CREATE TABLE IF NOT EXISTS quality_report (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    report_name VARCHAR(100) NOT NULL,
    task_id BIGINT NOT NULL,
    report_date DATE NOT NULL,
    total_rules INT,
    passed_rules INT,
    warning_rules INT,
    failed_rules INT,
    overall_score NUMERIC(5,2),
    report_json TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_quality_report_tenant ON quality_report(tenant_id);
CREATE INDEX IF NOT EXISTS idx_quality_report_task ON quality_report(task_id);
CREATE INDEX IF NOT EXISTS idx_quality_report_date ON quality_report(report_date);
