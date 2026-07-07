-- ==========================================
-- 业务演示数据初始化脚本
-- ==========================================

-- ==========================================
-- 1. 元数据 - 数据库
-- ==========================================
INSERT INTO meta_database (tenant_id, datasource_id, db_name, schema_name, catalog, comment) VALUES
(1, 1, 'datahub', 'public', 'datahub', '生产业务主库'),
(1, 2, 'datahub_dw', 'public', 'datahub_dw', '数据仓库'),
(1, 3, 'user_profile', 'public', 'user_profile', '用户画像库'),
(1, 4, 'log_analysis', 'public', 'log_analysis', '日志分析库'),
(1, 6, 'order_db', 'order', 'order_db', 'MySQL订单库');

-- ==========================================
-- 2. 元数据 - 表（先清空旧的再插入新的）
-- ==========================================
DELETE FROM meta_column WHERE tenant_id = 1;
DELETE FROM meta_table WHERE tenant_id = 1;

-- 重新插入元数据表数据
INSERT INTO meta_table (tenant_id, datasource_id, table_name, table_comment, table_type, schema_name, database_name, row_count, table_size, sync_status, remark) VALUES
-- 生产业务库
(1, 1, 'sys_user', '系统用户表', 'BASE TABLE', 'public', 'datahub', 128, 512000, 'SUCCESS', '用户信息主表'),
(1, 1, 'sys_role', '系统角色表', 'BASE TABLE', 'public', 'datahub', 12, 65536, 'SUCCESS', '角色定义表'),
(1, 1, 'sys_permission', '系统权限表', 'BASE TABLE', 'public', 'datahub', 156, 262144, 'SUCCESS', '权限菜单表'),
(1, 1, 'sys_tenant', '租户表', 'BASE TABLE', 'public', 'datahub', 5, 32768, 'SUCCESS', '多租户管理'),
(1, 1, 'data_source', '数据源配置表', 'BASE TABLE', 'public', 'datahub', 8, 131072, 'SUCCESS', '数据源连接配置'),
-- 数据仓库
(1, 2, 'dwd_order_detail', '订单明细事实表', 'BASE TABLE', 'public', 'datahub_dw', 1258632, 524288000, 'SUCCESS', 'DWD层订单明细表'),
(1, 2, 'dwd_user_action', '用户行为事实表', 'BASE TABLE', 'public', 'datahub_dw', 8956231, 2097152000, 'SUCCESS', 'DWD层用户行为表'),
(1, 2, 'dim_user', '用户维度表', 'BASE TABLE', 'public', 'datahub_dw', 568924, 104857600, 'SUCCESS', 'DIM层用户维度'),
(1, 2, 'dim_product', '商品维度表', 'BASE TABLE', 'public', 'datahub_dw', 12568, 20971520, 'SUCCESS', 'DIM层商品维度'),
(1, 2, 'dws_sales_daily', '销售日汇总表', 'BASE TABLE', 'public', 'datahub_dw', 3650, 5242880, 'SUCCESS', 'DWS层每日销售汇总'),
(1, 2, 'dws_user_daily', '用户日活汇总', 'BASE TABLE', 'public', 'datahub_dw', 3650, 10485760, 'SUCCESS', 'DWS层每日用户活跃'),
(1, 2, 'ads_revenue_report', '营收报表', 'BASE TABLE', 'public', 'datahub_dw', 120, 1048576, 'SUCCESS', 'ADS层营收报表'),
-- 用户画像库
(1, 3, 'user_profile_base', '用户基础画像', 'BASE TABLE', 'public', 'user_profile', 568924, 209715200, 'SUCCESS', '用户基础属性画像'),
(1, 3, 'user_profile_behavior', '用户行为画像', 'BASE TABLE', 'public', 'user_profile', 568924, 419430400, 'SUCCESS', '用户行为标签画像'),
(1, 3, 'user_tag', '用户标签表', 'BASE TABLE', 'public', 'user_profile', 256, 1048576, 'SUCCESS', '标签定义表'),
-- 日志分析库
(1, 4, 'access_log', '访问日志表', 'BASE TABLE', 'public', 'log_analysis', 56892314, 8589934592, 'SUCCESS', 'Web访问日志'),
(1, 4, 'error_log', '错误日志表', 'BASE TABLE', 'public', 'log_analysis', 125689, 104857600, 'SUCCESS', '系统错误日志'),
(1, 4, 'api_call_log', 'API调用日志', 'BASE TABLE', 'public', 'log_analysis', 8956231, 1073741824, 'SUCCESS', '接口调用日志');

