-- AI-Native Data Hub 初始化脚本
-- PostgreSQL 16+

-- ============== 租户表 ==============
CREATE TABLE IF NOT EXISTS sys_tenant (
    id BIGSERIAL PRIMARY KEY,
    tenant_code VARCHAR(50) NOT NULL UNIQUE,
    tenant_name VARCHAR(100) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    expire_time TIMESTAMP,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

-- ============== 用户表 ==============
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    status INT NOT NULL DEFAULT 1,
    user_type INT DEFAULT 0,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0,
    UNIQUE(tenant_id, username)
);

CREATE INDEX IF NOT EXISTS idx_sys_user_tenant ON sys_user(tenant_id);

-- ============== 角色表 ==============
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    role_code VARCHAR(50) NOT NULL,
    role_name VARCHAR(100) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0,
    UNIQUE(tenant_id, role_code)
);

-- ============== 权限表 ==============
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGSERIAL PRIMARY KEY,
    parent_id BIGINT NOT NULL DEFAULT 0,
    permission_code VARCHAR(100) NOT NULL UNIQUE,
    permission_name VARCHAR(100) NOT NULL,
    permission_type INT NOT NULL DEFAULT 1,
    path VARCHAR(200),
    component VARCHAR(200),
    icon VARCHAR(50),
    sort_order INT NOT NULL DEFAULT 0,
    status INT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

-- ============== 用户角色关联表 ==============
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, role_id)
);

-- ============== 角色权限关联表 ==============
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGSERIAL PRIMARY KEY,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(role_id, permission_id)
);

