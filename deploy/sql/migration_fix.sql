-- ============================================================
-- AI-Native Data-Hub 数据库迁移修复脚本
-- 数据库：PostgreSQL 16+
-- 目标：
--   1. 为已存在的表 ALTER ADD 缺失的列
--   2. 为实体类需要但不存在的新表执行 CREATE TABLE IF NOT EXISTS
-- 说明：
--   - 不删除任何已有表，不删除任何已有列
--   - 表名冲突处理：
--       * DB 的 metadata_column/metadata_table 与实体 meta_column/meta_table 共存，新建 meta_* 表
--       * DB 的 sql_execution_history 与实体 sql_history 共存，新建 sql_history 表
-- ============================================================


-- ============================================================
-- 第一部分：ALTER 已有表，补齐缺失列
-- ============================================================

-- 1. ai_model_config（DB 有 provider_name/base_url/model_desc，实体需要 provider/api_url/api_version/max_tokens/temperature/top_p/timeout，直接补齐，不改已有列名）
ALTER TABLE ai_model_config ADD COLUMN IF NOT EXISTS provider VARCHAR(64);
ALTER TABLE ai_model_config ADD COLUMN IF NOT EXISTS api_url TEXT;
ALTER TABLE ai_model_config ADD COLUMN IF NOT EXISTS api_version VARCHAR(64);
ALTER TABLE ai_model_config ADD COLUMN IF NOT EXISTS max_tokens INT;
ALTER TABLE ai_model_config ADD COLUMN IF NOT EXISTS temperature DECIMAL(5,2);
ALTER TABLE ai_model_config ADD COLUMN IF NOT EXISTS top_p DECIMAL(5,2);
ALTER TABLE ai_model_config ADD COLUMN IF NOT EXISTS timeout INT;

-- 2. sys_permission（DB 缺 tenant_id、update_time）
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS tenant_id BIGINT NOT NULL DEFAULT 0;
ALTER TABLE sys_permission ADD COLUMN IF NOT EXISTS update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- 3. sys_role_permission（DB 缺 tenant_id、update_time、create_by、update_by、deleted）
ALTER TABLE sys_role_permission ADD COLUMN IF NOT EXISTS tenant_id BIGINT NOT NULL DEFAULT 0;
ALTER TABLE sys_role_permission ADD COLUMN IF NOT EXISTS update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_role_permission ADD COLUMN IF NOT EXISTS create_by BIGINT;
ALTER TABLE sys_role_permission ADD COLUMN IF NOT EXISTS update_by BIGINT;
ALTER TABLE sys_role_permission ADD COLUMN IF NOT EXISTS deleted INT NOT NULL DEFAULT 0;

-- 4. sys_user_role（DB 缺 tenant_id、update_time、create_by、update_by、deleted）
ALTER TABLE sys_user_role ADD COLUMN IF NOT EXISTS tenant_id BIGINT NOT NULL DEFAULT 0;
ALTER TABLE sys_user_role ADD COLUMN IF NOT EXISTS update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sys_user_role ADD COLUMN IF NOT EXISTS create_by BIGINT;
ALTER TABLE sys_user_role ADD COLUMN IF NOT EXISTS update_by BIGINT;
ALTER TABLE sys_user_role ADD COLUMN IF NOT EXISTS deleted INT NOT NULL DEFAULT 0;


-- ============================================================
-- 第二部分：CREATE 新表（实体类需要但 DB 中不存在）
-- ============================================================

-- AI 模型供应商表
CREATE TABLE IF NOT EXISTS ai_model_provider (id BIGSERIAL PRIMARY KEY, provider_code VARCHAR(64), provider_name VARCHAR(128), default_base_url TEXT, docs_url TEXT, icon VARCHAR(255), status VARCHAR(32), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP);

