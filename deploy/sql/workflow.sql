-- AI-Native Data Hub Workflow 模块建表脚本
-- PostgreSQL 16+

-- ============== 工作流定义表 ==============
CREATE TABLE IF NOT EXISTS wf_definition (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    wf_name VARCHAR(100) NOT NULL,
    wf_code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(500),
    category VARCHAR(50),
    dag_json TEXT,
    schedule_cron VARCHAR(100),
    status INT NOT NULL DEFAULT 0,
    version INT NOT NULL DEFAULT 1,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_wf_definition_tenant ON wf_definition(tenant_id);
CREATE INDEX IF NOT EXISTS idx_wf_definition_category ON wf_definition(category);

-- ============== 工作流实例表 ==============
CREATE TABLE IF NOT EXISTS wf_instance (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    wf_id BIGINT NOT NULL,
    instance_code VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    trigger_type VARCHAR(20) NOT NULL DEFAULT 'MANUAL',
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    cost_ms BIGINT,
    context_json TEXT,
    error_message TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_wf_instance_tenant ON wf_instance(tenant_id);
CREATE INDEX IF NOT EXISTS idx_wf_instance_wf ON wf_instance(wf_id);
CREATE INDEX IF NOT EXISTS idx_wf_instance_status ON wf_instance(status);
CREATE INDEX IF NOT EXISTS idx_wf_instance_time ON wf_instance(create_time);

-- ============== 节点执行日志表 ==============
CREATE TABLE IF NOT EXISTS wf_node_log (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    instance_id BIGINT NOT NULL,
    node_id VARCHAR(100) NOT NULL,
    node_name VARCHAR(100),
    node_type VARCHAR(50),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    cost_ms BIGINT,
    input_data TEXT,
    output_data TEXT,
    error_message TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_wf_node_log_tenant ON wf_node_log(tenant_id);
CREATE INDEX IF NOT EXISTS idx_wf_node_log_instance ON wf_node_log(instance_id);
CREATE INDEX IF NOT EXISTS idx_wf_node_log_status ON wf_node_log(status);
