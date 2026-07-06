-- AI-Native Data Hub ETL 模块建表脚本
-- PostgreSQL 16+

-- ============== ETL 流水线表 ==============
CREATE TABLE IF NOT EXISTS etl_pipeline (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    pipeline_name VARCHAR(100) NOT NULL,
    pipeline_code VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    datasource_id BIGINT,
    target_datasource_id BIGINT,
    schedule_cron VARCHAR(100),
    status INT NOT NULL DEFAULT 1,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0,
    UNIQUE(tenant_id, pipeline_code)
);

CREATE INDEX IF NOT EXISTS idx_etl_pipeline_tenant ON etl_pipeline(tenant_id);

-- ============== ETL 节点表 ==============
CREATE TABLE IF NOT EXISTS etl_node (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    pipeline_id BIGINT NOT NULL,
    node_name VARCHAR(100) NOT NULL,
    node_type VARCHAR(20) NOT NULL,
    node_config TEXT,
    prev_node_id BIGINT,
    next_node_id BIGINT,
    position_x INT,
    position_y INT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_etl_node_pipeline ON etl_node(pipeline_id);
CREATE INDEX IF NOT EXISTS idx_etl_node_tenant ON etl_node(tenant_id);

-- ============== ETL 任务实例表 ==============
CREATE TABLE IF NOT EXISTS etl_task (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    pipeline_id BIGINT NOT NULL,
    task_code VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    cost_ms BIGINT,
    record_count BIGINT,
    error_message TEXT,
    trigger_type VARCHAR(20) NOT NULL DEFAULT 'MANUAL',
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_etl_task_pipeline ON etl_task(pipeline_id);
CREATE INDEX IF NOT EXISTS idx_etl_task_tenant ON etl_task(tenant_id);
CREATE INDEX IF NOT EXISTS idx_etl_task_status ON etl_task(status);
CREATE INDEX IF NOT EXISTS idx_etl_task_time ON etl_task(create_time);
