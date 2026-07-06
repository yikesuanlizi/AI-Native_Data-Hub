-- AI-Native Data Hub 数据目录（Data Catalog）模块
-- PostgreSQL 16+

-- ============== 资产分类表 ==============
CREATE TABLE IF NOT EXISTS catalog_category (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    parent_id BIGINT NOT NULL DEFAULT 0,
    category_name VARCHAR(100) NOT NULL,
    category_code VARCHAR(50) NOT NULL,
    icon VARCHAR(50),
    sort_order INT NOT NULL DEFAULT 0,
    description VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_catalog_category_tenant ON catalog_category(tenant_id);
CREATE INDEX IF NOT EXISTS idx_catalog_category_parent ON catalog_category(parent_id);

-- ============== 数据资产表 ==============
CREATE TABLE IF NOT EXISTS catalog_asset (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    category_id BIGINT,
    asset_name VARCHAR(200) NOT NULL,
    asset_code VARCHAR(100) NOT NULL,
    asset_type VARCHAR(20) NOT NULL,
    datasource_id BIGINT,
    schema_name VARCHAR(100),
    table_name VARCHAR(200),
    description VARCHAR(500),
    owner VARCHAR(100),
    tags VARCHAR(500),
    status INT NOT NULL DEFAULT 1,
    visit_count BIGINT NOT NULL DEFAULT 0,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_catalog_asset_tenant ON catalog_asset(tenant_id);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_category ON catalog_asset(category_id);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_datasource ON catalog_asset(datasource_id);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_type ON catalog_asset(asset_type);

-- ============== 标签字典表 ==============
CREATE TABLE IF NOT EXISTS catalog_tag (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    tag_name VARCHAR(50) NOT NULL,
    tag_code VARCHAR(50) NOT NULL,
    color VARCHAR(20),
    description VARCHAR(200),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_catalog_tag_tenant ON catalog_tag(tenant_id);

-- ============== 资产标签关联表（纯关联表，无 update_time/deleted） ==============
CREATE TABLE IF NOT EXISTS catalog_asset_tag (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    asset_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(asset_id, tag_id)
);

CREATE INDEX IF NOT EXISTS idx_catalog_asset_tag_tenant ON catalog_asset_tag(tenant_id);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_tag_asset ON catalog_asset_tag(asset_id);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_tag_tag ON catalog_asset_tag(tag_id);