-- BI 图表表
CREATE TABLE IF NOT EXISTS bi_chart (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, chart_name VARCHAR(128), chart_code VARCHAR(64), dataset_id BIGINT, chart_type VARCHAR(64), config_json TEXT, style_json TEXT, description TEXT, thumbnail TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- BI 仪表盘表
CREATE TABLE IF NOT EXISTS bi_dashboard (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, dashboard_name VARCHAR(128), dashboard_code VARCHAR(64), description TEXT, layout_json TEXT, thumbnail TEXT, status VARCHAR(32), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- BI 仪表盘-图表关联表
CREATE TABLE IF NOT EXISTS bi_dashboard_chart (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, dashboard_id BIGINT, chart_id BIGINT, position_x INT, position_y INT, width INT, height INT, config_json TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP);

-- BI 数据集表
CREATE TABLE IF NOT EXISTS bi_dataset (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, dataset_name VARCHAR(128), dataset_code VARCHAR(64), datasource_id BIGINT, dataset_type VARCHAR(64), query_sql TEXT, schema_json TEXT, cache_enabled INT DEFAULT 0, cache_ttl INT, description TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数据资产目录-资产表
CREATE TABLE IF NOT EXISTS catalog_asset (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, category_id BIGINT, asset_name VARCHAR(128), asset_code VARCHAR(64), asset_type VARCHAR(64), datasource_id BIGINT, schema_name VARCHAR(128), table_name VARCHAR(128), description TEXT, owner VARCHAR(128), tags TEXT, status VARCHAR(32), visit_count BIGINT DEFAULT 0, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数据资产目录-资产标签关联表
CREATE TABLE IF NOT EXISTS catalog_asset_tag (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, asset_id BIGINT, tag_id BIGINT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP);

-- 数据资产目录-分类表
CREATE TABLE IF NOT EXISTS catalog_category (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, category_name VARCHAR(128), parent_id BIGINT, category_code VARCHAR(64), description TEXT, icon VARCHAR(255), sort_order INT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数据资产目录-标签表
CREATE TABLE IF NOT EXISTS catalog_tag (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, tag_name VARCHAR(128), tag_code VARCHAR(64), color VARCHAR(64), description TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数据源配置表（实体独立维护，与 DB 的 data_source 共存）
CREATE TABLE IF NOT EXISTS datasource_config (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, datasource_name VARCHAR(128), db_type VARCHAR(64), host VARCHAR(255), port INT, username VARCHAR(128), password VARCHAR(255), database_name VARCHAR(128), schema_name VARCHAR(128), jdbc_params TEXT, status VARCHAR(32), last_sync_at TIMESTAMP, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, created_by BIGINT, updated_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- ETL 节点表
CREATE TABLE IF NOT EXISTS etl_node (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, pipeline_id BIGINT, node_name VARCHAR(128), node_type VARCHAR(64), node_config TEXT, prev_node_id BIGINT, next_node_id BIGINT, position_x INT, position_y INT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- ETL 流水线表
CREATE TABLE IF NOT EXISTS etl_pipeline (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, pipeline_name VARCHAR(128), pipeline_code VARCHAR(64), description TEXT, datasource_id BIGINT, target_datasource_id BIGINT, schedule_cron VARCHAR(128), status VARCHAR(32), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- ETL 任务表
CREATE TABLE IF NOT EXISTS etl_task (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, pipeline_id BIGINT, task_code VARCHAR(64), status VARCHAR(32), start_time TIMESTAMP, end_time TIMESTAMP, cost_ms BIGINT, record_count BIGINT, error_message TEXT, trigger_type VARCHAR(64), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 知识库-业务知识表
CREATE TABLE IF NOT EXISTS knowledge_business (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, title VARCHAR(255), content TEXT, category VARCHAR(64), tags TEXT, source VARCHAR(128), author VARCHAR(128), status VARCHAR(32), version INT DEFAULT 1, embedding_status VARCHAR(32), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 知识库-运维知识表
CREATE TABLE IF NOT EXISTS knowledge_operation (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, title VARCHAR(255), content TEXT, issue_type VARCHAR(64), solution TEXT, related_module VARCHAR(128), severity VARCHAR(32), status VARCHAR(32), view_count BIGINT DEFAULT 0, embedding_status VARCHAR(32), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 知识库-Schema 知识表
CREATE TABLE IF NOT EXISTS knowledge_schema (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, datasource_id BIGINT, database_name VARCHAR(128), schema_name VARCHAR(128), table_name VARCHAR(128), table_comment VARCHAR(255), column_info TEXT, business_desc TEXT, usage_notes TEXT, embedding_status VARCHAR(32), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 元数据-列表（与 DB 的 metadata_column 共存，新建 meta_column）
CREATE TABLE IF NOT EXISTS meta_column (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, datasource_id BIGINT, table_id BIGINT, table_name VARCHAR(128), column_name VARCHAR(128), column_comment VARCHAR(255), data_type VARCHAR(64), column_type VARCHAR(64), column_size INT, decimal_digits INT, nullable INT DEFAULT 1, default_value TEXT, ordinal_position INT, is_primary_key INT DEFAULT 0, remark TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 元数据-数据库表
CREATE TABLE IF NOT EXISTS meta_database (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, datasource_id BIGINT, db_name VARCHAR(128), schema_name VARCHAR(128), catalog VARCHAR(128), comment VARCHAR(255), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, deleted INT NOT NULL DEFAULT 0);

-- 元数据-字段表
CREATE TABLE IF NOT EXISTS meta_field (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, table_id BIGINT, field_name VARCHAR(128), field_type VARCHAR(64), field_length INT, field_precision INT, is_nullable INT DEFAULT 1, is_primary_key INT DEFAULT 0, default_value TEXT, comment VARCHAR(255), ai_description TEXT, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, deleted INT NOT NULL DEFAULT 0);

-- 元数据-血缘关系表
CREATE TABLE IF NOT EXISTS meta_lineage (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, source_type VARCHAR(64), source_id BIGINT, target_type VARCHAR(64), target_id BIGINT, relation_type VARCHAR(64), sql_text TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 元数据-表（与 DB 的 metadata_table 共存，新建 meta_table）
CREATE TABLE IF NOT EXISTS meta_table (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, datasource_id BIGINT, table_name VARCHAR(128), table_comment VARCHAR(255), table_type VARCHAR(64), schema_name VARCHAR(128), database_name VARCHAR(128), row_count BIGINT, table_size BIGINT, sync_status VARCHAR(32), remark TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数据质量-报告表
CREATE TABLE IF NOT EXISTS quality_report (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, report_name VARCHAR(128), task_id BIGINT, report_date TIMESTAMP, total_rules INT, passed_rules INT, warning_rules INT, failed_rules INT, overall_score DECIMAL(5,2), report_json TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数据质量-规则表
CREATE TABLE IF NOT EXISTS quality_rule (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, rule_name VARCHAR(128), rule_code VARCHAR(64), rule_type VARCHAR(64), datasource_id BIGINT, schema_name VARCHAR(128), table_name VARCHAR(128), column_name VARCHAR(128), rule_expr TEXT, threshold DECIMAL(10,2), severity VARCHAR(32), status VARCHAR(32), description TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数据质量-任务表
CREATE TABLE IF NOT EXISTS quality_task (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, task_name VARCHAR(128), task_code VARCHAR(64), rule_ids TEXT, schedule_cron VARCHAR(128), status VARCHAR(32), last_execute_time TIMESTAMP, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数据质量-任务日志表
CREATE TABLE IF NOT EXISTS quality_task_log (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, task_id BIGINT, rule_id BIGINT, rule_name VARCHAR(128), check_status VARCHAR(32), total_count BIGINT, error_count BIGINT, pass_rate DECIMAL(5,2), cost_ms BIGINT, error_sample TEXT, start_time TIMESTAMP, end_time TIMESTAMP, error_message TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 调度-作业表
CREATE TABLE IF NOT EXISTS scheduler_job (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, job_name VARCHAR(128), job_code VARCHAR(64), job_group VARCHAR(64), job_type VARCHAR(64), target_id BIGINT, target_type VARCHAR(64), cron_expression VARCHAR(128), description TEXT, status VARCHAR(32), misfire_policy VARCHAR(64), concurrent INT DEFAULT 0, previous_fire_time TIMESTAMP, next_fire_time TIMESTAMP, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 调度-日志表
CREATE TABLE IF NOT EXISTS scheduler_log (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, job_id BIGINT, job_name VARCHAR(128), trigger_type VARCHAR(64), status VARCHAR(32), start_time TIMESTAMP, end_time TIMESTAMP, cost_ms BIGINT, input_data TEXT, output_data TEXT, error_message TEXT, retry_count INT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- SQL 执行历史表（与 DB 的 sql_execution_history 共存，新建 sql_history）
CREATE TABLE IF NOT EXISTS sql_history (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, datasource_id BIGINT, sql_content TEXT, sql_type VARCHAR(64), execute_status VARCHAR(32), execute_time TIMESTAMP, affected_rows BIGINT, result_summary TEXT, error_message TEXT, user_id BIGINT, database_name VARCHAR(128), schema_name VARCHAR(128), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- SQL 快照表
CREATE TABLE IF NOT EXISTS sql_snapshot (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, user_id BIGINT, name VARCHAR(128), sql_text TEXT, description TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 租户配额表
CREATE TABLE IF NOT EXISTS sys_tenant_quota (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, used_users INT, used_datasources INT, used_ai_tokens_current_month BIGINT, stat_month VARCHAR(16), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数仓-DDL 历史表
CREATE TABLE IF NOT EXISTS wh_ddl_history (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, model_id BIGINT, table_name VARCHAR(128), ddl_sql TEXT, execute_status VARCHAR(32), error_message TEXT, execute_time TIMESTAMP, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数仓-分层表
CREATE TABLE IF NOT EXISTS wh_layer (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, layer_code VARCHAR(64), layer_name VARCHAR(128), layer_order INT, description TEXT, color VARCHAR(64), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数仓-模型表
CREATE TABLE IF NOT EXISTS wh_model (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, model_name VARCHAR(128), model_code VARCHAR(64), description TEXT, layer_type VARCHAR(64), datasource_id BIGINT, target_table VARCHAR(128), source_tables TEXT, build_sql TEXT, refresh_strategy VARCHAR(64), schedule_cron VARCHAR(128), status VARCHAR(32), create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 数仓-表信息表
CREATE TABLE IF NOT EXISTS wh_table (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, model_id BIGINT, table_name VARCHAR(128), table_comment VARCHAR(255), layer_type VARCHAR(64), column_json TEXT, partition_json TEXT, ddl_sql TEXT, row_count BIGINT, table_size BIGINT, last_refresh_time TIMESTAMP, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 工作流-定义表
CREATE TABLE IF NOT EXISTS wf_definition (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, wf_name VARCHAR(128), wf_code VARCHAR(64), description TEXT, category VARCHAR(64), dag_json TEXT, schedule_cron VARCHAR(128), status VARCHAR(32), version INT DEFAULT 1, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 工作流-实例表
CREATE TABLE IF NOT EXISTS wf_instance (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, wf_id BIGINT, instance_code VARCHAR(64), status VARCHAR(32), trigger_type VARCHAR(64), start_time TIMESTAMP, end_time TIMESTAMP, cost_ms BIGINT, context_json TEXT, error_message TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);

-- 工作流-节点日志表
CREATE TABLE IF NOT EXISTS wf_node_log (id BIGSERIAL PRIMARY KEY, tenant_id BIGINT NOT NULL DEFAULT 0, instance_id BIGINT, node_id BIGINT, node_name VARCHAR(128), node_type VARCHAR(64), status VARCHAR(32), start_time TIMESTAMP, end_time TIMESTAMP, cost_ms BIGINT, input_data TEXT, output_data TEXT, error_message TEXT, create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, create_by BIGINT, update_by BIGINT, deleted INT NOT NULL DEFAULT 0);
