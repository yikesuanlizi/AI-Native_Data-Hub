-- =============================================================================
-- AI-Native 数据中台 - 数据库初始化脚本
-- 数据库: PostgreSQL 15
-- 库名:   datahub
-- 编码:   UTF-8
-- 说明:   多租户架构，所有业务表带 tenant_id 做租户隔离
-- =============================================================================

-- 创建数据库（首次部署时在 psql 中以超级用户执行一次）
-- CREATE DATABASE datahub WITH ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C' TEMPLATE template0;

-- 启用扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";   -- UUID 生成函数
CREATE EXTENSION IF NOT EXISTS pg_trgm;        -- 模糊搜索（trigram 索引）

-- =============================================================================
-- 审计字段约定（所有业务表均包含）：
--   tenant_id    bigint NOT NULL          租户ID（系统级表除外）
--   created_at   timestamp DEFAULT now()  创建时间
--   updated_at   timestamp DEFAULT now()  更新时间
--   created_by   bigint                   创建人ID
--   updated_by   bigint                   更新人ID
--   deleted      smallint DEFAULT 0       逻辑删除：0未删除 1已删除
-- =============================================================================


-- =============================================================================
-- 一、系统层
-- =============================================================================

-- 1. 租户表
CREATE TABLE IF NOT EXISTS sys_tenant (
    id                        bigserial PRIMARY KEY,
    tenant_name               varchar(100) NOT NULL,
    tenant_code               varchar(50)  NOT NULL,
    contact                   varchar(50),
    phone                     varchar(20),
    email                     varchar(100),
    status                    smallint DEFAULT 1,
    expire_at                 timestamp,
    quota_users               int DEFAULT 0,
    quota_datasources         int DEFAULT 0,
    quota_ai_tokens_monthly   bigint DEFAULT 0,
    created_at                timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at                timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by                bigint,
    updated_by                bigint,
    deleted                   smallint DEFAULT 0
);
COMMENT ON TABLE  sys_tenant IS '租户表';
COMMENT ON COLUMN sys_tenant.id IS '租户ID';
COMMENT ON COLUMN sys_tenant.tenant_name IS '租户名称';
COMMENT ON COLUMN sys_tenant.tenant_code IS '租户编码（唯一）';
COMMENT ON COLUMN sys_tenant.contact IS '联系人';
COMMENT ON COLUMN sys_tenant.phone IS '联系电话';
COMMENT ON COLUMN sys_tenant.email IS '联系邮箱';
COMMENT ON COLUMN sys_tenant.status IS '状态：1启用 0禁用';
COMMENT ON COLUMN sys_tenant.expire_at IS '过期时间';
COMMENT ON COLUMN sys_tenant.quota_users IS '用户数量配额';
COMMENT ON COLUMN sys_tenant.quota_datasources IS '数据源数量配额';
COMMENT ON COLUMN sys_tenant.quota_ai_tokens_monthly IS '每月AI Token配额';
COMMENT ON COLUMN sys_tenant.created_at IS '创建时间';
COMMENT ON COLUMN sys_tenant.updated_at IS '更新时间';
COMMENT ON COLUMN sys_tenant.created_by IS '创建人ID';
COMMENT ON COLUMN sys_tenant.updated_by IS '更新人ID';
COMMENT ON COLUMN sys_tenant.deleted IS '逻辑删除：0未删除 1已删除';

CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_tenant_code ON sys_tenant(tenant_code) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_sys_tenant_status ON sys_tenant(status) WHERE deleted = 0;