-- ==========================================
-- 3. 元数据 - 字段（为部分表插入示例字段）
-- ==========================================
-- sys_user表字段
INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, nullable, is_primary_key, ordinal_position)
SELECT 1, 1, t.id, 'sys_user', 'id', '主键ID', 'bigint', 'bigint', 20, 0, 1, 1 FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 1, t.id, 'sys_user', 'username', '用户名', 'varchar', 'varchar(64)', 64, 0, 0, 2 FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 1, t.id, 'sys_user', 'password', '密码', 'varchar', 'varchar(128)', 128, 0, 0, 3 FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 1, t.id, 'sys_user', 'nickname', '昵称', 'varchar', 'varchar(64)', 64, 1, 0, 4 FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 1, t.id, 'sys_user', 'email', '邮箱', 'varchar', 'varchar(128)', 128, 1, 0, 5 FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 1, t.id, 'sys_user', 'phone', '手机号', 'varchar', 'varchar(32)', 32, 1, 0, 6 FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 1, t.id, 'sys_user', 'status', '状态', 'int', 'integer', 4, 0, 0, 7 FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 1, t.id, 'sys_user', 'create_time', '创建时间', 'timestamp', 'timestamp', 0, 0, 0, 8 FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = 1;

-- dwd_order_detail表字段
INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, nullable, is_primary_key, ordinal_position)
SELECT 1, 2, t.id, 'dwd_order_detail', 'order_id', '订单ID', 'bigint', 'bigint', 20, 0, 1, 1 FROM meta_table t WHERE t.table_name = 'dwd_order_detail' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dwd_order_detail', 'user_id', '用户ID', 'bigint', 'bigint', 20, 0, 0, 2 FROM meta_table t WHERE t.table_name = 'dwd_order_detail' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dwd_order_detail', 'product_id', '商品ID', 'bigint', 'bigint', 20, 0, 0, 3 FROM meta_table t WHERE t.table_name = 'dwd_order_detail' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dwd_order_detail', 'order_amount', '订单金额', 'decimal', 'decimal(18,2)', 18, 0, 0, 4 FROM meta_table t WHERE t.table_name = 'dwd_order_detail' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dwd_order_detail', 'quantity', '数量', 'int', 'integer', 10, 0, 0, 5 FROM meta_table t WHERE t.table_name = 'dwd_order_detail' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dwd_order_detail', 'order_status', '订单状态', 'varchar', 'varchar(32)', 32, 0, 0, 6 FROM meta_table t WHERE t.table_name = 'dwd_order_detail' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dwd_order_detail', 'pay_time', '支付时间', 'timestamp', 'timestamp', 0, 1, 0, 7 FROM meta_table t WHERE t.table_name = 'dwd_order_detail' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dwd_order_detail', 'dt', '日期分区', 'varchar', 'varchar(10)', 10, 0, 0, 8 FROM meta_table t WHERE t.table_name = 'dwd_order_detail' AND t.tenant_id = 1;