-- ============== 数据源表 ==============
CREATE TABLE IF NOT EXISTS data_source (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    source_name VARCHAR(100) NOT NULL,
    source_type VARCHAR(20) NOT NULL,
    host VARCHAR(200) NOT NULL,
    port INT NOT NULL,
    database_name VARCHAR(100) NOT NULL,
    schema_name VARCHAR(50),
    username VARCHAR(100) NOT NULL,
    password VARCHAR(500) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_data_source_tenant ON data_source(tenant_id);

-- ============== SQL执行历史表 ==============
CREATE TABLE IF NOT EXISTS sql_execution_history (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    datasource_id BIGINT NOT NULL,
    datasource_name VARCHAR(100),
    sql_text TEXT NOT NULL,
    sql_type VARCHAR(20),
    execution_result TEXT,
    cost_time INT,
    affected_rows INT,
    status INT NOT NULL DEFAULT 1,
    error_message TEXT,
    execute_user_id BIGINT,
    execute_user_name VARCHAR(50),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_sql_history_tenant ON sql_execution_history(tenant_id);
CREATE INDEX IF NOT EXISTS idx_sql_history_datasource ON sql_execution_history(datasource_id);
CREATE INDEX IF NOT EXISTS idx_sql_history_time ON sql_execution_history(create_time);

-- ============== 元数据表 ==============
CREATE TABLE IF NOT EXISTS metadata_table (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    datasource_id BIGINT NOT NULL,
    schema_name VARCHAR(50),
    table_name VARCHAR(100) NOT NULL,
    table_comment VARCHAR(500),
    table_type VARCHAR(20),
    engine VARCHAR(50),
    table_rows BIGINT,
    data_length BIGINT,
    index_length BIGINT,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    last_sync_time TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0,
    UNIQUE(tenant_id, datasource_id, schema_name, table_name)
);

CREATE INDEX IF NOT EXISTS idx_meta_table_datasource ON metadata_table(datasource_id);

-- ============== 元数据列信息表 ==============
CREATE TABLE IF NOT EXISTS metadata_column (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    table_id BIGINT NOT NULL,
    column_name VARCHAR(100) NOT NULL,
    ordinal_position INT,
    data_type VARCHAR(50),
    column_type VARCHAR(100),
    column_key VARCHAR(20),
    is_nullable VARCHAR(10),
    column_default VARCHAR(500),
    column_comment VARCHAR(500),
    character_maximum_length INT,
    numeric_precision INT,
    numeric_scale INT,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_meta_column_table ON metadata_column(table_id);

-- ============== AI模型配置表 ==============
CREATE TABLE IF NOT EXISTS ai_model_config (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    provider_name VARCHAR(50) NOT NULL,
    model_name VARCHAR(100) NOT NULL,
    model_type VARCHAR(20) NOT NULL DEFAULT 'llm',
    base_url VARCHAR(500) NOT NULL,
    api_key VARCHAR(500) NOT NULL,
    model_desc VARCHAR(500),
    is_default INT NOT NULL DEFAULT 0,
    status INT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted INT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_ai_model_tenant ON ai_model_config(tenant_id);

-- ============== AI策略配置表 ==============
CREATE TABLE IF NOT EXISTS ai_strategy_config (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    strategy_key VARCHAR(50) NOT NULL,
    strategy_name VARCHAR(100) NOT NULL,
    strategy_value TEXT,
    status INT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(tenant_id, strategy_key)
);

-- ============== AI调用日志表 ==============
CREATE TABLE IF NOT EXISTS ai_call_log (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL DEFAULT 0,
    model_config_id BIGINT,
    model_name VARCHAR(100),
    skill_code VARCHAR(50),
    request_content TEXT,
    response_content TEXT,
    prompt_tokens INT,
    completion_tokens INT,
    total_tokens INT,
    cost_amount DECIMAL(10, 6),
    cost_time INT,
    status INT NOT NULL DEFAULT 1,
    error_message VARCHAR(500),
    user_id BIGINT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_log_tenant ON ai_call_log(tenant_id);
CREATE INDEX IF NOT EXISTS idx_ai_log_time ON ai_call_log(create_time);

-- ============== 初始化数据 ==============

-- 系统租户
INSERT INTO sys_tenant (id, tenant_code, tenant_name, status) VALUES
(1, 'system', '系统租户', 1)
ON CONFLICT (id) DO NOTHING;

-- 系统管理员 (密码: admin123，BCrypt)
INSERT INTO sys_user (id, tenant_id, username, password, nickname, status) VALUES
(1, 1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 1)
ON CONFLICT (id) DO NOTHING;

-- 角色
INSERT INTO sys_role (id, tenant_id, role_code, role_name, status) VALUES
(1, 1, 'admin', '超级管理员', 1),
(2, 1, 'user', '普通用户', 1)
ON CONFLICT (id) DO NOTHING;

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1)
ON CONFLICT DO NOTHING;

-- 权限数据
INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, path, component, icon, sort_order, status) VALUES
(1, 0, 'dashboard', '工作台', 1, 'dashboard', 'dashboard/Dashboard', 'HomeFilled', 1, 1),
(2, 0, 'datasource', '数据源管理', 1, 'datasource', 'datasource/Datasource', 'Database', 2, 1),
(3, 0, 'sql-studio', 'SQL Studio', 1, 'sql-studio', 'sqlstudio/SqlStudio', 'EditPen', 3, 1),
(4, 0, 'metadata', '元数据管理', 1, 'metadata', 'metadata/Metadata', 'Grid', 4, 1),
(5, 0, 'ai-center', 'AI配置中心', 1, 'ai-center', 'aiconfig/AiConfig', 'Cpu', 5, 1),
(6, 0, 'system', '系统管理', 1, 'system', NULL, 'Setting', 99, 1),
(7, 6, 'system:user', '用户管理', 1, 'user', 'system/UserList', 'User', 1, 1),
(8, 6, 'system:role', '角色管理', 1, 'role', 'system/RoleList', 'UserFilled', 2, 1),
(9, 6, 'system:tenant', '租户管理', 1, 'tenant', 'system/TenantList', 'OfficeBuilding', 3, 1)
ON CONFLICT (id) DO NOTHING;

-- 角色权限关联 - 管理员拥有所有权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission
ON CONFLICT DO NOTHING;