-- 2. 租户配额使用情况
CREATE TABLE IF NOT EXISTS sys_tenant_quota (
    id                                bigserial PRIMARY KEY,
    tenant_id                         bigint NOT NULL,
    used_users                        int DEFAULT 0,
    used_datasources                  int DEFAULT 0,
    used_ai_tokens_current_month      bigint DEFAULT 0,
    stat_month                        varchar(7),
    created_at                        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at                        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by                        bigint,
    updated_by                        bigint,
    deleted                           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_tenant_quota IS '租户配额使用情况表';
COMMENT ON COLUMN sys_tenant_quota.tenant_id IS '租户ID';
COMMENT ON COLUMN sys_tenant_quota.used_users IS '已使用用户数';
COMMENT ON COLUMN sys_tenant_quota.used_datasources IS '已使用数据源数';
COMMENT ON COLUMN sys_tenant_quota.used_ai_tokens_current_month IS '当月已使用AI Token数';
COMMENT ON COLUMN sys_tenant_quota.stat_month IS '统计月份（yyyy-MM）';

CREATE INDEX IF NOT EXISTS idx_sys_tenant_quota_tenant ON sys_tenant_quota(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_tenant_quota_month ON sys_tenant_quota(tenant_id, stat_month) WHERE deleted = 0;


-- 3. 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    username          varchar(50)  NOT NULL,
    password          varchar(100) NOT NULL,
    real_name         varchar(50),
    email             varchar(100),
    phone             varchar(20),
    avatar            varchar(255),
    status            smallint DEFAULT 1,
    last_login_at     timestamp,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_user IS '用户表';
COMMENT ON COLUMN sys_user.tenant_id IS '租户ID';
COMMENT ON COLUMN sys_user.username IS '用户名';
COMMENT ON COLUMN sys_user.password IS '密码（BCrypt加密）';
COMMENT ON COLUMN sys_user.real_name IS '真实姓名';
COMMENT ON COLUMN sys_user.email IS '邮箱';
COMMENT ON COLUMN sys_user.phone IS '手机号';
COMMENT ON COLUMN sys_user.avatar IS '头像URL';
COMMENT ON COLUMN sys_user.status IS '状态：1启用 0禁用';
COMMENT ON COLUMN sys_user.last_login_at IS '最后登录时间';

CREATE INDEX IF NOT EXISTS idx_sys_user_tenant ON sys_user(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_user_tenant_username ON sys_user(tenant_id, username) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_sys_user_email ON sys_user(email) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_sys_user_phone ON sys_user(phone) WHERE deleted = 0;


-- 4. 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    role_code         varchar(50)  NOT NULL,
    role_name         varchar(50)  NOT NULL,
    data_scope        smallint DEFAULT 1,
    status            smallint DEFAULT 1,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_role IS '角色表';
COMMENT ON COLUMN sys_role.tenant_id IS '租户ID';
COMMENT ON COLUMN sys_role.role_code IS '角色编码';
COMMENT ON COLUMN sys_role.role_name IS '角色名称';
COMMENT ON COLUMN sys_role.data_scope IS '数据范围：1全部 2本部门 3本部门及以下 4仅本人';
COMMENT ON COLUMN sys_role.status IS '状态：1启用 0禁用';

CREATE INDEX IF NOT EXISTS idx_sys_role_tenant ON sys_role(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_role_tenant_code ON sys_role(tenant_id, role_code) WHERE deleted = 0;


-- 5. 权限表（系统级，跨租户共享）
CREATE TABLE IF NOT EXISTS sys_permission (
    id                bigserial PRIMARY KEY,
    parent_id         bigint DEFAULT 0,
    perm_code         varchar(100) NOT NULL,
    perm_name         varchar(100) NOT NULL,
    type              varchar(20)  NOT NULL,
    path              varchar(255),
    icon              varchar(100),
    sort              int DEFAULT 0,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_permission IS '权限表（系统级，跨租户共享）';
COMMENT ON COLUMN sys_permission.parent_id IS '父权限ID（0为根节点）';
COMMENT ON COLUMN sys_permission.perm_code IS '权限编码';
COMMENT ON COLUMN sys_permission.perm_name IS '权限名称';
COMMENT ON COLUMN sys_permission.type IS '类型：menu菜单 button按钮 api接口';
COMMENT ON COLUMN sys_permission.path IS '路由路径';
COMMENT ON COLUMN sys_permission.icon IS '图标';
COMMENT ON COLUMN sys_permission.sort IS '排序号';

CREATE INDEX IF NOT EXISTS idx_sys_permission_parent ON sys_permission(parent_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_permission_code ON sys_permission(perm_code) WHERE deleted = 0;


-- 6. 用户-角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    user_id           bigint NOT NULL,
    role_id           bigint NOT NULL,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_user_role IS '用户-角色关联表';
COMMENT ON COLUMN sys_user_role.tenant_id IS '租户ID';
COMMENT ON COLUMN sys_user_role.user_id IS '用户ID';
COMMENT ON COLUMN sys_user_role.role_id IS '角色ID';

CREATE INDEX IF NOT EXISTS idx_sys_user_role_tenant ON sys_user_role(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sys_user_role_user ON sys_user_role(user_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sys_user_role_role ON sys_user_role(role_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_user_role ON sys_user_role(tenant_id, user_id, role_id) WHERE deleted = 0;


-- 7. 角色-权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    role_id           bigint NOT NULL,
    permission_id     bigint NOT NULL,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_role_permission IS '角色-权限关联表';
COMMENT ON COLUMN sys_role_permission.tenant_id IS '租户ID';
COMMENT ON COLUMN sys_role_permission.role_id IS '角色ID';
COMMENT ON COLUMN sys_role_permission.permission_id IS '权限ID';

CREATE INDEX IF NOT EXISTS idx_sys_role_permission_tenant ON sys_role_permission(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sys_role_permission_role ON sys_role_permission(role_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sys_role_permission_perm ON sys_role_permission(permission_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_role_permission ON sys_role_permission(tenant_id, role_id, permission_id) WHERE deleted = 0;


-- 8. 字典表（系统级，跨租户共享）
CREATE TABLE IF NOT EXISTS sys_dict (
    id                bigserial PRIMARY KEY,
    dict_code         varchar(50) NOT NULL,
    dict_name         varchar(100) NOT NULL,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_dict IS '字典表（系统级）';
COMMENT ON COLUMN sys_dict.dict_code IS '字典编码';
COMMENT ON COLUMN sys_dict.dict_name IS '字典名称';

CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_dict_code ON sys_dict(dict_code) WHERE deleted = 0;


-- 9. 字典项表（系统级）
CREATE TABLE IF NOT EXISTS sys_dict_item (
    id                bigserial PRIMARY KEY,
    dict_id           bigint NOT NULL,
    item_value        varchar(100) NOT NULL,
    item_label        varchar(200) NOT NULL,
    sort              int DEFAULT 0,
    status            smallint DEFAULT 1,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_dict_item IS '字典项表（系统级）';
COMMENT ON COLUMN sys_dict_item.dict_id IS '字典ID';
COMMENT ON COLUMN sys_dict_item.item_value IS '字典项值';
COMMENT ON COLUMN sys_dict_item.item_label IS '字典项标签';
COMMENT ON COLUMN sys_dict_item.sort IS '排序号';
COMMENT ON COLUMN sys_dict_item.status IS '状态：1启用 0禁用';

CREATE INDEX IF NOT EXISTS idx_sys_dict_item_dict ON sys_dict_item(dict_id, deleted);


-- 10. 系统配置表（租户级）
CREATE TABLE IF NOT EXISTS sys_config (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    config_key        varchar(100) NOT NULL,
    config_value      text,
    config_type       varchar(20) DEFAULT 'string',
    remark            varchar(255),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_config IS '系统配置表（租户级）';
COMMENT ON COLUMN sys_config.tenant_id IS '租户ID';
COMMENT ON COLUMN sys_config.config_key IS '配置键';
COMMENT ON COLUMN sys_config.config_value IS '配置值';
COMMENT ON COLUMN sys_config.config_type IS '配置类型：string/number/boolean/json';
COMMENT ON COLUMN sys_config.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_sys_config_tenant ON sys_config(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_config_tenant_key ON sys_config(tenant_id, config_key) WHERE deleted = 0;


-- 11. 登录日志表
CREATE TABLE IF NOT EXISTS sys_login_log (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    user_id           bigint,
    username          varchar(50),
    login_ip          varchar(50),
    login_location    varchar(100),
    browser           varchar(100),
    os                varchar(100),
    status            smallint DEFAULT 1,
    msg               varchar(255),
    login_at          timestamp DEFAULT CURRENT_TIMESTAMP,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_login_log IS '登录日志表';
COMMENT ON COLUMN sys_login_log.tenant_id IS '租户ID';
COMMENT ON COLUMN sys_login_log.user_id IS '用户ID';
COMMENT ON COLUMN sys_login_log.username IS '用户名';
COMMENT ON COLUMN sys_login_log.login_ip IS '登录IP';
COMMENT ON COLUMN sys_login_log.login_location IS '登录地点';
COMMENT ON COLUMN sys_login_log.browser IS '浏览器';
COMMENT ON COLUMN sys_login_log.os IS '操作系统';
COMMENT ON COLUMN sys_login_log.status IS '状态：1成功 0失败';
COMMENT ON COLUMN sys_login_log.msg IS '提示消息';
COMMENT ON COLUMN sys_login_log.login_at IS '登录时间';

CREATE INDEX IF NOT EXISTS idx_sys_login_log_tenant ON sys_login_log(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sys_login_log_user ON sys_login_log(user_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sys_login_log_login_at ON sys_login_log(login_at);


-- 12. 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    user_id           bigint,
    module            varchar(50),
    business_type     varchar(50),
    method            varchar(200),
    request_url       varchar(500),
    request_method    varchar(10),
    request_param     text,
    response_result   text,
    status            smallint DEFAULT 1,
    error_msg         text,
    cost_ms           int,
    oper_time         timestamp DEFAULT CURRENT_TIMESTAMP,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sys_operation_log IS '操作日志表';
COMMENT ON COLUMN sys_operation_log.tenant_id IS '租户ID';
COMMENT ON COLUMN sys_operation_log.user_id IS '用户ID';
COMMENT ON COLUMN sys_operation_log.module IS '模块名称';
COMMENT ON COLUMN sys_operation_log.business_type IS '业务类型';
COMMENT ON COLUMN sys_operation_log.method IS '方法名称';
COMMENT ON COLUMN sys_operation_log.request_url IS '请求URL';
COMMENT ON COLUMN sys_operation_log.request_method IS '请求方式：GET/POST/PUT/DELETE';
COMMENT ON COLUMN sys_operation_log.request_param IS '请求参数';
COMMENT ON COLUMN sys_operation_log.response_result IS '返回结果';
COMMENT ON COLUMN sys_operation_log.status IS '状态：1成功 0失败';
COMMENT ON COLUMN sys_operation_log.error_msg IS '错误消息';
COMMENT ON COLUMN sys_operation_log.cost_ms IS '耗时（毫秒）';
COMMENT ON COLUMN sys_operation_log.oper_time IS '操作时间';

CREATE INDEX IF NOT EXISTS idx_sys_operation_log_tenant ON sys_operation_log(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sys_operation_log_user ON sys_operation_log(user_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sys_operation_log_oper_time ON sys_operation_log(oper_time);


-- =============================================================================
-- 二、数据源 / 元数据
-- =============================================================================

-- 13. 数据源配置表
CREATE TABLE IF NOT EXISTS datasource_config (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    datasource_name   varchar(100) NOT NULL,
    db_type           varchar(20)  NOT NULL,
    host              varchar(100),
    port              int,
    username          varchar(100),
    password          text,
    database_name     varchar(100),
    schema_name       varchar(100),
    jdbc_params       jsonb,
    status            smallint DEFAULT 1,
    last_sync_at      timestamp,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  datasource_config IS '数据源配置表';
COMMENT ON COLUMN datasource_config.tenant_id IS '租户ID';
COMMENT ON COLUMN datasource_config.datasource_name IS '数据源名称';
COMMENT ON COLUMN datasource_config.db_type IS '数据库类型：mysql/postgresql/clickhouse/oracle/sqlserver';
COMMENT ON COLUMN datasource_config.host IS '主机地址';
COMMENT ON COLUMN datasource_config.port IS '端口';
COMMENT ON COLUMN datasource_config.username IS '用户名';
COMMENT ON COLUMN datasource_config.password IS '密码（AES加密存储）';
COMMENT ON COLUMN datasource_config.database_name IS '数据库名';
COMMENT ON COLUMN datasource_config.schema_name IS 'Schema名';
COMMENT ON COLUMN datasource_config.jdbc_params IS 'JDBC扩展参数（JSON）';
COMMENT ON COLUMN datasource_config.status IS '状态：1启用 0禁用';
COMMENT ON COLUMN datasource_config.last_sync_at IS '最后同步时间';

CREATE INDEX IF NOT EXISTS idx_datasource_config_tenant ON datasource_config(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_datasource_config_tenant_name ON datasource_config(tenant_id, datasource_name) WHERE deleted = 0;


-- 14. 元数据库表
CREATE TABLE IF NOT EXISTS meta_database (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    datasource_id     bigint NOT NULL,
    db_name           varchar(100) NOT NULL,
    schema_name       varchar(100),
    catalog           varchar(100),
    comment           varchar(500),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  meta_database IS '元数据-数据库表';
COMMENT ON COLUMN meta_database.tenant_id IS '租户ID';
COMMENT ON COLUMN meta_database.datasource_id IS '数据源ID';
COMMENT ON COLUMN meta_database.db_name IS '数据库名';
COMMENT ON COLUMN meta_database.schema_name IS 'Schema名';
COMMENT ON COLUMN meta_database.catalog IS 'Catalog';
COMMENT ON COLUMN meta_database.comment IS '数据库注释';

CREATE INDEX IF NOT EXISTS idx_meta_database_tenant ON meta_database(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_meta_database_datasource ON meta_database(datasource_id, deleted);


-- 15. 元数据表
CREATE TABLE IF NOT EXISTS meta_table (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    datasource_id     bigint NOT NULL,
    db_id             bigint NOT NULL,
    table_name        varchar(200) NOT NULL,
    table_type        varchar(20),
    comment           varchar(500),
    row_count         bigint,
    data_size         bigint,
    last_sync_at      timestamp,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  meta_table IS '元数据-表';
COMMENT ON COLUMN meta_table.tenant_id IS '租户ID';
COMMENT ON COLUMN meta_table.datasource_id IS '数据源ID';
COMMENT ON COLUMN meta_table.db_id IS '数据库ID';
COMMENT ON COLUMN meta_table.table_name IS '表名';
COMMENT ON COLUMN meta_table.table_type IS '表类型：TABLE/VIEW/MATERIALIZED_VIEW';
COMMENT ON COLUMN meta_table.comment IS '表注释';
COMMENT ON COLUMN meta_table.row_count IS '行数';
COMMENT ON COLUMN meta_table.data_size IS '数据大小（字节）';
COMMENT ON COLUMN meta_table.last_sync_at IS '最后同步时间';

CREATE INDEX IF NOT EXISTS idx_meta_table_tenant ON meta_table(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_meta_table_datasource ON meta_table(datasource_id, deleted);
CREATE INDEX IF NOT EXISTS idx_meta_table_db ON meta_table(db_id, deleted);
CREATE INDEX IF NOT EXISTS idx_meta_table_name_trgm ON meta_table USING gin (table_name gin_trgm_ops);


-- 16. 元数据字段表
CREATE TABLE IF NOT EXISTS meta_field (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    table_id          bigint NOT NULL,
    field_name        varchar(100) NOT NULL,
    field_type        varchar(50),
    field_length      int,
    field_precision   int,
    is_nullable       smallint DEFAULT 1,
    is_primary_key    smallint DEFAULT 0,
    default_value     varchar(255),
    comment           varchar(500),
    ai_description    text,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  meta_field IS '元数据-字段表';
COMMENT ON COLUMN meta_field.tenant_id IS '租户ID';
COMMENT ON COLUMN meta_field.table_id IS '表ID';
COMMENT ON COLUMN meta_field.field_name IS '字段名';
COMMENT ON COLUMN meta_field.field_type IS '字段类型';
COMMENT ON COLUMN meta_field.field_length IS '字段长度';
COMMENT ON COLUMN meta_field.field_precision IS '字段精度';
COMMENT ON COLUMN meta_field.is_nullable IS '是否允许为空：1是 0否';
COMMENT ON COLUMN meta_field.is_primary_key IS '是否主键：1是 0否';
COMMENT ON COLUMN meta_field.default_value IS '默认值';
COMMENT ON COLUMN meta_field.comment IS '字段注释';
COMMENT ON COLUMN meta_field.ai_description IS 'AI生成的字段说明';

CREATE INDEX IF NOT EXISTS idx_meta_field_tenant ON meta_field(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_meta_field_table ON meta_field(table_id, deleted);


-- 17. 元数据血缘表
CREATE TABLE IF NOT EXISTS meta_lineage (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    source_type       varchar(20) NOT NULL,
    source_id         bigint NOT NULL,
    target_type       varchar(20) NOT NULL,
    target_id         bigint NOT NULL,
    relation_type     varchar(20),
    sql_text          text,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  meta_lineage IS '元数据-血缘关系表';
COMMENT ON COLUMN meta_lineage.tenant_id IS '租户ID';
COMMENT ON COLUMN meta_lineage.source_type IS '源类型：table/field';
COMMENT ON COLUMN meta_lineage.source_id IS '源ID';
COMMENT ON COLUMN meta_lineage.target_type IS '目标类型：table/field';
COMMENT ON COLUMN meta_lineage.target_id IS '目标ID';
COMMENT ON COLUMN meta_lineage.relation_type IS '关系类型：derive/transform/copy';
COMMENT ON COLUMN meta_lineage.sql_text IS '生成血缘的SQL文本';

CREATE INDEX IF NOT EXISTS idx_meta_lineage_tenant ON meta_lineage(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_meta_lineage_source ON meta_lineage(source_type, source_id, deleted);
CREATE INDEX IF NOT EXISTS idx_meta_lineage_target ON meta_lineage(target_type, target_id, deleted);


-- =============================================================================
-- 三、SQL 工作台
-- =============================================================================

-- 18. SQL执行历史表
CREATE TABLE IF NOT EXISTS sql_history (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    user_id           bigint NOT NULL,
    datasource_id     bigint NOT NULL,
    db_name           varchar(100),
    sql_text          text NOT NULL,
    sql_type          varchar(20),
    status            smallint DEFAULT 1,
    cost_ms           int,
    affect_rows       int,
    error_msg         text,
    executed_at       timestamp DEFAULT CURRENT_TIMESTAMP,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sql_history IS 'SQL执行历史表';
COMMENT ON COLUMN sql_history.tenant_id IS '租户ID';
COMMENT ON COLUMN sql_history.user_id IS '用户ID';
COMMENT ON COLUMN sql_history.datasource_id IS '数据源ID';
COMMENT ON COLUMN sql_history.db_name IS '数据库名';
COMMENT ON COLUMN sql_history.sql_text IS 'SQL文本';
COMMENT ON COLUMN sql_history.sql_type IS 'SQL类型：SELECT/INSERT/UPDATE/DELETE/DDL';
COMMENT ON COLUMN sql_history.status IS '状态：1成功 0失败';
COMMENT ON COLUMN sql_history.cost_ms IS '耗时（毫秒）';
COMMENT ON COLUMN sql_history.affect_rows IS '影响行数';
COMMENT ON COLUMN sql_history.error_msg IS '错误信息';
COMMENT ON COLUMN sql_history.executed_at IS '执行时间';

CREATE INDEX IF NOT EXISTS idx_sql_history_tenant ON sql_history(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sql_history_user ON sql_history(user_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sql_history_datasource ON sql_history(datasource_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sql_history_executed_at ON sql_history(executed_at);


-- 19. SQL快照表
CREATE TABLE IF NOT EXISTS sql_snapshot (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    user_id           bigint NOT NULL,
    name              varchar(100) NOT NULL,
    sql_text          text NOT NULL,
    description       varchar(500),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  sql_snapshot IS 'SQL快照（收藏）表';
COMMENT ON COLUMN sql_snapshot.tenant_id IS '租户ID';
COMMENT ON COLUMN sql_snapshot.user_id IS '用户ID';
COMMENT ON COLUMN sql_snapshot.name IS '快照名称';
COMMENT ON COLUMN sql_snapshot.sql_text IS 'SQL文本';
COMMENT ON COLUMN sql_snapshot.description IS '描述';

CREATE INDEX IF NOT EXISTS idx_sql_snapshot_tenant ON sql_snapshot(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_sql_snapshot_user ON sql_snapshot(user_id, deleted);


-- =============================================================================
-- 四、ETL / Workflow
-- =============================================================================

-- 20. ETL流水线表
CREATE TABLE IF NOT EXISTS etl_pipeline (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    name              varchar(100) NOT NULL,
    description       varchar(500),
    status            smallint DEFAULT 1,
    version           int DEFAULT 1,
    cron              varchar(50),
    owner_id          bigint,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  etl_pipeline IS 'ETL流水线表';
COMMENT ON COLUMN etl_pipeline.tenant_id IS '租户ID';
COMMENT ON COLUMN etl_pipeline.name IS '流水线名称';
COMMENT ON COLUMN etl_pipeline.description IS '描述';
COMMENT ON COLUMN etl_pipeline.status IS '状态：1启用 0禁用';
COMMENT ON COLUMN etl_pipeline.version IS '版本号';
COMMENT ON COLUMN etl_pipeline.cron IS 'Cron表达式';
COMMENT ON COLUMN etl_pipeline.owner_id IS '负责人ID';

CREATE INDEX IF NOT EXISTS idx_etl_pipeline_tenant ON etl_pipeline(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_etl_pipeline_owner ON etl_pipeline(owner_id, deleted);


-- 21. ETL节点表
CREATE TABLE IF NOT EXISTS etl_node (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    pipeline_id       bigint NOT NULL,
    node_code         varchar(50)  NOT NULL,
    node_name         varchar(100) NOT NULL,
    node_type         varchar(20)  NOT NULL,
    config            jsonb,
    position_x        int DEFAULT 0,
    position_y        int DEFAULT 0,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  etl_node IS 'ETL节点表';
COMMENT ON COLUMN etl_node.tenant_id IS '租户ID';
COMMENT ON COLUMN etl_node.pipeline_id IS '流水线ID';
COMMENT ON COLUMN etl_node.node_code IS '节点编码';
COMMENT ON COLUMN etl_node.node_name IS '节点名称';
COMMENT ON COLUMN etl_node.node_type IS '节点类型：extract/transform/load/sql/filter/join';
COMMENT ON COLUMN etl_node.config IS '节点配置（JSON）';
COMMENT ON COLUMN etl_node.position_x IS 'X坐标';
COMMENT ON COLUMN etl_node.position_y IS 'Y坐标';

CREATE INDEX IF NOT EXISTS idx_etl_node_tenant ON etl_node(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_etl_node_pipeline ON etl_node(pipeline_id, deleted);


-- 22. ETL边表
CREATE TABLE IF NOT EXISTS etl_edge (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    pipeline_id       bigint NOT NULL,
    source_node_id    bigint NOT NULL,
    target_node_id    bigint NOT NULL,
    condition         varchar(500),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  etl_edge IS 'ETL边（节点连线）表';
COMMENT ON COLUMN etl_edge.tenant_id IS '租户ID';
COMMENT ON COLUMN etl_edge.pipeline_id IS '流水线ID';
COMMENT ON COLUMN etl_edge.source_node_id IS '源节点ID';
COMMENT ON COLUMN etl_edge.target_node_id IS '目标节点ID';
COMMENT ON COLUMN etl_edge.condition IS '流转条件';

CREATE INDEX IF NOT EXISTS idx_etl_edge_tenant ON etl_edge(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_etl_edge_pipeline ON etl_edge(pipeline_id, deleted);


-- 23. ETL任务执行表
CREATE TABLE IF NOT EXISTS etl_task (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    pipeline_id       bigint NOT NULL,
    status            varchar(20),
    start_at          timestamp,
    end_at            timestamp,
    cost_ms           int,
    error_msg         text,
    trigger_type      varchar(20),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  etl_task IS 'ETL任务执行表';
COMMENT ON COLUMN etl_task.tenant_id IS '租户ID';
COMMENT ON COLUMN etl_task.pipeline_id IS '流水线ID';
COMMENT ON COLUMN etl_task.status IS '状态：pending/running/success/failed';
COMMENT ON COLUMN etl_task.start_at IS '开始时间';
COMMENT ON COLUMN etl_task.end_at IS '结束时间';
COMMENT ON COLUMN etl_task.cost_ms IS '耗时（毫秒）';
COMMENT ON COLUMN etl_task.error_msg IS '错误信息';
COMMENT ON COLUMN etl_task.trigger_type IS '触发类型：manual/cron/api';

CREATE INDEX IF NOT EXISTS idx_etl_task_tenant ON etl_task(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_etl_task_pipeline ON etl_task(pipeline_id, deleted);
CREATE INDEX IF NOT EXISTS idx_etl_task_status ON etl_task(status, deleted);


-- 24. 工作流定义表
CREATE TABLE IF NOT EXISTS wf_definition (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    name              varchar(100) NOT NULL,
    description       varchar(500),
    dag_json          jsonb,
    cron              varchar(50),
    status            smallint DEFAULT 1,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  wf_definition IS '工作流定义表';
COMMENT ON COLUMN wf_definition.tenant_id IS '租户ID';
COMMENT ON COLUMN wf_definition.name IS '工作流名称';
COMMENT ON COLUMN wf_definition.description IS '描述';
COMMENT ON COLUMN wf_definition.dag_json IS 'DAG定义（JSON）';
COMMENT ON COLUMN wf_definition.cron IS 'Cron表达式';
COMMENT ON COLUMN wf_definition.status IS '状态：1启用 0禁用';

CREATE INDEX IF NOT EXISTS idx_wf_definition_tenant ON wf_definition(tenant_id, deleted);


-- 25. 工作流实例表
CREATE TABLE IF NOT EXISTS wf_instance (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    definition_id     bigint NOT NULL,
    status            varchar(20),
    start_at          timestamp,
    end_at            timestamp,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  wf_instance IS '工作流实例表';
COMMENT ON COLUMN wf_instance.tenant_id IS '租户ID';
COMMENT ON COLUMN wf_instance.definition_id IS '工作流定义ID';
COMMENT ON COLUMN wf_instance.status IS '状态：pending/running/success/failed';
COMMENT ON COLUMN wf_instance.start_at IS '开始时间';
COMMENT ON COLUMN wf_instance.end_at IS '结束时间';

CREATE INDEX IF NOT EXISTS idx_wf_instance_tenant ON wf_instance(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_wf_instance_definition ON wf_instance(definition_id, deleted);


-- =============================================================================
-- 五、数仓 / 目录
-- =============================================================================

-- 26. 数仓模型表
CREATE TABLE IF NOT EXISTS wh_model (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    model_code        varchar(50)  NOT NULL,
    model_name        varchar(100) NOT NULL,
    layer             varchar(20),
    theme             varchar(50),
    description       varchar(500),
    status            smallint DEFAULT 1,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  wh_model IS '数仓模型表';
COMMENT ON COLUMN wh_model.tenant_id IS '租户ID';
COMMENT ON COLUMN wh_model.model_code IS '模型编码';
COMMENT ON COLUMN wh_model.model_name IS '模型名称';
COMMENT ON COLUMN wh_model.layer IS '数仓分层：ODS/DWD/DWS/ADS';
COMMENT ON COLUMN wh_model.theme IS '主题域';
COMMENT ON COLUMN wh_model.description IS '描述';
COMMENT ON COLUMN wh_model.status IS '状态：1启用 0禁用';

CREATE INDEX IF NOT EXISTS idx_wh_model_tenant ON wh_model(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_wh_model_tenant_code ON wh_model(tenant_id, model_code) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_wh_model_layer ON wh_model(layer, deleted);


-- 27. 数仓表
CREATE TABLE IF NOT EXISTS wh_table (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    model_id          bigint NOT NULL,
    datasource_id     bigint,
    table_name        varchar(200) NOT NULL,
    ddl_sql           text,
    sync_status       smallint DEFAULT 0,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  wh_table IS '数仓表';
COMMENT ON COLUMN wh_table.tenant_id IS '租户ID';
COMMENT ON COLUMN wh_table.model_id IS '模型ID';
COMMENT ON COLUMN wh_table.datasource_id IS '数据源ID';
COMMENT ON COLUMN wh_table.table_name IS '表名';
COMMENT ON COLUMN wh_table.ddl_sql IS '建表DDL语句';
COMMENT ON COLUMN wh_table.sync_status IS '同步状态：0未同步 1已同步 2同步中 3失败';

CREATE INDEX IF NOT EXISTS idx_wh_table_tenant ON wh_table(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_wh_table_model ON wh_table(model_id, deleted);


-- 28. 资产目录分类表
CREATE TABLE IF NOT EXISTS catalog_category (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    parent_id         bigint DEFAULT 0,
    category_code     varchar(50)  NOT NULL,
    category_name     varchar(100) NOT NULL,
    sort              int DEFAULT 0,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  catalog_category IS '资产目录分类表';
COMMENT ON COLUMN catalog_category.tenant_id IS '租户ID';
COMMENT ON COLUMN catalog_category.parent_id IS '父分类ID（0为根节点）';
COMMENT ON COLUMN catalog_category.category_code IS '分类编码';
COMMENT ON COLUMN catalog_category.category_name IS '分类名称';
COMMENT ON COLUMN catalog_category.sort IS '排序号';

CREATE INDEX IF NOT EXISTS idx_catalog_category_tenant ON catalog_category(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_catalog_category_parent ON catalog_category(tenant_id, parent_id, deleted);


-- 29. 资产目录资产表
CREATE TABLE IF NOT EXISTS catalog_asset (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    category_id       bigint,
    asset_type        varchar(20)  NOT NULL,
    asset_id          bigint NOT NULL,
    asset_name        varchar(200) NOT NULL,
    description       varchar(500),
    owner_id          bigint,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  catalog_asset IS '资产目录资产表';
COMMENT ON COLUMN catalog_asset.tenant_id IS '租户ID';
COMMENT ON COLUMN catalog_asset.category_id IS '分类ID';
COMMENT ON COLUMN catalog_asset.asset_type IS '资产类型：table/model/api/file';
COMMENT ON COLUMN catalog_asset.asset_id IS '资产ID（关联对应业务表）';
COMMENT ON COLUMN catalog_asset.asset_name IS '资产名称';
COMMENT ON COLUMN catalog_asset.description IS '描述';
COMMENT ON COLUMN catalog_asset.owner_id IS '负责人ID';

CREATE INDEX IF NOT EXISTS idx_catalog_asset_tenant ON catalog_asset(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_category ON catalog_asset(category_id, deleted);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_type ON catalog_asset(asset_type, asset_id, deleted);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_name_trgm ON catalog_asset USING gin (asset_name gin_trgm_ops);


-- 30. 资产标签表
CREATE TABLE IF NOT EXISTS catalog_tag (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    tag_name          varchar(50) NOT NULL,
    tag_color         varchar(20),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  catalog_tag IS '资产标签表';
COMMENT ON COLUMN catalog_tag.tenant_id IS '租户ID';
COMMENT ON COLUMN catalog_tag.tag_name IS '标签名称';
COMMENT ON COLUMN catalog_tag.tag_color IS '标签颜色';

CREATE INDEX IF NOT EXISTS idx_catalog_tag_tenant ON catalog_tag(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_catalog_tag_tenant_name ON catalog_tag(tenant_id, tag_name) WHERE deleted = 0;


-- 31. 资产-标签关联表
CREATE TABLE IF NOT EXISTS catalog_asset_tag (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    asset_id          bigint NOT NULL,
    tag_id            bigint NOT NULL,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  catalog_asset_tag IS '资产-标签关联表';
COMMENT ON COLUMN catalog_asset_tag.tenant_id IS '租户ID';
COMMENT ON COLUMN catalog_asset_tag.asset_id IS '资产ID';
COMMENT ON COLUMN catalog_asset_tag.tag_id IS '标签ID';

CREATE INDEX IF NOT EXISTS idx_catalog_asset_tag_tenant ON catalog_asset_tag(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_tag_asset ON catalog_asset_tag(asset_id, deleted);
CREATE INDEX IF NOT EXISTS idx_catalog_asset_tag_tag ON catalog_asset_tag(tag_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_catalog_asset_tag ON catalog_asset_tag(tenant_id, asset_id, tag_id) WHERE deleted = 0;


-- =============================================================================
-- 六、数据质量
-- =============================================================================

-- 32. 质量规则表
CREATE TABLE IF NOT EXISTS quality_rule (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    rule_name         varchar(100) NOT NULL,
    rule_type         varchar(20)  NOT NULL,
    target_type       varchar(20),
    target_id         bigint,
    rule_config       jsonb,
    severity          varchar(20) DEFAULT 'warning',
    enabled           smallint DEFAULT 1,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  quality_rule IS '数据质量规则表';
COMMENT ON COLUMN quality_rule.tenant_id IS '租户ID';
COMMENT ON COLUMN quality_rule.rule_name IS '规则名称';
COMMENT ON COLUMN quality_rule.rule_type IS '规则类型：not_null/unique/length/range/regex/custom';
COMMENT ON COLUMN quality_rule.target_type IS '目标类型：table/field';
COMMENT ON COLUMN quality_rule.target_id IS '目标ID';
COMMENT ON COLUMN quality_rule.rule_config IS '规则配置（JSON）';
COMMENT ON COLUMN quality_rule.severity IS '严重级别：info/warning/error/critical';
COMMENT ON COLUMN quality_rule.enabled IS '是否启用：1是 0否';

CREATE INDEX IF NOT EXISTS idx_quality_rule_tenant ON quality_rule(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_quality_rule_target ON quality_rule(target_type, target_id, deleted);


-- 33. 质量任务表
CREATE TABLE IF NOT EXISTS quality_task (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    rule_id           bigint NOT NULL,
    status            varchar(20),
    start_at          timestamp,
    end_at            timestamp,
    cost_ms           int,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  quality_task IS '数据质量任务表';
COMMENT ON COLUMN quality_task.tenant_id IS '租户ID';
COMMENT ON COLUMN quality_task.rule_id IS '规则ID';
COMMENT ON COLUMN quality_task.status IS '状态：pending/running/success/failed';
COMMENT ON COLUMN quality_task.start_at IS '开始时间';
COMMENT ON COLUMN quality_task.end_at IS '结束时间';
COMMENT ON COLUMN quality_task.cost_ms IS '耗时（毫秒）';

CREATE INDEX IF NOT EXISTS idx_quality_task_tenant ON quality_task(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_quality_task_rule ON quality_task(rule_id, deleted);


-- 34. 质量报告表
CREATE TABLE IF NOT EXISTS quality_report (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    task_id           bigint NOT NULL,
    total_count       bigint DEFAULT 0,
    error_count       bigint DEFAULT 0,
    error_rate        numeric(5,4) DEFAULT 0,
    error_sample      jsonb,
    report_at         timestamp DEFAULT CURRENT_TIMESTAMP,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  quality_report IS '数据质量报告表';
COMMENT ON COLUMN quality_report.tenant_id IS '租户ID';
COMMENT ON COLUMN quality_report.task_id IS '任务ID';
COMMENT ON COLUMN quality_report.total_count IS '总记录数';
COMMENT ON COLUMN quality_report.error_count IS '错误记录数';
COMMENT ON COLUMN quality_report.error_rate IS '错误率（0~1）';
COMMENT ON COLUMN quality_report.error_sample IS '错误样本（JSON）';
COMMENT ON COLUMN quality_report.report_at IS '报告时间';

CREATE INDEX IF NOT EXISTS idx_quality_report_tenant ON quality_report(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_quality_report_task ON quality_report(task_id, deleted);


-- =============================================================================
-- 七、BI
-- =============================================================================

-- 35. BI数据集表
CREATE TABLE IF NOT EXISTS bi_dataset (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    name              varchar(100) NOT NULL,
    datasource_id     bigint NOT NULL,
    sql_text          text NOT NULL,
    fields_json       jsonb,
    description       varchar(500),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  bi_dataset IS 'BI数据集表';
COMMENT ON COLUMN bi_dataset.tenant_id IS '租户ID';
COMMENT ON COLUMN bi_dataset.name IS '数据集名称';
COMMENT ON COLUMN bi_dataset.datasource_id IS '数据源ID';
COMMENT ON COLUMN bi_dataset.sql_text IS 'SQL文本';
COMMENT ON COLUMN bi_dataset.fields_json IS '字段定义（JSON）';
COMMENT ON COLUMN bi_dataset.description IS '描述';

CREATE INDEX IF NOT EXISTS idx_bi_dataset_tenant ON bi_dataset(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_bi_dataset_datasource ON bi_dataset(datasource_id, deleted);


-- 36. BI图表表
CREATE TABLE IF NOT EXISTS bi_chart (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    dataset_id        bigint NOT NULL,
    name              varchar(100) NOT NULL,
    chart_type        varchar(20),
    config_json       jsonb,
    description       varchar(500),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  bi_chart IS 'BI图表表';
COMMENT ON COLUMN bi_chart.tenant_id IS '租户ID';
COMMENT ON COLUMN bi_chart.dataset_id IS '数据集ID';
COMMENT ON COLUMN bi_chart.name IS '图表名称';
COMMENT ON COLUMN bi_chart.chart_type IS '图表类型：line/bar/pie/scatter/table/map';
COMMENT ON COLUMN bi_chart.config_json IS '图表配置（JSON）';
COMMENT ON COLUMN bi_chart.description IS '描述';

CREATE INDEX IF NOT EXISTS idx_bi_chart_tenant ON bi_chart(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_bi_chart_dataset ON bi_chart(dataset_id, deleted);


-- 37. BI仪表盘表
CREATE TABLE IF NOT EXISTS bi_dashboard (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    name              varchar(100) NOT NULL,
    description       varchar(500),
    layout_json       jsonb,
    status            smallint DEFAULT 1,
    owner_id          bigint,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  bi_dashboard IS 'BI仪表盘表';
COMMENT ON COLUMN bi_dashboard.tenant_id IS '租户ID';
COMMENT ON COLUMN bi_dashboard.name IS '仪表盘名称';
COMMENT ON COLUMN bi_dashboard.description IS '描述';
COMMENT ON COLUMN bi_dashboard.layout_json IS '布局配置（JSON）';
COMMENT ON COLUMN bi_dashboard.status IS '状态：1启用 0禁用';
COMMENT ON COLUMN bi_dashboard.owner_id IS '负责人ID';

CREATE INDEX IF NOT EXISTS idx_bi_dashboard_tenant ON bi_dashboard(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_bi_dashboard_owner ON bi_dashboard(owner_id, deleted);


-- 38. 仪表盘-图表关联表
CREATE TABLE IF NOT EXISTS bi_dashboard_chart (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    dashboard_id      bigint NOT NULL,
    chart_id          bigint NOT NULL,
    position_json     jsonb,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  bi_dashboard_chart IS '仪表盘-图表关联表';
COMMENT ON COLUMN bi_dashboard_chart.tenant_id IS '租户ID';
COMMENT ON COLUMN bi_dashboard_chart.dashboard_id IS '仪表盘ID';
COMMENT ON COLUMN bi_dashboard_chart.chart_id IS '图表ID';
COMMENT ON COLUMN bi_dashboard_chart.position_json IS '位置配置（JSON）';

CREATE INDEX IF NOT EXISTS idx_bi_dashboard_chart_tenant ON bi_dashboard_chart(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_bi_dashboard_chart_dashboard ON bi_dashboard_chart(dashboard_id, deleted);
CREATE INDEX IF NOT EXISTS idx_bi_dashboard_chart_chart ON bi_dashboard_chart(chart_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_bi_dashboard_chart ON bi_dashboard_chart(tenant_id, dashboard_id, chart_id) WHERE deleted = 0;


-- =============================================================================
-- 八、调度
-- =============================================================================

-- 39. 调度任务表
CREATE TABLE IF NOT EXISTS scheduler_job (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    job_name          varchar(100) NOT NULL,
    job_group         varchar(50),
    job_type          varchar(20),
    target_type       varchar(20),
    target_id         bigint,
    cron              varchar(50),
    status            smallint DEFAULT 1,
    owner_id          bigint,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  scheduler_job IS '调度任务表';
COMMENT ON COLUMN scheduler_job.tenant_id IS '租户ID';
COMMENT ON COLUMN scheduler_job.job_name IS '任务名称';
COMMENT ON COLUMN scheduler_job.job_group IS '任务分组';
COMMENT ON COLUMN scheduler_job.job_type IS '任务类型：etl/wf/quality/sync';
COMMENT ON COLUMN scheduler_job.target_type IS '目标类型';
COMMENT ON COLUMN scheduler_job.target_id IS '目标ID';
COMMENT ON COLUMN scheduler_job.cron IS 'Cron表达式';
COMMENT ON COLUMN scheduler_job.status IS '状态：1启用 0禁用';
COMMENT ON COLUMN scheduler_job.owner_id IS '负责人ID';

CREATE INDEX IF NOT EXISTS idx_scheduler_job_tenant ON scheduler_job(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_scheduler_job_target ON scheduler_job(target_type, target_id, deleted);
CREATE INDEX IF NOT EXISTS idx_scheduler_job_status ON scheduler_job(status, deleted);


-- 40. 调度日志表
CREATE TABLE IF NOT EXISTS scheduler_log (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    job_id            bigint NOT NULL,
    status            varchar(20),
    start_at          timestamp,
    end_at            timestamp,
    cost_ms           int,
    error_msg         text,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  scheduler_log IS '调度日志表';
COMMENT ON COLUMN scheduler_log.tenant_id IS '租户ID';
COMMENT ON COLUMN scheduler_log.job_id IS '任务ID';
COMMENT ON COLUMN scheduler_log.status IS '状态：pending/running/success/failed';
COMMENT ON COLUMN scheduler_log.start_at IS '开始时间';
COMMENT ON COLUMN scheduler_log.end_at IS '结束时间';
COMMENT ON COLUMN scheduler_log.cost_ms IS '耗时（毫秒）';
COMMENT ON COLUMN scheduler_log.error_msg IS '错误信息';

CREATE INDEX IF NOT EXISTS idx_scheduler_log_tenant ON scheduler_log(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_scheduler_log_job ON scheduler_log(job_id, deleted);
CREATE INDEX IF NOT EXISTS idx_scheduler_log_start_at ON scheduler_log(start_at);


-- =============================================================================
-- 九、AI 相关
-- =============================================================================

-- 41. AI模型供应商表（系统级，无 tenant_id）
CREATE TABLE IF NOT EXISTS ai_model_provider (
    id                bigserial PRIMARY KEY,
    provider_code     varchar(50)  NOT NULL,
    provider_name     varchar(100) NOT NULL,
    default_base_url  varchar(255),
    docs_url          varchar(255),
    icon              varchar(255),
    status            smallint DEFAULT 1,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_model_provider IS 'AI模型供应商表（系统级）';
COMMENT ON COLUMN ai_model_provider.provider_code IS '供应商编码：openai/deepseek/qwen/ollama/anthropic/gemini';
COMMENT ON COLUMN ai_model_provider.provider_name IS '供应商名称';
COMMENT ON COLUMN ai_model_provider.default_base_url IS '默认API地址';
COMMENT ON COLUMN ai_model_provider.docs_url IS '文档地址';
COMMENT ON COLUMN ai_model_provider.icon IS '图标';
COMMENT ON COLUMN ai_model_provider.status IS '状态：1启用 0禁用';

CREATE UNIQUE INDEX IF NOT EXISTS uk_ai_model_provider_code ON ai_model_provider(provider_code) WHERE deleted = 0;


-- 42. AI模型配置表（租户级）
CREATE TABLE IF NOT EXISTS ai_model_config (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    provider          varchar(50)  NOT NULL,
    api_key           text,
    base_url          varchar(255),
    model_name        varchar(100) NOT NULL,
    model_type        varchar(20),
    temperature       numeric(3,2) DEFAULT 0.70,
    max_tokens        int DEFAULT 2048,
    is_default        smallint DEFAULT 0,
    status            smallint DEFAULT 1,
    last_test_at      timestamp,
    last_test_result  varchar(500),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_model_config IS 'AI模型配置表（租户级）';
COMMENT ON COLUMN ai_model_config.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_model_config.provider IS '供应商编码';
COMMENT ON COLUMN ai_model_config.api_key IS 'API Key（AES加密存储）';
COMMENT ON COLUMN ai_model_config.base_url IS 'API地址';
COMMENT ON COLUMN ai_model_config.model_name IS '模型名称';
COMMENT ON COLUMN ai_model_config.model_type IS '模型类型：chat/embedding';
COMMENT ON COLUMN ai_model_config.temperature IS '温度参数（0~1）';
COMMENT ON COLUMN ai_model_config.max_tokens IS '最大Token数';
COMMENT ON COLUMN ai_model_config.is_default IS '是否默认：1是 0否';
COMMENT ON COLUMN ai_model_config.status IS '状态：1启用 0禁用';
COMMENT ON COLUMN ai_model_config.last_test_at IS '最后测试时间';
COMMENT ON COLUMN ai_model_config.last_test_result IS '最后测试结果';

CREATE INDEX IF NOT EXISTS idx_ai_model_config_tenant ON ai_model_config(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_model_config_provider ON ai_model_config(tenant_id, provider, deleted);


-- 43. AI技能表
CREATE TABLE IF NOT EXISTS ai_skill (
    id                    bigserial PRIMARY KEY,
    tenant_id             bigint NOT NULL,
    skill_code            varchar(50)  NOT NULL,
    skill_name            varchar(100) NOT NULL,
    description           varchar(500),
    recommend_model_type  varchar(20),
    prompt_template       text,
    enabled               smallint DEFAULT 1,
    created_at            timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at            timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by            bigint,
    updated_by            bigint,
    deleted               smallint DEFAULT 0
);
COMMENT ON TABLE  ai_skill IS 'AI技能表';
COMMENT ON COLUMN ai_skill.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_skill.skill_code IS '技能编码';
COMMENT ON COLUMN ai_skill.skill_name IS '技能名称';
COMMENT ON COLUMN ai_skill.description IS '描述';
COMMENT ON COLUMN ai_skill.recommend_model_type IS '推荐模型类型：chat/embedding';
COMMENT ON COLUMN ai_skill.prompt_template IS '提示词模板';
COMMENT ON COLUMN ai_skill.enabled IS '是否启用：1是 0否';

CREATE INDEX IF NOT EXISTS idx_ai_skill_tenant ON ai_skill(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_ai_skill_tenant_code ON ai_skill(tenant_id, skill_code) WHERE deleted = 0;


-- 44. AI Agent表
CREATE TABLE IF NOT EXISTS ai_agent (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    agent_code        varchar(50)  NOT NULL,
    agent_name        varchar(100) NOT NULL,
    description       varchar(500),
    sys_prompt        text,
    skills            jsonb,
    model_config_id   bigint,
    workspace_path    varchar(255),
    memory_strategy   varchar(20) DEFAULT 'none',
    enabled           smallint DEFAULT 1,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_agent IS 'AI Agent表';
COMMENT ON COLUMN ai_agent.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_agent.agent_code IS 'Agent编码';
COMMENT ON COLUMN ai_agent.agent_name IS 'Agent名称';
COMMENT ON COLUMN ai_agent.description IS '描述';
COMMENT ON COLUMN ai_agent.sys_prompt IS '系统提示词';
COMMENT ON COLUMN ai_agent.skills IS '技能ID列表（JSON数组）';
COMMENT ON COLUMN ai_agent.model_config_id IS '模型配置ID';
COMMENT ON COLUMN ai_agent.workspace_path IS '工作空间路径';
COMMENT ON COLUMN ai_agent.memory_strategy IS '记忆策略：none/short_term/long_term';
COMMENT ON COLUMN ai_agent.enabled IS '是否启用：1是 0否';

CREATE INDEX IF NOT EXISTS idx_ai_agent_tenant ON ai_agent(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_ai_agent_tenant_code ON ai_agent(tenant_id, agent_code) WHERE deleted = 0;


-- 45. AI会话表
CREATE TABLE IF NOT EXISTS ai_session (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    agent_id          bigint,
    user_id           bigint NOT NULL,
    session_id        varchar(64) NOT NULL,
    title             varchar(200),
    status            smallint DEFAULT 1,
    last_message_at   timestamp,
    message_count     int DEFAULT 0,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_session IS 'AI会话表';
COMMENT ON COLUMN ai_session.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_session.agent_id IS 'AgentID';
COMMENT ON COLUMN ai_session.user_id IS '用户ID';
COMMENT ON COLUMN ai_session.session_id IS '业务层会话ID（UUID）';
COMMENT ON COLUMN ai_session.title IS '会话标题';
COMMENT ON COLUMN ai_session.status IS '状态：1活跃 0已关闭';
COMMENT ON COLUMN ai_session.last_message_at IS '最后消息时间';
COMMENT ON COLUMN ai_session.message_count IS '消息数量';

CREATE INDEX IF NOT EXISTS idx_ai_session_tenant ON ai_session(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_session_user ON ai_session(tenant_id, user_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_ai_session_session_id ON ai_session(tenant_id, session_id) WHERE deleted = 0;


-- 46. AI消息表
CREATE TABLE IF NOT EXISTS ai_message (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    session_id        bigint NOT NULL,
    role              varchar(20) NOT NULL,
    content           text,
    tool_calls        jsonb,
    tool_call_id      varchar(100),
    tokens_in         int DEFAULT 0,
    tokens_out        int DEFAULT 0,
    cost_ms           int,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_message IS 'AI消息表';
COMMENT ON COLUMN ai_message.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_message.session_id IS '会话ID';
COMMENT ON COLUMN ai_message.role IS '角色：user/assistant/tool/system';
COMMENT ON COLUMN ai_message.content IS '消息内容';
COMMENT ON COLUMN ai_message.tool_calls IS '工具调用（JSON）';
COMMENT ON COLUMN ai_message.tool_call_id IS '工具调用ID';
COMMENT ON COLUMN ai_message.tokens_in IS '输入Token数';
COMMENT ON COLUMN ai_message.tokens_out IS '输出Token数';
COMMENT ON COLUMN ai_message.cost_ms IS '耗时（毫秒）';

CREATE INDEX IF NOT EXISTS idx_ai_message_tenant ON ai_message(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_message_session ON ai_message(session_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_message_created_at ON ai_message(created_at);


-- 47. AI调用日志表（审计 + 成本计量）
CREATE TABLE IF NOT EXISTS ai_call_log (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    user_id           bigint,
    session_id        bigint,
    module            varchar(50),
    skill_name        varchar(100),
    agent_id          bigint,
    model             varchar(100),
    input_tokens      int DEFAULT 0,
    output_tokens     int DEFAULT 0,
    cost_ms           int,
    status            smallint DEFAULT 1,
    error_msg         text,
    called_at         timestamp DEFAULT CURRENT_TIMESTAMP,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_call_log IS 'AI调用日志表（审计+成本计量）';
COMMENT ON COLUMN ai_call_log.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_call_log.user_id IS '用户ID';
COMMENT ON COLUMN ai_call_log.session_id IS '会话ID';
COMMENT ON COLUMN ai_call_log.module IS '调用模块';
COMMENT ON COLUMN ai_call_log.skill_name IS '技能名称';
COMMENT ON COLUMN ai_call_log.agent_id IS 'AgentID';
COMMENT ON COLUMN ai_call_log.model IS '调用模型';
COMMENT ON COLUMN ai_call_log.input_tokens IS '输入Token数';
COMMENT ON COLUMN ai_call_log.output_tokens IS '输出Token数';
COMMENT ON COLUMN ai_call_log.cost_ms IS '耗时（毫秒）';
COMMENT ON COLUMN ai_call_log.status IS '状态：1成功 0失败';
COMMENT ON COLUMN ai_call_log.error_msg IS '错误信息';
COMMENT ON COLUMN ai_call_log.called_at IS '调用时间';

CREATE INDEX IF NOT EXISTS idx_ai_call_log_tenant ON ai_call_log(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_call_log_user ON ai_call_log(tenant_id, user_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_call_log_called_at ON ai_call_log(called_at);
CREATE INDEX IF NOT EXISTS idx_ai_call_log_module ON ai_call_log(tenant_id, module, deleted);


-- 48. AI成本配额表
CREATE TABLE IF NOT EXISTS ai_cost_quota (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    stat_month        varchar(7) NOT NULL,
    used_tokens       bigint DEFAULT 0,
    budget_tokens     bigint DEFAULT 0,
    used_cost         numeric(12,4) DEFAULT 0,
    budget_cost       numeric(12,4) DEFAULT 0,
    alarm_at          numeric(5,2),
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_cost_quota IS 'AI成本配额表';
COMMENT ON COLUMN ai_cost_quota.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_cost_quota.stat_month IS '统计月份（yyyy-MM）';
COMMENT ON COLUMN ai_cost_quota.used_tokens IS '已使用Token数';
COMMENT ON COLUMN ai_cost_quota.budget_tokens IS 'Token预算';
COMMENT ON COLUMN ai_cost_quota.used_cost IS '已使用成本';
COMMENT ON COLUMN ai_cost_quota.budget_cost IS '成本预算';
COMMENT ON COLUMN ai_cost_quota.alarm_at IS '告警阈值（百分比）';

CREATE INDEX IF NOT EXISTS idx_ai_cost_quota_tenant ON ai_cost_quota(tenant_id, deleted);
CREATE UNIQUE INDEX IF NOT EXISTS uk_ai_cost_quota_month ON ai_cost_quota(tenant_id, stat_month) WHERE deleted = 0;


-- 49. AI知识库表
CREATE TABLE IF NOT EXISTS ai_knowledge_base (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    name              varchar(100) NOT NULL,
    description       varchar(500),
    kb_type           varchar(20),
    embedding_model   varchar(100),
    vector_collection varchar(100),
    status            smallint DEFAULT 1,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_knowledge_base IS 'AI知识库表';
COMMENT ON COLUMN ai_knowledge_base.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_knowledge_base.name IS '知识库名称';
COMMENT ON COLUMN ai_knowledge_base.description IS '描述';
COMMENT ON COLUMN ai_knowledge_base.kb_type IS '知识库类型：business/schema/operation';
COMMENT ON COLUMN ai_knowledge_base.embedding_model IS '向量化模型';
COMMENT ON COLUMN ai_knowledge_base.vector_collection IS '向量集合名';
COMMENT ON COLUMN ai_knowledge_base.status IS '状态：1启用 0禁用';

CREATE INDEX IF NOT EXISTS idx_ai_knowledge_base_tenant ON ai_knowledge_base(tenant_id, deleted);


-- 50. AI知识文档表
CREATE TABLE IF NOT EXISTS ai_knowledge_doc (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    kb_id             bigint NOT NULL,
    file_name         varchar(255) NOT NULL,
    file_path         varchar(500) NOT NULL,
    file_type         varchar(20),
    file_size         bigint,
    chunk_count       int DEFAULT 0,
    status            varchar(20) DEFAULT 'pending',
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_knowledge_doc IS 'AI知识文档表';
COMMENT ON COLUMN ai_knowledge_doc.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_knowledge_doc.kb_id IS '知识库ID';
COMMENT ON COLUMN ai_knowledge_doc.file_name IS '文件名';
COMMENT ON COLUMN ai_knowledge_doc.file_path IS '文件路径';
COMMENT ON COLUMN ai_knowledge_doc.file_type IS '文件类型：pdf/md/txt/docx/html';
COMMENT ON COLUMN ai_knowledge_doc.file_size IS '文件大小（字节）';
COMMENT ON COLUMN ai_knowledge_doc.chunk_count IS '分块数量';
COMMENT ON COLUMN ai_knowledge_doc.status IS '状态：pending/processing/ready/failed';

CREATE INDEX IF NOT EXISTS idx_ai_knowledge_doc_tenant ON ai_knowledge_doc(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_knowledge_doc_kb ON ai_knowledge_doc(kb_id, deleted);


-- 51. AI知识分块表
CREATE TABLE IF NOT EXISTS ai_knowledge_chunk (
    id                bigserial PRIMARY KEY,
    tenant_id         bigint NOT NULL,
    kb_id             bigint NOT NULL,
    doc_id            bigint NOT NULL,
    chunk_index       int NOT NULL,
    content           text,
    vector_id         varchar(100),
    metadata_json     jsonb,
    created_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    updated_at        timestamp DEFAULT CURRENT_TIMESTAMP,
    created_by        bigint,
    updated_by        bigint,
    deleted           smallint DEFAULT 0
);
COMMENT ON TABLE  ai_knowledge_chunk IS 'AI知识分块表';
COMMENT ON COLUMN ai_knowledge_chunk.tenant_id IS '租户ID';
COMMENT ON COLUMN ai_knowledge_chunk.kb_id IS '知识库ID';
COMMENT ON COLUMN ai_knowledge_chunk.doc_id IS '文档ID';
COMMENT ON COLUMN ai_knowledge_chunk.chunk_index IS '分块序号';
COMMENT ON COLUMN ai_knowledge_chunk.content IS '分块内容';
COMMENT ON COLUMN ai_knowledge_chunk.vector_id IS '向量ID（向量库中的引用）';
COMMENT ON COLUMN ai_knowledge_chunk.metadata_json IS '元数据（JSON）';

CREATE INDEX IF NOT EXISTS idx_ai_knowledge_chunk_tenant ON ai_knowledge_chunk(tenant_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_knowledge_chunk_kb ON ai_knowledge_chunk(kb_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_knowledge_chunk_doc ON ai_knowledge_chunk(doc_id, deleted);
CREATE INDEX IF NOT EXISTS idx_ai_knowledge_chunk_content_trgm ON ai_knowledge_chunk USING gin (content gin_trgm_ops);


-- =============================================================================
-- 十、初始化数据
-- =============================================================================

-- 10.1 默认租户
INSERT INTO sys_tenant (id, tenant_name, tenant_code, contact, phone, email, status, quota_users, quota_datasources, quota_ai_tokens_monthly, created_at, updated_at, deleted)
VALUES (1, '默认租户', 'default', '系统管理员', '13800000000', 'admin@datahub.com', 1, 100, 20, 10000000, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
ON CONFLICT (id) DO NOTHING;

-- 10.2 默认管理员（密码: admin123 的 BCrypt 加密）
INSERT INTO sys_user (id, tenant_id, username, password, real_name, email, phone, status, created_at, updated_at, deleted)
VALUES (1, 1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 'admin@datahub.com', '13800000000', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
ON CONFLICT (id) DO NOTHING;

-- 10.3 AI模型供应商默认数据
INSERT INTO ai_model_provider (provider_code, provider_name, default_base_url, docs_url, status, created_at, updated_at, deleted)
SELECT 'openai', 'OpenAI', 'https://api.openai.com/v1', 'https://platform.openai.com/docs', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM ai_model_provider WHERE provider_code = 'openai' AND deleted = 0);

INSERT INTO ai_model_provider (provider_code, provider_name, default_base_url, docs_url, status, created_at, updated_at, deleted)
SELECT 'deepseek', 'DeepSeek', 'https://api.deepseek.com/v1', 'https://platform.deepseek.com/docs', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM ai_model_provider WHERE provider_code = 'deepseek' AND deleted = 0);

INSERT INTO ai_model_provider (provider_code, provider_name, default_base_url, docs_url, status, created_at, updated_at, deleted)
SELECT 'qwen', '通义千问', 'https://dashscope.aliyuncs.com/api/v1', 'https://help.aliyun.com/zh/dashscope', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM ai_model_provider WHERE provider_code = 'qwen' AND deleted = 0);

INSERT INTO ai_model_provider (provider_code, provider_name, default_base_url, docs_url, status, created_at, updated_at, deleted)
SELECT 'ollama', 'Ollama', 'http://localhost:11434/api', 'https://ollama.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM ai_model_provider WHERE provider_code = 'ollama' AND deleted = 0);

INSERT INTO ai_model_provider (provider_code, provider_name, default_base_url, docs_url, status, created_at, updated_at, deleted)
SELECT 'anthropic', 'Anthropic', 'https://api.anthropic.com/v1', 'https://docs.anthropic.com', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM ai_model_provider WHERE provider_code = 'anthropic' AND deleted = 0);

INSERT INTO ai_model_provider (provider_code, provider_name, default_base_url, docs_url, status, created_at, updated_at, deleted)
SELECT 'gemini', 'Google Gemini', 'https://generativelanguage.googleapis.com/v1', 'https://ai.google.dev/docs', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM ai_model_provider WHERE provider_code = 'gemini' AND deleted = 0);


-- 10.4 系统字典
-- 性别
INSERT INTO sys_dict (id, dict_code, dict_name, created_at, updated_at, deleted)
SELECT 1, 'gender', '性别', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict WHERE dict_code = 'gender' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 1, 'M', '男', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 1 AND item_value = 'M' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 1, 'F', '女', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 1 AND item_value = 'F' AND deleted = 0);

-- 状态
INSERT INTO sys_dict (id, dict_code, dict_name, created_at, updated_at, deleted)
SELECT 2, 'status', '状态', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict WHERE dict_code = 'status' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 2, '1', '启用', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 2 AND item_value = '1' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 2, '0', '禁用', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 2 AND item_value = '0' AND deleted = 0);

-- 是否
INSERT INTO sys_dict (id, dict_code, dict_name, created_at, updated_at, deleted)
SELECT 3, 'yes_no', '是否', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict WHERE dict_code = 'yes_no' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 3, '1', '是', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 3 AND item_value = '1' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 3, '0', '否', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 3 AND item_value = '0' AND deleted = 0);

-- 数据源类型
INSERT INTO sys_dict (id, dict_code, dict_name, created_at, updated_at, deleted)
SELECT 4, 'datasource_type', '数据源类型', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict WHERE dict_code = 'datasource_type' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 4, 'mysql', 'MySQL', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 4 AND item_value = 'mysql' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 4, 'postgresql', 'PostgreSQL', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 4 AND item_value = 'postgresql' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 4, 'clickhouse', 'ClickHouse', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 4 AND item_value = 'clickhouse' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 4, 'oracle', 'Oracle', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 4 AND item_value = 'oracle' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 4, 'sqlserver', 'SQL Server', 5, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 4 AND item_value = 'sqlserver' AND deleted = 0);

-- 数仓分层
INSERT INTO sys_dict (id, dict_code, dict_name, created_at, updated_at, deleted)
SELECT 5, 'wh_layer', '数仓分层', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict WHERE dict_code = 'wh_layer' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 5, 'ODS', '原始数据层', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 5 AND item_value = 'ODS' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 5, 'DWD', '明细数据层', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 5 AND item_value = 'DWD' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 5, 'DWS', '汇总数据层', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 5 AND item_value = 'DWS' AND deleted = 0);

INSERT INTO sys_dict_item (dict_id, item_value, item_label, sort, status, created_at, updated_at, deleted)
SELECT 5, 'ADS', '应用数据层', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_item WHERE dict_id = 5 AND item_value = 'ADS' AND deleted = 0);

-- =============================================================================
-- 初始化完成
-- =============================================================================
