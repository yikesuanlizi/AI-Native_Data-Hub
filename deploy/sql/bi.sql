-- AI-Native Data Hub BI 仪表盘（Dashboard）模块建表脚本
-- PostgreSQL 16+

-- ============== BI 数据集表 ==============
CREATE TABLE IF NOT EXISTS bi_dataset (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    dataset_name VARCHAR(100) NOT NULL,
    dataset_code VARCHAR(50) NOT NULL,
    datasource_id BIGINT,
    dataset_type VARCHAR(20) NOT NULL DEFAULT 'SQL',
    query_sql TEXT,
    schema_json TEXT,
    cache_enabled INT NOT NULL DEFAULT 0,
    cache_ttl INT,
    description VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_bi_dataset_tenant ON bi_dataset(tenant_id);
CREATE INDEX IF NOT EXISTS idx_bi_dataset_datasource ON bi_dataset(datasource_id);

-- ============== BI 图表表 ==============
CREATE TABLE IF NOT EXISTS bi_chart (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    chart_name VARCHAR(100) NOT NULL,
    chart_code VARCHAR(50) NOT NULL,
    dataset_id BIGINT NOT NULL,
    chart_type VARCHAR(20) NOT NULL DEFAULT 'LINE',
    config_json TEXT,
    style_json TEXT,
    description VARCHAR(500),
    thumbnail VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_bi_chart_tenant ON bi_chart(tenant_id);
CREATE INDEX IF NOT EXISTS idx_bi_chart_dataset ON bi_chart(dataset_id);

-- ============== BI 仪表盘表 ==============
CREATE TABLE IF NOT EXISTS bi_dashboard (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    dashboard_name VARCHAR(100) NOT NULL,
    dashboard_code VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    layout_json TEXT,
    thumbnail VARCHAR(500),
    status INT NOT NULL DEFAULT 0,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_bi_dashboard_tenant ON bi_dashboard(tenant_id);
CREATE INDEX IF NOT EXISTS idx_bi_dashboard_status ON bi_dashboard(status);

-- ============== BI 仪表盘图表关联表（纯关联表，无 update_time/deleted） ==============
CREATE TABLE IF NOT EXISTS bi_dashboard_chart (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    dashboard_id BIGINT NOT NULL,
    chart_id BIGINT NOT NULL,
    position_x INT NOT NULL DEFAULT 0,
    position_y INT NOT NULL DEFAULT 0,
    width INT,
    height INT,
    config_json TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_bi_dashboard_chart_tenant ON bi_dashboard_chart(tenant_id);
CREATE INDEX IF NOT EXISTS idx_bi_dashboard_chart_dashboard ON bi_dashboard_chart(dashboard_id);
CREATE INDEX IF NOT EXISTS idx_bi_dashboard_chart_chart ON bi_dashboard_chart(chart_id);