-- dim_user表字段
INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, nullable, is_primary_key, ordinal_position)
SELECT 1, 2, t.id, 'dim_user', 'user_id', '用户ID', 'bigint', 'bigint', 20, 0, 1, 1 FROM meta_table t WHERE t.table_name = 'dim_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dim_user', 'user_name', '用户名', 'varchar', 'varchar(64)', 64, 0, 0, 2 FROM meta_table t WHERE t.table_name = 'dim_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dim_user', 'gender', '性别', 'varchar', 'varchar(10)', 10, 1, 0, 3 FROM meta_table t WHERE t.table_name = 'dim_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dim_user', 'age', '年龄', 'int', 'integer', 10, 1, 0, 4 FROM meta_table t WHERE t.table_name = 'dim_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dim_user', 'city', '城市', 'varchar', 'varchar(64)', 64, 1, 0, 5 FROM meta_table t WHERE t.table_name = 'dim_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dim_user', 'register_time', '注册时间', 'timestamp', 'timestamp', 0, 0, 0, 6 FROM meta_table t WHERE t.table_name = 'dim_user' AND t.tenant_id = 1
UNION ALL
SELECT 1, 2, t.id, 'dim_user', 'user_level', '用户等级', 'varchar', 'varchar(32)', 32, 1, 0, 7 FROM meta_table t WHERE t.table_name = 'dim_user' AND t.tenant_id = 1;

-- ==========================================
-- 4. 数据质量 - 任务
-- ==========================================
DELETE FROM quality_task WHERE tenant_id = 1;
INSERT INTO quality_task (tenant_id, task_name, task_code, rule_ids, schedule_cron, status, last_execute_time, create_by) VALUES
(1, '每日数据质量巡检', 'daily_quality_check', '1,2,3,4', '0 0 2 * * ?', 'RUNNING', '2024-01-15 02:00:00', 1),
(1, '用户数据完整性检查', 'user_data_integrity', '1,5', '0 30 1 * * ?', 'RUNNING', '2024-01-15 01:30:00', 1),
(1, '订单数据准确性校验', 'order_data_accuracy', '2,6', '0 0 3 * * ?', 'RUNNING', '2024-01-15 03:00:00', 1),
(1, '日志数据时效监控', 'log_timeliness', '7', '0 */30 * * * ?', 'RUNNING', '2024-01-15 10:30:00', 1),
(1, '主键唯一性检查', 'pk_uniqueness_check', '4,8', '0 0 4 * * ?', 'STOPPED', '2024-01-14 04:00:00', 1);

-- ==========================================
-- 5. BI报表 - 图表
-- ==========================================
DELETE FROM bi_chart WHERE tenant_id = 1;
INSERT INTO bi_chart (tenant_id, chart_name, chart_code, chart_type, description, create_by) VALUES
(1, '销售趋势图', 'sales_trend', 'line', '近30天销售额趋势分析', 1),
(1, '用户增长柱状图', 'user_growth_bar', 'bar', '月度新增用户统计', 1),
(1, '订单状态饼图', 'order_status_pie', 'pie', '订单状态分布占比', 1),
(1, '地域分布热力图', 'region_distribution', 'map', '用户地域分布热力图', 1),
(1, '转化率漏斗图', 'conversion_funnel', 'funnel', '用户转化漏斗分析', 1),
(1, '实时数据仪表盘', 'realtime_gauge', 'gauge', '实时在线人数仪表盘', 1),
(1, '品类销售雷达图', 'category_radar', 'radar', '各品类销售能力雷达图', 1),
(1, '库存散点图', 'inventory_scatter', 'scatter', '库存周转率散点分析', 1);

-- ==========================================
-- 6. 数据资产分类
-- ==========================================
DELETE FROM catalog_category WHERE tenant_id = 1;
INSERT INTO catalog_category (tenant_id, category_name, category_code, parent_id, sort_order, description, icon) VALUES
(1, '业务数据', 'business_data', 0, 1, '核心业务数据表', 'Folder'),
(1, '用户数据', 'user_data', 0, 2, '用户相关数据表', 'User'),
(1, '日志数据', 'log_data', 0, 3, '日志相关数据表', 'Document'),
(1, '报表数据', 'report_data', 0, 4, '报表汇总数据', 'DataLine'),
(1, '画像数据', 'profile_data', 0, 5, '用户画像标签数据', 'Avatar');

