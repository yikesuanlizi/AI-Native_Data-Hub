-- AI-Native Data Hub 数仓建模（Warehouse Modeling）模块建表脚本
-- PostgreSQL 16+

-- ============== 数仓模型表 ==============
CREATE TABLE IF NOT EXISTS wh_model (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    model_name VARCHAR(100) NOT NULL,
    model_code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(500),
    layer_type VARCHAR(20) NOT NULL,
    datasource_id BIGINT,
    target_table VARCHAR(200) NOT NULL,
    source_tables TEXT,
    build_sql TEXT,
    refresh_strategy VARCHAR(20) NOT NULL DEFAULT 'FULL',
    schedule_cron VARCHAR(100),
    status INT NOT NULL DEFAULT 1,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_wh_model_tenant ON wh_model(tenant_id);
CREATE INDEX IF NOT EXISTS idx_wh_model_layer ON wh_model(layer_type);

-- ============== 数仓表 ==============
CREATE TABLE IF NOT EXISTS wh_table (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    model_id BIGINT NOT NULL,
    table_name VARCHAR(200) NOT NULL,
    table_comment VARCHAR(500),
    layer_type VARCHAR(20),
    column_json TEXT,
    partition_json TEXT,
    ddl_sql TEXT,
    row_count BIGINT,
    table_size BIGINT,
    last_refresh_time TIMESTAMP,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_wh_table_tenant ON wh_table(tenant_id);
CREATE INDEX IF NOT EXISTS idx_wh_table_model ON wh_table(model_id);

-- ============== 数仓分层配置表 ==============
CREATE TABLE IF NOT EXISTS wh_layer (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    layer_code VARCHAR(20) NOT NULL,
    layer_name VARCHAR(50) NOT NULL,
    layer_order INT NOT NULL DEFAULT 0,
    description VARCHAR(500),
    color VARCHAR(20),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0,
    UNIQUE(tenant_id, layer_code)
);

CREATE INDEX IF NOT EXISTS idx_wh_layer_tenant ON wh_layer(tenant_id);

-- ============== DDL 执行历史表 ==============
CREATE TABLE IF NOT EXISTS wh_ddl_history (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    model_id BIGINT NOT NULL,
    table_name VARCHAR(200),
    ddl_sql TEXT,
    execute_status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    error_message TEXT,
    execute_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_wh_ddl_history_tenant ON wh_ddl_history(tenant_id);
CREATE INDEX IF NOT EXISTS idx_wh_ddl_history_model ON wh_ddl_history(model_id);

-- ============== 初始化分层配置数据 ==============
INSERT INTO wh_layer (tenant_id, layer_code, layer_name, layer_order, description, color) VALUES
(0, 'ODS', '原始数据层', 1, '原始数据层，与源系统数据结构保持一致', '#909399'),
(0, 'DWD', '明细数据层', 2, '明细数据层，清洗、规范化后的明细数据', '#409EFF'),
(0, 'DWS', '汇总数据层', 3, '汇总数据层，按主题轻度汇总', '#67C23A'),
(0, 'ADS', '应用数据层', 4, '应用数据层，面向应用的指标数据', '#E6A23C')
ON CONFLICT DO NOTHING;
