-- AI-Native Data Hub 知识库表初始化脚本
-- PostgreSQL 16+
-- 三层知识库：业务知识 / Schema知识 / 运维知识

-- ============== 业务知识表 ==============
CREATE TABLE IF NOT EXISTS knowledge_business (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    category VARCHAR(50),
    tags VARCHAR(500),
    source VARCHAR(100),
    author VARCHAR(50),
    status INT NOT NULL DEFAULT 1,
    version INT NOT NULL DEFAULT 1,
    embedding_status INT NOT NULL DEFAULT 0,
    create_by BIGINT,
    update_by BIGINT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_knowledge_business_tenant ON knowledge_business(tenant_id);
CREATE INDEX IF NOT EXISTS idx_knowledge_business_category ON knowledge_business(category);
CREATE INDEX IF NOT EXISTS idx_knowledge_business_status ON knowledge_business(status);

-- ============== Schema知识表 ==============
CREATE TABLE IF NOT EXISTS knowledge_schema (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    datasource_id BIGINT,
    database_name VARCHAR(100),
    schema_name VARCHAR(100),
    table_name VARCHAR(200),
    table_comment VARCHAR(500),
    column_info TEXT,
    business_desc TEXT,
    usage_notes TEXT,
    embedding_status INT NOT NULL DEFAULT 0,
    create_by BIGINT,
    update_by BIGINT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_knowledge_schema_tenant ON knowledge_schema(tenant_id);
CREATE INDEX IF NOT EXISTS idx_knowledge_schema_datasource ON knowledge_schema(datasource_id);
CREATE INDEX IF NOT EXISTS idx_knowledge_schema_table ON knowledge_schema(table_name);

-- ============== 运维知识表 ==============
CREATE TABLE IF NOT EXISTS knowledge_operation (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    issue_type VARCHAR(50),
    solution TEXT,
    related_module VARCHAR(100),
    severity VARCHAR(20),
    status INT NOT NULL DEFAULT 1,
    view_count BIGINT NOT NULL DEFAULT 0,
    embedding_status INT NOT NULL DEFAULT 0,
    create_by BIGINT,
    update_by BIGINT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_knowledge_operation_tenant ON knowledge_operation(tenant_id);
CREATE INDEX IF NOT EXISTS idx_knowledge_operation_issue_type ON knowledge_operation(issue_type);
CREATE INDEX IF NOT EXISTS idx_knowledge_operation_severity ON knowledge_operation(severity);