-- ==========================================
-- 7. 数据资产目录
-- ==========================================
DELETE FROM catalog_asset WHERE tenant_id = 1;
INSERT INTO catalog_asset (tenant_id, category_id, asset_name, asset_code, asset_type, datasource_id, schema_name, table_name, description, owner, tags, status, visit_count) VALUES
(1, 1, '系统用户信息表', 'sys_user_asset', 'TABLE', 1, 'public', 'sys_user', '系统用户基础信息表，包含所有平台用户的账号信息', '张三', '核心表,用户数据,基础数据', 'PUBLISHED', 1256),
(1, 1, '订单明细事实表', 'dwd_order_detail_asset', 'TABLE', 2, 'public', 'dwd_order_detail', '数据仓库DWD层订单明细事实表，粒度为订单商品明细', '李四', '事实表,订单,核心数据,DWD', 'PUBLISHED', 3589),
(1, 1, '用户维度表', 'dim_user_asset', 'TABLE', 2, 'public', 'dim_user', '数据仓库DIM层用户维度表，包含用户属性信息', '李四', '维度表,用户,DIM', 'PUBLISHED', 2145),
(1, 5, '用户基础画像', 'user_profile_base_asset', 'TABLE', 3, 'public', 'user_profile_base', '用户基础画像表，包含人口属性、消费等级等基础标签', '王五', '用户画像,标签,基础画像', 'PUBLISHED', 892),
(1, 5, '用户行为画像', 'user_profile_behavior_asset', 'TABLE', 3, 'public', 'user_profile_behavior', '用户行为画像表，包含浏览、购买、收藏等行为标签', '王五', '用户画像,行为标签,高级画像', 'PUBLISHED', 756),
(1, 3, '访问日志表', 'access_log_asset', 'TABLE', 4, 'public', 'access_log', 'Web应用访问日志，记录所有用户访问请求', '赵六', '日志,访问日志,运维', 'PUBLISHED', 423),
(1, 4, '销售日汇总表', 'dws_sales_daily_asset', 'TABLE', 2, 'public', 'dws_sales_daily', '数据仓库DWS层每日销售汇总表', '李四', '汇总表,销售,DWS', 'PUBLISHED', 1876),
(1, 4, '营收报表', 'ads_revenue_report_asset', 'TABLE', 2, 'public', 'ads_revenue_report', '数据仓库ADS层营收报表，面向业务的最终报表', '李四', '报表,营收,ADS', 'PUBLISHED', 2341),
(1, 1, '商品维度表', 'dim_product_asset', 'TABLE', 2, 'public', 'dim_product', '数据仓库DIM层商品维度表，包含商品属性信息', '李四', '维度表,商品,DIM', 'PUBLISHED', 1634),
(1, 3, 'API调用日志', 'api_call_log_asset', 'TABLE', 4, 'public', 'api_call_log', 'API接口调用日志，记录所有接口调用情况', '赵六', '日志,API,运维', 'PUBLISHED', 287);

-- ==========================================
-- 8. 质量报告
-- ==========================================
DELETE FROM quality_report WHERE tenant_id = 1;
INSERT INTO quality_report (tenant_id, report_name, task_id, report_date, total_rules, passed_rules, warning_rules, failed_rules, overall_score, create_by) VALUES
(1, '2024-01-15 每日质量巡检报告', 1, '2024-01-15 02:30:00', 8, 6, 1, 1, 92.50, 1),
(1, '2024-01-14 每日质量巡检报告', 1, '2024-01-14 02:30:00', 8, 7, 0, 1, 95.00, 1),
(1, '2024-01-13 每日质量巡检报告', 1, '2024-01-13 02:30:00', 8, 7, 1, 0, 96.50, 1),
(1, '2024-01-12 每日质量巡检报告', 1, '2024-01-12 02:30:00', 8, 8, 0, 0, 100.00, 1),
(1, '2024-01-11 每日质量巡检报告', 1, '2024-01-11 02:30:00', 8, 6, 2, 0, 93.00, 1);

-- ==========================================
-- 9. 更新所有业务表为租户1
-- ==========================================
UPDATE data_source SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE meta_database SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE meta_table SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE meta_column SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE quality_rule SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE quality_task SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE quality_report SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE etl_pipeline SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE bi_dashboard SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE bi_chart SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE catalog_category SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE catalog_asset SET tenant_id = 1 WHERE tenant_id = 0;
UPDATE scheduler_job SET tenant_id = 1 WHERE tenant_id = 0;
