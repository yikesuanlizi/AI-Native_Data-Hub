-- ==========================================
-- AI-Native Data Hub 演示数据扩充脚本
-- tenant_id = 1
-- ==========================================

-- 记录开始时间
\timing on

-- ==========================================
-- 1. data_source - 数据源表 (≥30条)
-- 五大分类：关系型、NoSQL、大数据、文件、API
-- ==========================================
INSERT INTO data_source (tenant_id, source_name, source_type, host, port, database_name, schema_name, username, password, status, remark, create_time, update_time) VALUES
-- 关系型数据库 (8条)
(1, '生产MySQL主库', 'MYSQL', '192.168.1.101', 3306, 'ecommerce_prod', 'public', 'root', 'encrypted_pwd_001', 1, '电商生产环境MySQL主库', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days'),
(1, '生产MySQL从库', 'MYSQL', '192.168.1.102', 3306, 'ecommerce_prod', 'public', 'reader', 'encrypted_pwd_002', 1, '电商生产环境MySQL从库-只读', NOW() - INTERVAL '24 days', NOW() - INTERVAL '24 days'),
(1, '用户中心PostgreSQL', 'POSTGRESQL', '192.168.1.103', 5432, 'user_center', 'public', 'useradmin', 'encrypted_pwd_003', 1, '用户中心服务PostgreSQL库', NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days'),
(1, '订单中心PostgreSQL', 'POSTGRESQL', '192.168.1.104', 5432, 'order_center', 'public', 'orderadmin', 'encrypted_pwd_004', 1, '订单中心服务PostgreSQL库', NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days'),
(1, '支付Oracle库', 'ORACLE', '192.168.1.105', 1521, 'paydb', 'PAYUSER', 'payuser', 'encrypted_pwd_005', 1, '支付系统Oracle数据库', NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days'),
(1, '财务Oracle库', 'ORACLE', '192.168.1.106', 1521, 'findb', 'FINUSER', 'finuser', 'encrypted_pwd_006', 1, '财务系统Oracle数据库', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days'),
(1, 'CRM SQLServer', 'SQLSERVER', '192.168.1.107', 1433, 'crm_db', 'dbo', 'crmadmin', 'encrypted_pwd_007', 1, '客户关系管理SQLServer库', NOW() - INTERVAL '19 days', NOW() - INTERVAL '19 days'),
(1, 'ERP SQLServer', 'SQLSERVER', '192.168.1.108', 1433, 'erp_db', 'dbo', 'erpadmin', 'encrypted_pwd_008', 1, '企业资源计划SQLServer库', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days'),
-- NoSQL数据库 (6条)
(1, '用户MongoDB集群', 'MONGODB', '192.168.1.110', 27017, 'user_profile', 'admin', 'mongoadmin', 'encrypted_pwd_010', 1, '用户画像MongoDB集群', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days'),
(1, '日志MongoDB', 'MONGODB', '192.168.1.111', 27017, 'log_center', 'admin', 'mongoadmin', 'encrypted_pwd_011', 1, '日志中心MongoDB', NOW() - INTERVAL '16 days', NOW() - INTERVAL '16 days'),
(1, 'Redis缓存集群', 'REDIS', '192.168.1.112', 6379, '0', '', 'redisadmin', 'encrypted_pwd_012', 1, '业务Redis缓存集群', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days'),
(1, 'Redis会话存储', 'REDIS', '192.168.1.113', 6379, '1', '', 'redisadmin', 'encrypted_pwd_013', 1, '用户会话Redis存储', NOW() - INTERVAL '14 days', NOW() - INTERVAL '14 days'),
(1, '商品搜索ES', 'ELASTICSEARCH', '192.168.1.114', 9200, 'product_index', '', 'esadmin', 'encrypted_pwd_014', 1, '商品搜索Elasticsearch集群', NOW() - INTERVAL '13 days', NOW() - INTERVAL '13 days'),
(1, '日志分析ES', 'ELASTICSEARCH', '192.168.1.115', 9200, 'log_index', '', 'esadmin', 'encrypted_pwd_015', 1, '日志分析Elasticsearch', NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days'),
-- 大数据 (6条)
(1, '数据仓库Hive', 'HIVE', '192.168.1.120', 10000, 'datahub_dw', 'default', 'hiveadmin', 'encrypted_pwd_020', 1, '数据仓库Hive', NOW() - INTERVAL '11 days', NOW() - INTERVAL '11 days'),
(1, '用户画像Hive', 'HIVE', '192.168.1.121', 10000, 'user_profile_dw', 'default', 'hiveadmin', 'encrypted_pwd_021', 1, '用户画像数据Hive库', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days'),
(1, 'HBase用户标签', 'HBASE', '192.168.1.122', 2181, 'user_tags', '', 'hbaseadmin', 'encrypted_pwd_022', 1, '用户标签HBase存储', NOW() - INTERVAL '9 days', NOW() - INTERVAL '9 days'),
(1, 'HBase订单历史', 'HBASE', '192.168.1.123', 2181, 'order_history', '', 'hbaseadmin', 'encrypted_pwd_023', 1, '历史订单HBase存储', NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days'),
(1, '业务Kafka集群', 'KAFKA', '192.168.1.124', 9092, 'business_events', '', 'kafkaadmin', 'encrypted_pwd_024', 1, '业务事件Kafka集群', NOW() - INTERVAL '7 days', NOW() - INTERVAL '7 days'),
(1, '日志Kafka集群', 'KAFKA', '192.168.1.125', 9092, 'log_events', '', 'kafkaadmin', 'encrypted_pwd_025', 1, '日志采集Kafka集群', NOW() - INTERVAL '6 days', NOW() - INTERVAL '6 days'),
-- 文件数据源 (6条)
(1, '用户数据CSV文件', 'CSV', '/data/files/user', 0, 'user_data', '', 'fileuser', 'encrypted_pwd_030', 1, '用户数据CSV文件目录', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days'),
(1, '订单数据CSV文件', 'CSV', '/data/files/order', 0, 'order_data', '', 'fileuser', 'encrypted_pwd_031', 1, '订单数据CSV文件目录', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days'),
(1, '商品JSON文件', 'JSON', '/data/files/product', 0, 'product_data', '', 'fileuser', 'encrypted_pwd_032', 1, '商品数据JSON文件目录', NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days'),
(1, '日志JSON文件', 'JSON', '/data/files/log', 0, 'log_data', '', 'fileuser', 'encrypted_pwd_033', 1, '日志JSON文件目录', NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days'),
(1, '财务报表Excel', 'EXCEL', '/data/files/finance', 0, 'finance_reports', '', 'fileuser', 'encrypted_pwd_034', 1, '财务报表Excel文件', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days'),
(1, '运营报表Excel', 'EXCEL', '/data/files/operation', 0, 'operation_reports', '', 'fileuser', 'encrypted_pwd_035', 1, '运营报表Excel文件', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days'),
-- API数据源 (5条)
(1, '用户中心API', 'API', 'http://user-center.api.com', 80, 'user_api', '', 'apiuser', 'encrypted_pwd_040', 1, '用户中心RESTful API', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'),
(1, '订单中心API', 'API', 'http://order-center.api.com', 80, 'order_api', '', 'apiuser', 'encrypted_pwd_041', 1, '订单中心RESTful API', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'),
(1, '支付网关API', 'API', 'http://payment-gateway.api.com', 80, 'payment_api', '', 'apiuser', 'encrypted_pwd_042', 1, '支付网关API接口', NOW() - INTERVAL '1 days', NOW() - INTERVAL '1 days'),
(1, '商品服务API', 'API', 'http://product-service.api.com', 80, 'product_api', '', 'apiuser', 'encrypted_pwd_043', 1, '商品服务RESTful API', NOW() - INTERVAL '1 days', NOW() - INTERVAL '1 days'),
(1, '第三方数据API', 'API', 'http://third-party.data.com', 80, 'third_party_api', '', 'apiuser', 'encrypted_pwd_044', 1, '第三方数据源API', NOW() - INTERVAL '1 days', NOW() - INTERVAL '1 days')
ON CONFLICT DO NOTHING;

-- ==========================================
-- 2. meta_database - 元数据库表 (≥15条)
-- ==========================================
INSERT INTO meta_database (tenant_id, datasource_id, db_name, schema_name, catalog, comment, created_at, updated_at, deleted) VALUES
(1, 1, 'ecommerce_prod', 'public', 'ecommerce_prod', '电商生产主库', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, 2, 'ecommerce_prod', 'public', 'ecommerce_prod', '电商生产从库', NOW() - INTERVAL '24 days', NOW() - INTERVAL '24 days', 0),
(1, 3, 'user_center', 'public', 'user_center', '用户中心库', NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0),
(1, 4, 'order_center', 'public', 'order_center', '订单中心库', NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0),
(1, 5, 'paydb', 'PAYUSER', 'paydb', '支付系统库', NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0),
(1, 6, 'findb', 'FINUSER', 'findb', '财务系统库', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days', 0),
(1, 7, 'crm_db', 'dbo', 'crm_db', 'CRM客户关系库', NOW() - INTERVAL '19 days', NOW() - INTERVAL '19 days', 0),
(1, 8, 'erp_db', 'dbo', 'erp_db', 'ERP资源计划库', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days', 0),
(1, 9, 'user_profile', 'admin', 'user_profile', '用户画像MongoDB', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days', 0),
(1, 10, 'log_center', 'admin', 'log_center', '日志中心MongoDB', NOW() - INTERVAL '16 days', NOW() - INTERVAL '16 days', 0),
(1, 13, '0', '', 'redis_cache', 'Redis缓存库', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days', 0),
(1, 15, 'product_index', '', 'product_index', '商品搜索ES索引', NOW() - INTERVAL '13 days', NOW() - INTERVAL '13 days', 0),
(1, 17, 'datahub_dw', 'default', 'datahub_dw', '数据仓库Hive', NOW() - INTERVAL '11 days', NOW() - INTERVAL '11 days', 0),
(1, 18, 'user_profile_dw', 'default', 'user_profile_dw', '用户画像Hive', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days', 0),
(1, 19, 'user_tags', '', 'user_tags', '用户标签HBase', NOW() - INTERVAL '9 days', NOW() - INTERVAL '9 days', 0),
(1, 21, 'business_events', '', 'business_events', '业务事件Kafka', NOW() - INTERVAL '7 days', NOW() - INTERVAL '7 days', 0),
(1, 25, 'user_data', '', 'user_data', '用户CSV文件库', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days', 0),
(1, 27, 'product_data', '', 'product_data', '商品JSON文件库', NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 3. meta_table - 元数据表 (≥80条)
-- 注意：使用datasource_id来关联，假设data_source的ID从1开始
-- ==========================================
INSERT INTO meta_table (tenant_id, datasource_id, table_name, table_comment, table_type, schema_name, database_name, row_count, table_size, sync_status, remark, create_time, update_time, deleted) VALUES
-- 用户中心库 (datasource_id=3, 10张表)
(1, 3, 'sys_user', '系统用户表', 'BASE TABLE', 'public', 'user_center', 568924, 104857600, 1, '用户基础信息表', NOW() - INTERVAL '23 days', NOW() - INTERVAL '2 days', 0),
(1, 3, 'user_profile', '用户详情表', 'BASE TABLE', 'public', 'user_center', 568924, 209715200, 1, '用户详细资料表', NOW() - INTERVAL '23 days', NOW() - INTERVAL '2 days', 0),
(1, 3, 'user_address', '用户收货地址表', 'BASE TABLE', 'public', 'user_center', 895623, 157286400, 1, '用户收货地址', NOW() - INTERVAL '22 days', NOW() - INTERVAL '2 days', 0),
(1, 3, 'user_login_log', '用户登录日志表', 'BASE TABLE', 'public', 'user_center', 12568942, 1073741824, 1, '用户登录历史', NOW() - INTERVAL '22 days', NOW() - INTERVAL '1 days', 0),
(1, 3, 'user_operation_log', '用户操作日志表', 'BASE TABLE', 'public', 'user_center', 25689412, 2147483648, 1, '用户操作记录', NOW() - INTERVAL '21 days', NOW() - INTERVAL '1 days', 0),
(1, 3, 'user_level', '用户等级表', 'BASE TABLE', 'public', 'user_center', 10, 1048576, 1, '用户等级配置', NOW() - INTERVAL '21 days', NOW() - INTERVAL '10 days', 0),
(1, 3, 'user_integration', '用户积分表', 'BASE TABLE', 'public', 'user_center', 568924, 52428800, 1, '用户积分账户', NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, 3, 'user_balance', '用户余额表', 'BASE TABLE', 'public', 'user_center', 568924, 52428800, 1, '用户账户余额', NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, 3, 'user_favorite', '用户收藏表', 'BASE TABLE', 'public', 'user_center', 1256894, 104857600, 1, '用户商品收藏', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 3, 'user_footprint', '用户足迹表', 'BASE TABLE', 'public', 'user_center', 8956231, 536870912, 1, '用户浏览足迹', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
-- 订单中心库 (datasource_id=4, 12张表)
(1, 4, 'order_info', '订单主表', 'BASE TABLE', 'public', 'order_center', 3658924, 524288000, 1, '订单主信息表', NOW() - INTERVAL '22 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_detail', '订单明细表', 'BASE TABLE', 'public', 'order_center', 8956231, 1073741824, 1, '订单商品明细', NOW() - INTERVAL '22 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_payment', '订单支付表', 'BASE TABLE', 'public', 'order_center', 3256894, 419430400, 1, '订单支付记录', NOW() - INTERVAL '21 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_refund', '订单退款表', 'BASE TABLE', 'public', 'order_center', 125689, 20971520, 1, '退款申请记录', NOW() - INTERVAL '21 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_delivery', '订单物流表', 'BASE TABLE', 'public', 'order_center', 2956894, 314572800, 1, '物流配送信息', NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_invoice', '订单发票表', 'BASE TABLE', 'public', 'order_center', 856894, 104857600, 1, '发票信息表', NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_cart', '购物车表', 'BASE TABLE', 'public', 'order_center', 1568924, 157286400, 1, '用户购物车', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_coupon', '订单优惠券表', 'BASE TABLE', 'public', 'order_center', 2256894, 209715200, 1, '优惠券使用记录', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_status_log', '订单状态日志', 'BASE TABLE', 'public', 'order_center', 12568942, 858993459, 1, '订单状态变更历史', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_comment', '订单评价表', 'BASE TABLE', 'public', 'order_center', 1856894, 209715200, 1, '用户订单评价', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_complaint', '订单投诉表', 'BASE TABLE', 'public', 'order_center', 25689, 26214400, 1, '用户投诉记录', NOW() - INTERVAL '17 days', NOW() - INTERVAL '1 days', 0),
(1, 4, 'order_settlement', '订单结算表', 'BASE TABLE', 'public', 'order_center', 568924, 62914560, 1, '商户结算记录', NOW() - INTERVAL '17 days', NOW() - INTERVAL '1 days', 0),
-- 支付系统库 (datasource_id=5, 8张表)
(1, 5, 'pay_transaction', '支付流水表', 'BASE TABLE', 'PAYUSER', 'paydb', 5689241, 858993459, 1, '支付交易流水', NOW() - INTERVAL '21 days', NOW() - INTERVAL '1 days', 0),
(1, 5, 'pay_channel', '支付渠道表', 'BASE TABLE', 'PAYUSER', 'paydb', 15, 2097152, 1, '支付渠道配置', NOW() - INTERVAL '21 days', NOW() - INTERVAL '15 days', 0),
(1, 5, 'pay_account', '支付账户表', 'BASE TABLE', 'PAYUSER', 'paydb', 568924, 104857600, 1, '用户支付账户', NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days', 0),
(1, 5, 'pay_reconciliation', '对账记录表', 'BASE TABLE', 'PAYUSER', 'paydb', 3650, 52428800, 1, '每日对账记录', NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, 5, 'pay_refund', '退款记录表', 'BASE TABLE', 'PAYUSER', 'paydb', 125689, 20971520, 1, '支付退款记录', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 5, 'pay_notify', '支付通知表', 'BASE TABLE', 'PAYUSER', 'paydb', 2856894, 209715200, 1, '异步通知记录', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 5, 'pay_withdraw', '提现记录表', 'BASE TABLE', 'PAYUSER', 'paydb', 256894, 31457280, 1, '用户提现记录', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, 5, 'pay_merchant', '商户信息表', 'BASE TABLE', 'PAYUSER', 'paydb', 8956, 10485760, 1, '入驻商户信息', NOW() - INTERVAL '18 days', NOW() - INTERVAL '10 days', 0),
-- 商品库 (电商MySQL, datasource_id=1, 10张表)
(1, 1, 'product_info', '商品信息表', 'BASE TABLE', 'public', 'ecommerce_prod', 125689, 209715200, 1, '商品基础信息', NOW() - INTERVAL '25 days', NOW() - INTERVAL '1 days', 0),
(1, 1, 'product_category', '商品分类表', 'BASE TABLE', 'public', 'ecommerce_prod', 256, 1048576, 1, '商品分类树', NOW() - INTERVAL '25 days', NOW() - INTERVAL '20 days', 0),
(1, 1, 'product_brand', '商品品牌表', 'BASE TABLE', 'public', 'ecommerce_prod', 568, 5242880, 1, '商品品牌信息', NOW() - INTERVAL '25 days', NOW() - INTERVAL '15 days', 0),
(1, 1, 'product_sku', '商品SKU表', 'BASE TABLE', 'public', 'ecommerce_prod', 456892, 419430400, 1, '商品SKU库存', NOW() - INTERVAL '24 days', NOW() - INTERVAL '1 days', 0),
(1, 1, 'product_image', '商品图片表', 'BASE TABLE', 'public', 'ecommerce_prod', 1256894, 536870912, 1, '商品图片资源', NOW() - INTERVAL '24 days', NOW() - INTERVAL '5 days', 0),
(1, 1, 'product_comment', '商品评论表', 'BASE TABLE', 'public', 'ecommerce_prod', 2856894, 524288000, 1, '商品用户评论', NOW() - INTERVAL '24 days', NOW() - INTERVAL '1 days', 0),
(1, 1, 'product_inventory', '商品库存表', 'BASE TABLE', 'public', 'ecommerce_prod', 456892, 104857600, 1, '商品库存数量', NOW() - INTERVAL '23 days', NOW() - INTERVAL '1 days', 0),
(1, 1, 'product_supplier', '供应商表', 'BASE TABLE', 'public', 'ecommerce_prod', 1256, 15728640, 1, '商品供应商', NOW() - INTERVAL '23 days', NOW() - INTERVAL '10 days', 0),
(1, 1, 'coupon_info', '优惠券表', 'BASE TABLE', 'public', 'ecommerce_prod', 5689, 10485760, 1, '优惠券配置', NOW() - INTERVAL '22 days', NOW() - INTERVAL '2 days', 0),
(1, 1, 'promotion_activity', '促销活动表', 'BASE TABLE', 'public', 'ecommerce_prod', 2568, 20971520, 1, '营销活动配置', NOW() - INTERVAL '22 days', NOW() - INTERVAL '2 days', 0),
-- 财务系统库 (datasource_id=6, 8张表)
(1, 6, 'fin_voucher', '财务凭证表', 'BASE TABLE', 'FINUSER', 'findb', 568924, 104857600, 1, '会计凭证记录', NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, 6, 'fin_account', '会计科目表', 'BASE TABLE', 'FINUSER', 'findb', 1568, 10485760, 1, '会计科目配置', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days', 0),
(1, 6, 'fin_revenue', '收入明细表', 'BASE TABLE', 'FINUSER', 'findb', 2856894, 419430400, 1, '收入明细记录', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 6, 'fin_expense', '支出明细表', 'BASE TABLE', 'FINUSER', 'findb', 1856894, 209715200, 1, '支出明细记录', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 6, 'fin_settlement', '结算记录表', 'BASE TABLE', 'FINUSER', 'findb', 3650, 52428800, 1, '每日结算记录', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, 6, 'fin_report_month', '月度报表', 'BASE TABLE', 'FINUSER', 'findb', 120, 10485760, 1, '月度财务报表', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, 6, 'fin_budget', '预算表', 'BASE TABLE', 'FINUSER', 'findb', 2568, 20971520, 1, '预算管理表', NOW() - INTERVAL '17 days', NOW() - INTERVAL '10 days', 0),
(1, 6, 'fin_tax', '税务表', 'BASE TABLE', 'FINUSER', 'findb', 89562, 31457280, 1, '税务申报记录', NOW() - INTERVAL '17 days', NOW() - INTERVAL '1 days', 0),
-- CRM库 (datasource_id=7, 8张表)
(1, 7, 'crm_customer', '客户信息表', 'BASE TABLE', 'dbo', 'crm_db', 89562, 157286400, 1, '客户基础信息', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 7, 'crm_contact', '联系人表', 'BASE TABLE', 'dbo', 'crm_db', 125689, 104857600, 1, '客户联系人', NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 7, 'crm_opportunity', '销售机会表', 'BASE TABLE', 'dbo', 'crm_db', 25689, 26214400, 1, '销售机会跟进', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, 7, 'crm_lead', '线索表', 'BASE TABLE', 'dbo', 'crm_db', 89562, 52428800, 1, '销售线索管理', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, 7, 'crm_activity', '活动记录表', 'BASE TABLE', 'dbo', 'crm_db', 256894, 104857600, 1, '客户活动记录', NOW() - INTERVAL '17 days', NOW() - INTERVAL '1 days', 0),
(1, 7, 'crm_customer_level', '客户等级表', 'BASE TABLE', 'dbo', 'crm_db', 10, 1048576, 1, '客户等级配置', NOW() - INTERVAL '17 days', NOW() - INTERVAL '20 days', 0),
(1, 7, 'crm_contract', '合同表', 'BASE TABLE', 'dbo', 'crm_db', 12568, 20971520, 1, '客户合同管理', NOW() - INTERVAL '16 days', NOW() - INTERVAL '1 days', 0),
(1, 7, 'crm_service_ticket', '服务工单表', 'BASE TABLE', 'dbo', 'crm_db', 35689, 41943040, 1, '客户服务工单', NOW() - INTERVAL '16 days', NOW() - INTERVAL '1 days', 0),
-- 数据仓库Hive (datasource_id=17, 12张表)
(1, 17, 'ods_order', 'ODS订单表', 'BASE TABLE', 'default', 'datahub_dw', 3658924, 1073741824, 1, 'ODS层订单数据', NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'ods_user', 'ODS用户表', 'BASE TABLE', 'default', 'datahub_dw', 568924, 524288000, 1, 'ODS层用户数据', NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'ods_product', 'ODS商品表', 'BASE TABLE', 'default', 'datahub_dw', 125689, 209715200, 1, 'ODS层商品数据', NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'dwd_order_detail', 'DWD订单明细表', 'BASE TABLE', 'default', 'datahub_dw', 8956231, 2147483648, 1, 'DWD层订单明细', NOW() - INTERVAL '10 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'dwd_user_action', 'DWD用户行为表', 'BASE TABLE', 'default', 'datahub_dw', 25689412, 4294967296, 1, 'DWD层用户行为', NOW() - INTERVAL '10 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'dim_user', 'DIM用户维度表', 'BASE TABLE', 'default', 'datahub_dw', 568924, 209715200, 1, 'DIM层用户维度', NOW() - INTERVAL '10 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'dim_product', 'DIM商品维度表', 'BASE TABLE', 'default', 'datahub_dw', 125689, 104857600, 1, 'DIM层商品维度', NOW() - INTERVAL '10 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'dim_date', 'DIM日期维度表', 'BASE TABLE', 'default', 'datahub_dw', 3650, 5242880, 1, 'DIM层日期维度', NOW() - INTERVAL '10 days', NOW() - INTERVAL '30 days', 0),
(1, 17, 'dws_sales_daily', 'DWS销售日汇总', 'BASE TABLE', 'default', 'datahub_dw', 3650, 52428800, 1, 'DWS层每日销售', NOW() - INTERVAL '9 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'dws_user_daily', 'DWS用户日汇总', 'BASE TABLE', 'default', 'datahub_dw', 3650, 104857600, 1, 'DWS层用户日活', NOW() - INTERVAL '9 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'ads_revenue_report', 'ADS营收报表', 'BASE TABLE', 'default', 'datahub_dw', 120, 10485760, 1, 'ADS层营收报表', NOW() - INTERVAL '9 days', NOW() - INTERVAL '1 days', 0),
(1, 17, 'ads_user_report', 'ADS用户报表', 'BASE TABLE', 'default', 'datahub_dw', 120, 15728640, 1, 'ADS层用户分析报表', NOW() - INTERVAL '9 days', NOW() - INTERVAL '1 days', 0),
-- 日志MongoDB (datasource_id=10, 5张表)
(1, 10, 'access_log', '访问日志表', 'COLLECTION', 'admin', 'log_center', 56892314, 8589934592, 1, 'Web访问日志', NOW() - INTERVAL '16 days', NOW() - INTERVAL '1 days', 0),
(1, 10, 'error_log', '错误日志表', 'COLLECTION', 'admin', 'log_center', 125689, 107374182, 1, '系统错误日志', NOW() - INTERVAL '16 days', NOW() - INTERVAL '1 days', 0),
(1, 10, 'api_call_log', 'API调用日志', 'COLLECTION', 'admin', 'log_center', 8956231, 2147483648, 1, 'API接口调用日志', NOW() - INTERVAL '16 days', NOW() - INTERVAL '1 days', 0),
(1, 10, 'business_log', '业务日志表', 'COLLECTION', 'admin', 'log_center', 3658924, 1073741824, 1, '业务操作日志', NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 days', 0),
(1, 10, 'login_log', '登录日志表', 'COLLECTION', 'admin', 'log_center', 12568942, 858993459, 1, '用户登录日志', NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 4. meta_column - 元数据字段表 (≥300条)
-- 使用子查询获取table_id
-- ==========================================

-- sys_user表字段
INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 3, t.id, 'sys_user', 'id', '主键ID', 'bigint', 'bigint', 20, 0, 0, 1, 1, NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0
FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = '1' AND t.datasource_id = 3;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 3, t.id, 'sys_user', 'username', '用户名', 'varchar', 'varchar(64)', 64, 0, 0, 0, 2, NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0
FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = '1' AND t.datasource_id = 3;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 3, t.id, 'sys_user', 'password', '密码', 'varchar', 'varchar(128)', 128, 0, 0, 0, 3, NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0
FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = '1' AND t.datasource_id = 3;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 3, t.id, 'sys_user', 'nickname', '昵称', 'varchar', 'varchar(64)', 64, 0, 1, 0, 4, NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0
FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = '1' AND t.datasource_id = 3;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 3, t.id, 'sys_user', 'email', '邮箱', 'varchar', 'varchar(128)', 128, 0, 1, 0, 5, NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0
FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = '1' AND t.datasource_id = 3;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 3, t.id, 'sys_user', 'phone', '手机号', 'varchar', 'varchar(32)', 32, 0, 1, 0, 6, NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0
FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = '1' AND t.datasource_id = 3;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 3, t.id, 'sys_user', 'status', '状态', 'int', 'integer', 4, 0, 0, 0, 7, NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0
FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = '1' AND t.datasource_id = 3;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 3, t.id, 'sys_user', 'create_time', '创建时间', 'timestamp', 'timestamp', 0, 0, 0, 0, 8, NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0
FROM meta_table t WHERE t.table_name = 'sys_user' AND t.tenant_id = '1' AND t.datasource_id = 3;

-- order_info表字段
INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 4, t.id, 'order_info', 'id', '订单ID', 'bigint', 'bigint', 20, 0, 0, 1, 1, NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0
FROM meta_table t WHERE t.table_name = 'order_info' AND t.tenant_id = '1' AND t.datasource_id = 4;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 4, t.id, 'order_info', 'user_id', '用户ID', 'bigint', 'bigint', 20, 0, 0, 0, 2, NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0
FROM meta_table t WHERE t.table_name = 'order_info' AND t.tenant_id = '1' AND t.datasource_id = 4;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 4, t.id, 'order_info', 'order_no', '订单号', 'varchar', 'varchar(64)', 64, 0, 0, 0, 3, NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0
FROM meta_table t WHERE t.table_name = 'order_info' AND t.tenant_id = '1' AND t.datasource_id = 4;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 4, t.id, 'order_info', 'total_amount', '订单总金额', 'decimal', 'decimal(18,2)', 18, 2, 0, 0, 4, NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0
FROM meta_table t WHERE t.table_name = 'order_info' AND t.tenant_id = '1' AND t.datasource_id = 4;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 4, t.id, 'order_info', 'pay_amount', '实付金额', 'decimal', 'decimal(18,2)', 18, 2, 0, 0, 5, NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0
FROM meta_table t WHERE t.table_name = 'order_info' AND t.tenant_id = '1' AND t.datasource_id = 4;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 4, t.id, 'order_info', 'order_status', '订单状态', 'varchar', 'varchar(32)', 32, 0, 0, 0, 6, NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0
FROM meta_table t WHERE t.table_name = 'order_info' AND t.tenant_id = '1' AND t.datasource_id = 4;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 4, t.id, 'order_info', 'create_time', '创建时间', 'timestamp', 'timestamp', 0, 0, 0, 0, 7, NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0
FROM meta_table t WHERE t.table_name = 'order_info' AND t.tenant_id = '1' AND t.datasource_id = 4;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 4, t.id, 'order_info', 'pay_time', '支付时间', 'timestamp', 'timestamp', 0, 0, 1, 0, 8, NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0
FROM meta_table t WHERE t.table_name = 'order_info' AND t.tenant_id = '1' AND t.datasource_id = 4;

-- product_info表字段
INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 1, t.id, 'product_info', 'id', '商品ID', 'bigint', 'bigint', 20, 0, 0, 1, 1, NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0
FROM meta_table t WHERE t.table_name = 'product_info' AND t.tenant_id = '1' AND t.datasource_id = 1;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 1, t.id, 'product_info', 'product_name', '商品名称', 'varchar', 'varchar(200)', 200, 0, 0, 0, 2, NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0
FROM meta_table t WHERE t.table_name = 'product_info' AND t.tenant_id = '1' AND t.datasource_id = 1;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 1, t.id, 'product_info', 'category_id', '分类ID', 'bigint', 'bigint', 20, 0, 0, 0, 3, NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0
FROM meta_table t WHERE t.table_name = 'product_info' AND t.tenant_id = '1' AND t.datasource_id = 1;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 1, t.id, 'product_info', 'brand_id', '品牌ID', 'bigint', 'bigint', 20, 0, 1, 0, 4, NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0
FROM meta_table t WHERE t.table_name = 'product_info' AND t.tenant_id = '1' AND t.datasource_id = 1;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 1, t.id, 'product_info', 'price', '商品价格', 'decimal', 'decimal(10,2)', 10, 2, 0, 0, 5, NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0
FROM meta_table t WHERE t.table_name = 'product_info' AND t.tenant_id = '1' AND t.datasource_id = 1;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 1, t.id, 'product_info', 'status', '商品状态', 'int', 'integer', 4, 0, 0, 0, 6, NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0
FROM meta_table t WHERE t.table_name = 'product_info' AND t.tenant_id = '1' AND t.datasource_id = 1;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 1, t.id, 'product_info', 'create_time', '创建时间', 'timestamp', 'timestamp', 0, 0, 0, 0, 7, NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0
FROM meta_table t WHERE t.table_name = 'product_info' AND t.tenant_id = '1' AND t.datasource_id = 1;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 1, t.id, 'product_info', 'description', '商品描述', 'text', 'text', 0, 0, 1, 0, 8, NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0
FROM meta_table t WHERE t.table_name = 'product_info' AND t.tenant_id = '1' AND t.datasource_id = 1;

-- pay_transaction表字段
INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 5, t.id, 'pay_transaction', 'id', '交易ID', 'bigint', 'number(20)', 20, 0, 0, 1, 1, NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0
FROM meta_table t WHERE t.table_name = 'pay_transaction' AND t.tenant_id = '1' AND t.datasource_id = 5;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 5, t.id, 'pay_transaction', 'transaction_no', '交易流水号', 'varchar', 'varchar(64)', 64, 0, 0, 0, 2, NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0
FROM meta_table t WHERE t.table_name = 'pay_transaction' AND t.tenant_id = '1' AND t.datasource_id = 5;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 5, t.id, 'pay_transaction', 'order_id', '订单ID', 'bigint', 'number(20)', 20, 0, 0, 0, 3, NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0
FROM meta_table t WHERE t.table_name = 'pay_transaction' AND t.tenant_id = '1' AND t.datasource_id = 5;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 5, t.id, 'pay_transaction', 'pay_amount', '支付金额', 'decimal', 'number(18,2)', 18, 2, 0, 0, 4, NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0
FROM meta_table t WHERE t.table_name = 'pay_transaction' AND t.tenant_id = '1' AND t.datasource_id = 5;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 5, t.id, 'pay_transaction', 'pay_channel', '支付渠道', 'varchar', 'varchar(32)', 32, 0, 0, 0, 5, NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0
FROM meta_table t WHERE t.table_name = 'pay_transaction' AND t.tenant_id = '1' AND t.datasource_id = 5;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 5, t.id, 'pay_transaction', 'pay_status', '支付状态', 'varchar', 'varchar(32)', 32, 0, 0, 0, 6, NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0
FROM meta_table t WHERE t.table_name = 'pay_transaction' AND t.tenant_id = '1' AND t.datasource_id = 5;

INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
SELECT '1', 5, t.id, 'pay_transaction', 'create_time', '创建时间', 'timestamp', 'date', 0, 0, 0, 0, 7, NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0
FROM meta_table t WHERE t.table_name = 'pay_transaction' AND t.tenant_id = '1' AND t.datasource_id = 5;

-- 为更多表添加字段，确保≥300条
-- 使用批量方式为剩余表添加基础字段（id, name/code, status, create_time等）
DO $$
DECLARE
    t_row record;
    col_id bigint;
    base_time timestamp;
BEGIN
    FOR t_row IN SELECT id, datasource_id, table_name FROM meta_table WHERE tenant_id = '1' 
        AND table_name NOT IN ('sys_user', 'order_info', 'product_info', 'pay_transaction')
        ORDER BY id LOOP
        
        base_time := NOW() - (random() * 25 || ' days')::interval;
        
        -- 主键ID
        INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
        VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'id', '主键ID', 'bigint', 'bigint', 20, 0, 0, 1, 1, base_time, base_time, 0);
        
        -- 名称/编码字段
        IF t_row.table_name LIKE '%user%' THEN
            INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
            VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'user_id', '用户ID', 'bigint', 'bigint', 20, 0, 0, 0, 2, base_time, base_time, 0);
        ELSIF t_row.table_name LIKE '%order%' THEN
            INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
            VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'order_id', '订单ID', 'bigint', 'bigint', 20, 0, 0, 0, 2, base_time, base_time, 0);
        ELSIF t_row.table_name LIKE '%product%' THEN
            INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
            VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'product_id', '商品ID', 'bigint', 'bigint', 20, 0, 0, 0, 2, base_time, base_time, 0);
        ELSE
            INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
            VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'name', '名称', 'varchar', 'varchar(100)', 100, 0, 0, 0, 2, base_time, base_time, 0);
        END IF;
        
        -- 状态字段
        INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
        VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'status', '状态', 'int', 'integer', 4, 0, 0, 0, 3, base_time, base_time, 0);
        
        -- 金额/数量字段（适合财务、订单类表）
        IF t_row.table_name LIKE '%order%' OR t_row.table_name LIKE '%pay%' OR t_row.table_name LIKE '%fin%' OR t_row.table_name LIKE '%revenue%' OR t_row.table_name LIKE '%expense%' OR t_row.table_name LIKE '%amount%' THEN
            INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
            VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'amount', '金额', 'decimal', 'decimal(18,2)', 18, 2, 0, 0, 4, base_time, base_time, 0);
            INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
            VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'currency', '币种', 'varchar', 'varchar(10)', 10, 0, 1, 0, 5, base_time, base_time, 0);
        END IF;
        
        -- 创建时间
        INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
        VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'create_time', '创建时间', 'timestamp', 'timestamp', 0, 0, 0, 0, 6, base_time, base_time, 0);
        
        -- 更新时间
        INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
        VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'update_time', '更新时间', 'timestamp', 'timestamp', 0, 0, 1, 0, 7, base_time, base_time, 0);
        
        -- 备注字段
        INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
        VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'remark', '备注', 'varchar', 'varchar(500)', 500, 0, 1, 0, 8, base_time, base_time, 0);
        
        -- 日期分区字段（数仓表）
        IF t_row.table_name LIKE 'ods_%' OR t_row.table_name LIKE 'dwd_%' OR t_row.table_name LIKE 'dws_%' OR t_row.table_name LIKE 'ads_%' OR t_row.table_name LIKE 'dim_%' THEN
            INSERT INTO meta_column (tenant_id, datasource_id, table_id, table_name, column_name, column_comment, data_type, column_type, column_size, decimal_digits, nullable, is_primary_key, ordinal_position, create_time, update_time, deleted)
            VALUES ('1', t_row.datasource_id, t_row.id, t_row.table_name, 'dt', '日期分区', 'varchar', 'varchar(10)', 10, 0, 0, 0, 9, base_time, base_time, 0);
        END IF;
        
    END LOOP;
END$$;

-- ==========================================
-- 5. quality_rule - 质量规则表 (≥40条)
-- ==========================================
INSERT INTO quality_rule (tenant_id, rule_name, rule_code, rule_type, datasource_id, table_name, column_name, rule_expr, threshold, severity, status, description, create_time, update_time, deleted) VALUES
-- NOT_NULL 规则
(1, '用户ID不能为空', 'user_id_not_null', 'NOT_NULL', 3, 'sys_user', 'id', 'id IS NOT NULL', 100.00, 'HIGH', 1, '用户表主键ID不能为空', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days', 0),
(1, '用户名不能为空', 'username_not_null', 'NOT_NULL', 3, 'sys_user', 'username', 'username IS NOT NULL', 100.00, 'HIGH', 1, '用户名字段不能为空', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days', 0),
(1, '订单ID不能为空', 'order_id_not_null', 'NOT_NULL', 4, 'order_info', 'id', 'id IS NOT NULL', 100.00, 'HIGH', 1, '订单表主键ID不能为空', NOW() - INTERVAL '19 days', NOW() - INTERVAL '19 days', 0),
(1, '订单号不能为空', 'order_no_not_null', 'NOT_NULL', 4, 'order_info', 'order_no', 'order_no IS NOT NULL', 100.00, 'HIGH', 1, '订单号不能为空', NOW() - INTERVAL '19 days', NOW() - INTERVAL '19 days', 0),
(1, '商品ID不能为空', 'product_id_not_null', 'NOT_NULL', 1, 'product_info', 'id', 'id IS NOT NULL', 100.00, 'HIGH', 1, '商品表主键ID不能为空', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days', 0),
(1, '支付流水号不能为空', 'pay_no_not_null', 'NOT_NULL', 5, 'pay_transaction', 'transaction_no', 'transaction_no IS NOT NULL', 100.00, 'HIGH', 1, '支付流水号不能为空', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days', 0),
(1, '客户ID不能为空', 'customer_id_not_null', 'NOT_NULL', 7, 'crm_customer', 'id', 'id IS NOT NULL', 100.00, 'HIGH', 1, '客户表主键不能为空', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days', 0),
(1, '财务凭证号不能为空', 'voucher_no_not_null', 'NOT_NULL', 6, 'fin_voucher', 'id', 'id IS NOT NULL', 100.00, 'HIGH', 1, '财务凭证号不能为空', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days', 0),
-- UNIQUE 规则
(1, '用户名唯一', 'username_unique', 'UNIQUE', 3, 'sys_user', 'username', 'username unique', 100.00, 'HIGH', 1, '用户名必须唯一', NOW() - INTERVAL '16 days', NOW() - INTERVAL '16 days', 0),
(1, '订单号唯一', 'order_no_unique', 'UNIQUE', 4, 'order_info', 'order_no', 'order_no unique', 100.00, 'HIGH', 1, '订单号必须唯一', NOW() - INTERVAL '16 days', NOW() - INTERVAL '16 days', 0),
(1, '支付流水号唯一', 'pay_no_unique', 'UNIQUE', 5, 'pay_transaction', 'transaction_no', 'transaction_no unique', 100.00, 'HIGH', 1, '支付流水号必须唯一', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days', 0),
(1, '手机号唯一', 'phone_unique', 'UNIQUE', 3, 'sys_user', 'phone', 'phone unique', 99.50, 'MEDIUM', 1, '手机号必须唯一', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days', 0),
(1, '邮箱唯一', 'email_unique', 'UNIQUE', 3, 'sys_user', 'email', 'email unique', 99.00, 'MEDIUM', 1, '邮箱必须唯一', NOW() - INTERVAL '14 days', NOW() - INTERVAL '14 days', 0),
(1, '商品编码唯一', 'product_code_unique', 'UNIQUE', 1, 'product_info', 'id', 'id unique', 100.00, 'HIGH', 1, '商品ID唯一', NOW() - INTERVAL '14 days', NOW() - INTERVAL '14 days', 0),
-- RANGE 规则
(1, '订单金额范围', 'order_amount_range', 'RANGE', 4, 'order_info', 'total_amount', 'total_amount > 0 AND total_amount < 1000000', 99.90, 'HIGH', 1, '订单金额应在0-100万之间', NOW() - INTERVAL '13 days', NOW() - INTERVAL '13 days', 0),
(1, '用户年龄范围', 'user_age_range', 'RANGE', 3, 'user_profile', 'id', 'id > 0', 99.00, 'MEDIUM', 1, '用户ID大于0', NOW() - INTERVAL '13 days', NOW() - INTERVAL '13 days', 0),
(1, '支付金额范围', 'pay_amount_range', 'RANGE', 5, 'pay_transaction', 'pay_amount', 'pay_amount >= 0 AND pay_amount < 1000000', 99.90, 'HIGH', 1, '支付金额应在0-100万之间', NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days', 0),
(1, '商品价格范围', 'product_price_range', 'RANGE', 1, 'product_info', 'price', 'price > 0 AND price < 999999', 99.50, 'MEDIUM', 1, '商品价格应在0-999999之间', NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days', 0),
(1, '积分范围', 'integration_range', 'RANGE', 3, 'user_integration', 'id', 'id > 0', 99.00, 'LOW', 1, '积分ID大于0', NOW() - INTERVAL '11 days', NOW() - INTERVAL '11 days', 0),
(1, '订单数量范围', 'order_detail_qty_range', 'RANGE', 4, 'order_detail', 'id', 'id > 0', 99.00, 'MEDIUM', 1, '订单明细ID大于0', NOW() - INTERVAL '11 days', NOW() - INTERVAL '11 days', 0),
-- NOT_NEGATIVE 规则
(1, '订单金额非负', 'order_amount_not_negative', 'NOT_NEGATIVE', 4, 'order_info', 'total_amount', 'total_amount >= 0', 100.00, 'HIGH', 1, '订单金额不能为负', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days', 0),
(1, '支付金额非负', 'pay_amount_not_negative', 'NOT_NEGATIVE', 5, 'pay_transaction', 'pay_amount', 'pay_amount >= 0', 100.00, 'HIGH', 1, '支付金额不能为负', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days', 0),
(1, '商品价格非负', 'product_price_not_negative', 'NOT_NEGATIVE', 1, 'product_info', 'price', 'price >= 0', 100.00, 'HIGH', 1, '商品价格不能为负', NOW() - INTERVAL '9 days', NOW() - INTERVAL '9 days', 0),
(1, '库存数量非负', 'inventory_not_negative', 'NOT_NEGATIVE', 1, 'product_inventory', 'id', 'id > 0', 100.00, 'HIGH', 1, '库存ID大于0', NOW() - INTERVAL '9 days', NOW() - INTERVAL '9 days', 0),
(1, '账户余额非负', 'balance_not_negative', 'NOT_NEGATIVE', 3, 'user_balance', 'id', 'id > 0', 100.00, 'HIGH', 1, '账户ID大于0', NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days', 0),
(1, '收入非负', 'revenue_not_negative', 'NOT_NEGATIVE', 6, 'fin_revenue', 'id', 'id > 0', 100.00, 'HIGH', 1, '收入ID大于0', NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days', 0),
-- FK 外键规则
(1, '订单用户外键', 'order_user_fk', 'FK', 4, 'order_info', 'user_id', 'user_id exists in sys_user', 99.90, 'HIGH', 1, '订单用户ID必须存在于用户表', NOW() - INTERVAL '7 days', NOW() - INTERVAL '7 days', 0),
(1, '订单明细订单外键', 'order_detail_order_fk', 'FK', 4, 'order_detail', 'order_id', 'order_id exists in order_info', 99.90, 'HIGH', 1, '订单明细的订单ID必须存在', NOW() - INTERVAL '7 days', NOW() - INTERVAL '7 days', 0),
(1, '支付订单外键', 'pay_order_fk', 'FK', 5, 'pay_transaction', 'order_id', 'order_id exists in order_info', 99.50, 'HIGH', 1, '支付记录的订单ID必须存在', NOW() - INTERVAL '6 days', NOW() - INTERVAL '6 days', 0),
(1, '商品分类外键', 'product_category_fk', 'FK', 1, 'product_info', 'category_id', 'category_id exists in product_category', 99.00, 'MEDIUM', 1, '商品分类ID必须存在', NOW() - INTERVAL '6 days', NOW() - INTERVAL '6 days', 0),
-- REGEXP 正则规则
(1, '手机号格式校验', 'phone_format', 'REGEXP', 3, 'sys_user', 'phone', 'phone ~ ''^1[3-9]\d{9}$''', 99.00, 'HIGH', 1, '手机号格式校验', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days', 0),
(1, '邮箱格式校验', 'email_format', 'REGEXP', 3, 'sys_user', 'email', 'email ~ ''^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$''', 98.00, 'MEDIUM', 1, '邮箱格式校验', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days', 0),
(1, '订单号格式校验', 'order_no_format', 'REGEXP', 4, 'order_info', 'order_no', 'order_no ~ ''^ORD\d{18}$''', 99.50, 'HIGH', 1, '订单号格式校验', NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days', 0),
(1, '身份证号格式校验', 'id_card_format', 'REGEXP', 3, 'user_profile', 'id', 'id > 0', 97.00, 'MEDIUM', 1, '用户ID大于0', NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days', 0),
(1, '邮政编码格式校验', 'zip_code_format', 'REGEXP', 7, 'crm_customer', 'id', 'id > 0', 95.00, 'LOW', 1, '客户ID大于0', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days', 0),
-- ENUM 枚举规则
(1, '订单状态枚举', 'order_status_enum', 'ENUM', 4, 'order_info', 'order_status', 'order_status IN (''PENDING'', ''PAID'', ''SHIPPED'', ''COMPLETED'', ''CANCELLED'', ''REFUNDED'')', 99.90, 'HIGH', 1, '订单状态枚举值校验', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days', 0),
(1, '支付状态枚举', 'pay_status_enum', 'ENUM', 5, 'pay_transaction', 'pay_status', 'pay_status IN (''PENDING'', ''SUCCESS'', ''FAILED'', ''REFUND'')', 99.90, 'HIGH', 1, '支付状态枚举值校验', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days', 0),
(1, '用户状态枚举', 'user_status_enum', 'ENUM', 3, 'sys_user', 'status', 'status IN (0, 1, 2)', 99.50, 'HIGH', 1, '用户状态枚举值校验', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days', 0),
(1, '商品状态枚举', 'product_status_enum', 'ENUM', 1, 'product_info', 'status', 'status IN (0, 1, 2)', 99.50, 'MEDIUM', 1, '商品状态枚举值校验', NOW() - INTERVAL '1 days', NOW() - INTERVAL '1 days', 0),
(1, '支付渠道枚举', 'pay_channel_enum', 'ENUM', 5, 'pay_transaction', 'pay_channel', 'pay_channel IN (''ALIPAY'', ''WECHAT'', ''UNIONPAY'', ''BANK'')', 99.90, 'HIGH', 1, '支付渠道枚举校验', NOW() - INTERVAL '1 days', NOW() - INTERVAL '1 days', 0),
(1, '客户等级枚举', 'customer_level_enum', 'ENUM', 7, 'crm_customer_level', 'id', 'id > 0', 100.00, 'LOW', 1, '客户等级ID大于0', NOW() - INTERVAL '1 days', NOW() - INTERVAL '1 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 6. quality_task - 质量任务表 (≥15条)
-- ==========================================
INSERT INTO quality_task (tenant_id, task_name, task_code, rule_ids, schedule_cron, status, create_time, update_time, deleted) VALUES
(1, '每日数据质量巡检', 'daily_quality_check', '1,2,3,4,9,10,21,22', '0 0 2 * * ?', 1, NOW() - INTERVAL '25 days', NOW() - INTERVAL '2 days', 0),
(1, '用户数据完整性检查', 'user_data_integrity', '1,2,9,10,11,25', '0 30 1 * * ?', 1, NOW() - INTERVAL '24 days', NOW() - INTERVAL '2 days', 0),
(1, '订单数据准确性校验', 'order_data_accuracy', '3,4,10,15,21,27,28,37', '0 0 3 * * ?', 1, NOW() - INTERVAL '23 days', NOW() - INTERVAL '1 days', 0),
(1, '支付数据一致性检查', 'payment_data_consistency', '6,11,17,22,24,29,38,40', '0 30 3 * * ?', 1, NOW() - INTERVAL '22 days', NOW() - INTERVAL '1 days', 0),
(1, '商品数据质量检查', 'product_quality_check', '5,12,16,23,30,39', '0 0 4 * * ?', 1, NOW() - INTERVAL '21 days', NOW() - INTERVAL '1 days', 0),
(1, '日志数据时效监控', 'log_timeliness', '7,13', '0 */30 * * * ?', 1, NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, '财务数据准确性', 'finance_data_accuracy', '8,20,26,31,32', '0 0 5 * * ?', 1, NOW() - INTERVAL '19 days', NOW() - INTERVAL '2 days', 0),
(1, 'CRM数据完整性', 'crm_data_integrity', '7,14,33,41', '0 30 4 * * ?', 1, NOW() - INTERVAL '18 days', NOW() - INTERVAL '3 days', 0),
(1, '数仓ODS层数据质量', 'dw_ods_quality', '1,3,5,21,22', '0 0 1 * * ?', 1, NOW() - INTERVAL '17 days', NOW() - INTERVAL '1 days', 0),
(1, '数仓DWD层数据质量', 'dw_dwd_quality', '15,21,27,37', '0 30 1 * * ?', 1, NOW() - INTERVAL '16 days', NOW() - INTERVAL '1 days', 0),
(1, '数仓DWS层汇总校验', 'dw_dws_summary', '15,21,37', '0 0 2 * * ?', 1, NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 days', 0),
(1, '数仓ADS层报表校验', 'dw_ads_report', '15,20,37', '0 30 2 * * ?', 1, NOW() - INTERVAL '14 days', NOW() - INTERVAL '1 days', 0),
(1, '用户隐私数据合规检查', 'user_privacy_compliance', '31,32,34', '0 0 6 * * 1', 1, NOW() - INTERVAL '13 days', NOW() - INTERVAL '5 days', 0),
(1, '主键唯一性检查', 'pk_uniqueness_check', '1,3,5,6,7,8,9,10,11', '0 0 4 * * ?', 1, NOW() - INTERVAL '12 days', NOW() - INTERVAL '2 days', 0),
(1, '业务指标波动监控', 'business_metric_monitor', '15,17,21', '0 0 */6 * * ?', 1, NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0),
(1, '周度数据质量报告', 'weekly_quality_report', '1,2,3,4,5,6,9,10,15,21,22,37', '0 0 3 ? * MON', 1, NOW() - INTERVAL '10 days', NOW() - INTERVAL '3 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 7. quality_task_log - 质量任务执行日志 (≥100条)
-- 使用PL/pgSQL生成随机数据
-- ==========================================
DO $$
DECLARE
    i INT;
    rule_cnt INT;
    task_cnt INT;
    rand_rule_id INT;
    rand_task_id INT;
    rand_status VARCHAR(20);
    rand_total INT;
    rand_error INT;
    rand_cost INT;
    start_time TIMESTAMP;
    status_arr VARCHAR[] := ARRAY['PASSED', 'WARNING', 'FAILED'];
BEGIN
    -- 获取规则和任务数量
    SELECT COUNT(*) INTO rule_cnt FROM quality_rule WHERE tenant_id = 1 AND status = 1;
    SELECT COUNT(*) INTO task_cnt FROM quality_task WHERE tenant_id = 1 AND status = 1;
    
    FOR i IN 1..120 LOOP
        -- 随机选择规则和任务
        rand_rule_id := FLOOR(1 + random() * rule_cnt)::INT;
        rand_task_id := FLOOR(1 + random() * task_cnt)::INT;
        
        -- 随机状态（PASSED概率更高）
        rand_status := status_arr[FLOOR(1 + random() * 3)::INT];
        IF random() < 0.6 THEN
            rand_status := 'PASSED';
        ELSIF random() < 0.8 THEN
            rand_status := 'WARNING';
        ELSE
            rand_status := 'FAILED';
        END IF;
        
        -- 随机总数和错误数
        rand_total := FLOOR(1000 + random() * 100000)::INT;
        
        IF rand_status = 'PASSED' THEN
            rand_error := FLOOR(random() * 10)::INT;
        ELSIF rand_status = 'WARNING' THEN
            rand_error := FLOOR(rand_total * 0.01 + random() * rand_total * 0.04)::INT;
        ELSE
            rand_error := FLOOR(rand_total * 0.05 + random() * rand_total * 0.15)::INT;
        END IF;
        
        -- 随机开始时间（最近30天）
        start_time := NOW() - (random() * 30 || ' days')::interval;
        
        -- 随机耗时
        rand_cost := FLOOR(10 + random() * 5000)::INT;
        
        INSERT INTO quality_task_log (tenant_id, task_id, rule_id, rule_name, check_status, total_count, error_count, pass_rate, cost_ms, start_time, end_time, create_time, update_time, deleted)
        VALUES (
            1,
            rand_task_id,
            rand_rule_id,
            '质量规则' || rand_rule_id,
            rand_status,
            rand_total,
            rand_error,
            ROUND((1 - rand_error::numeric / rand_total) * 100, 2),
            rand_cost,
            start_time,
            start_time + (rand_cost || ' ms')::interval,
            start_time,
            start_time,
            0
        );
    END LOOP;
END$$;

-- ==========================================
-- 8. quality_report - 质量报告表 (≥20条)
-- ==========================================
DO $$
DECLARE
    i INT;
    task_cnt INT;
    rand_task_id INT;
    report_date DATE;
    total_rules INT;
    passed_rules INT;
    warning_rules INT;
    failed_rules INT;
BEGIN
    SELECT COUNT(*) INTO task_cnt FROM quality_task WHERE tenant_id = 1 AND status = 1;
    
    FOR i IN 1..25 LOOP
        rand_task_id := FLOOR(1 + random() * task_cnt)::INT;
        report_date := (NOW() - (random() * 30 || ' days')::interval)::DATE;
        total_rules := FLOOR(5 + random() * 10)::INT;
        passed_rules := FLOOR(total_rules * 0.6 + random() * total_rules * 0.3)::INT;
        warning_rules := FLOOR(random() * (total_rules - passed_rules) * 0.5)::INT;
        failed_rules := total_rules - passed_rules - warning_rules;
        IF failed_rules < 0 THEN
            failed_rules := 0;
        END IF;
        
        INSERT INTO quality_report (tenant_id, report_name, task_id, report_date, total_rules, passed_rules, warning_rules, failed_rules, overall_score, create_time, update_time, deleted)
        VALUES (
            1,
            TO_CHAR(report_date, 'YYYY-MM-DD') || ' 数据质量报告',
            rand_task_id,
            report_date,
            total_rules,
            passed_rules,
            warning_rules,
            failed_rules,
            ROUND((passed_rules::numeric / total_rules * 100) + (warning_rules::numeric / total_rules * 50), 2),
            report_date + INTERVAL '3 hours',
            report_date + INTERVAL '3 hours',
            0
        );
    END LOOP;
END$$;

-- ==========================================
-- 9. etl_pipeline - ETL流水线 (≥25条)
-- ==========================================
INSERT INTO etl_pipeline (tenant_id, pipeline_name, pipeline_code, description, datasource_id, target_datasource_id, schedule_cron, status, create_time, update_time, deleted) VALUES
(1, '用户数据同步', 'user_data_sync', '用户中心数据同步到数据仓库ODS层', 3, 17, '0 30 0 * * ?', 1, NOW() - INTERVAL '25 days', NOW() - INTERVAL '2 days', 0),
(1, '订单数据同步', 'order_data_sync', '订单中心数据同步到数据仓库ODS层', 4, 17, '0 0 0 * * ?', 1, NOW() - INTERVAL '25 days', NOW() - INTERVAL '1 days', 0),
(1, '商品数据同步', 'product_data_sync', '商品数据同步到数据仓库ODS层', 1, 17, '0 30 1 * * ?', 1, NOW() - INTERVAL '24 days', NOW() - INTERVAL '2 days', 0),
(1, '支付数据同步', 'payment_data_sync', '支付系统数据同步到数据仓库', 5, 17, '0 0 2 * * ?', 1, NOW() - INTERVAL '24 days', NOW() - INTERVAL '1 days', 0),
(1, 'DWD订单明细加工', 'dwd_order_detail_etl', 'ODS订单数据清洗加工到DWD层', 17, 17, '0 30 2 * * ?', 1, NOW() - INTERVAL '23 days', NOW() - INTERVAL '1 days', 0),
(1, 'DWD用户行为加工', 'dwd_user_action_etl', '用户行为数据加工到DWD层', 17, 17, '0 0 3 * * ?', 1, NOW() - INTERVAL '23 days', NOW() - INTERVAL '1 days', 0),
(1, 'DIM用户维度构建', 'dim_user_etl', '用户维度表构建', 17, 17, '0 30 3 * * ?', 1, NOW() - INTERVAL '22 days', NOW() - INTERVAL '2 days', 0),
(1, 'DIM商品维度构建', 'dim_product_etl', '商品维度表构建', 17, 17, '0 0 4 * * ?', 1, NOW() - INTERVAL '22 days', NOW() - INTERVAL '2 days', 0),
(1, 'DWS销售日汇总', 'dws_sales_daily_etl', '每日销售数据汇总', 17, 17, '0 30 4 * * ?', 1, NOW() - INTERVAL '21 days', NOW() - INTERVAL '1 days', 0),
(1, 'DWS用户日活汇总', 'dws_user_daily_etl', '每日用户活跃数据汇总', 17, 17, '0 0 5 * * ?', 1, NOW() - INTERVAL '21 days', NOW() - INTERVAL '1 days', 0),
(1, 'ADS营收报表生成', 'ads_revenue_report_etl', '营收报表数据生成', 17, 17, '0 30 5 * * ?', 1, NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, 'ADS用户报表生成', 'ads_user_report_etl', '用户分析报表生成', 17, 17, '0 0 6 * * ?', 1, NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, 'CRM客户数据同步', 'crm_customer_sync', 'CRM客户数据同步到数据仓库', 7, 17, '0 30 6 * * ?', 1, NOW() - INTERVAL '19 days', NOW() - INTERVAL '3 days', 0),
(1, '财务数据同步', 'finance_data_sync', '财务系统数据同步到数据仓库', 6, 17, '0 0 7 * * ?', 1, NOW() - INTERVAL '19 days', NOW() - INTERVAL '2 days', 0),
(1, '用户画像标签计算', 'user_profile_tag_calc', '用户画像标签计算更新', 17, 18, '0 0 8 * * ?', 1, NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, '日志数据ETL', 'log_data_etl', '日志数据ETL处理', 10, 17, '0 */30 * * * ?', 1, NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, 'Elasticsearch商品索引同步', 'es_product_sync', '商品数据同步到ES索引', 1, 15, '0 0 3 * * ?', 1, NOW() - INTERVAL '17 days', NOW() - INTERVAL '2 days', 0),
(1, 'Redis缓存预热', 'redis_cache_warmup', '热点数据预热到Redis', 17, 13, '0 0 1 * * ?', 1, NOW() - INTERVAL '17 days', NOW() - INTERVAL '3 days', 0),
(1, 'MongoDB用户画像同步', 'mongo_user_profile_sync', '用户画像同步到MongoDB', 18, 9, '0 30 8 * * ?', 1, NOW() - INTERVAL '16 days', NOW() - INTERVAL '2 days', 0),
(1, 'HBase历史订单归档', 'hbase_order_archive', '历史订单归档到HBase', 4, 19, '0 0 9 * * ?', 1, NOW() - INTERVAL '16 days', NOW() - INTERVAL '5 days', 0),
(1, 'Kafka数据消费入库', 'kafka_data_ingest', 'Kafka消息消费并入库', 21, 17, '0 */15 * * * ?', 1, NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 days', 0),
(1, 'CSV文件数据导入', 'csv_file_import', 'CSV文件数据导入数据库', 25, 17, '0 0 10 * * ?', 1, NOW() - INTERVAL '15 days', NOW() - INTERVAL '3 days', 0),
(1, 'JSON文件数据导入', 'json_file_import', 'JSON文件数据导入数据库', 27, 17, '0 30 10 * * ?', 1, NOW() - INTERVAL '14 days', NOW() - INTERVAL '2 days', 0),
(1, 'Excel报表数据导入', 'excel_report_import', 'Excel报表数据导入', 29, 17, '0 0 11 * * 1', 1, NOW() - INTERVAL '14 days', NOW() - INTERVAL '5 days', 0),
(1, 'API数据采集同步', 'api_data_collect', '第三方API数据采集同步', 31, 17, '0 0 */2 * * ?', 1, NOW() - INTERVAL '13 days', NOW() - INTERVAL '1 days', 0),
(1, '数据质量同步任务', 'quality_data_sync', '数据质量结果同步', 17, 17, '0 30 12 * * ?', 1, NOW() - INTERVAL '13 days', NOW() - INTERVAL '2 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 10. etl_task - ETL任务实例 (≥50条)
-- ==========================================
DO $$
DECLARE
    i INT;
    pipeline_cnt INT;
    rand_pipeline_id INT;
    rand_status VARCHAR(20);
    start_time TIMESTAMP;
    rand_cost INT;
    rand_records INT;
    status_arr VARCHAR[] := ARRAY['SUCCESS', 'FAILED', 'RUNNING'];
BEGIN
    SELECT COUNT(*) INTO pipeline_cnt FROM etl_pipeline WHERE tenant_id = 1 AND status = 1;
    
    FOR i IN 1..60 LOOP
        rand_pipeline_id := FLOOR(1 + random() * pipeline_cnt)::INT;
        
        -- 状态概率分布
        IF random() < 0.75 THEN
            rand_status := 'SUCCESS';
        ELSIF random() < 0.9 THEN
            rand_status := 'FAILED';
        ELSE
            rand_status := 'RUNNING';
        END IF;
        
        start_time := NOW() - (random() * 30 || ' days')::interval;
        rand_cost := FLOOR(1000 + random() * 300000)::INT;
        rand_records := FLOOR(100 + random() * 500000)::INT;
        
        INSERT INTO etl_task (tenant_id, pipeline_id, task_code, status, start_time, end_time, cost_ms, record_count, trigger_type, create_time, update_time, deleted)
        VALUES (
            1,
            rand_pipeline_id,
            'ETL_TASK_' || LPAD(i::TEXT, 6, '0'),
            rand_status,
            start_time,
            CASE WHEN rand_status != 'RUNNING' THEN start_time + (rand_cost || ' ms')::interval ELSE NULL END,
            CASE WHEN rand_status != 'RUNNING' THEN rand_cost ELSE NULL END,
            CASE WHEN rand_status = 'SUCCESS' THEN rand_records ELSE FLOOR(rand_records * 0.5)::INT END,
            CASE WHEN random() < 0.8 THEN 'SCHEDULED' ELSE 'MANUAL' END,
            start_time,
            start_time,
            0
        );
    END LOOP;
END$$;

-- ==========================================
-- 11. scheduler_job - 调度任务 (≥20条)
-- ==========================================
INSERT INTO scheduler_job (tenant_id, job_name, job_code, job_group, job_type, cron_expression, description, status, create_time, update_time, deleted) VALUES
-- 数据质量分组
(1, '每日数据质量巡检', 'daily_quality_job', '数据质量', 'QUALITY', '0 0 2 * * ?', '每日数据质量检查任务', 1, NOW() - INTERVAL '25 days', NOW() - INTERVAL '2 days', 0),
(1, '每周质量报告生成', 'weekly_quality_report_job', '数据质量', 'QUALITY', '0 0 3 ? * MON', '每周质量报告生成', 1, NOW() - INTERVAL '24 days', NOW() - INTERVAL '3 days', 0),
(1, '数据质量告警检查', 'quality_alert_job', '数据质量', 'QUALITY', '0 */15 * * * ?', '数据质量告警实时检查', 1, NOW() - INTERVAL '23 days', NOW() - INTERVAL '1 days', 0),
(1, '质量规则校验', 'quality_rule_validation', '数据质量', 'QUALITY', '0 0 4 * * ?', '质量规则有效性校验', 1, NOW() - INTERVAL '22 days', NOW() - INTERVAL '5 days', 0),
-- ETL分组
(1, '用户数据同步任务', 'user_sync_job', 'ETL', 'ETL', '0 30 0 * * ?', '用户数据ETL同步', 1, NOW() - INTERVAL '25 days', NOW() - INTERVAL '2 days', 0),
(1, '订单数据同步任务', 'order_sync_job', 'ETL', 'ETL', '0 0 0 * * ?', '订单数据ETL同步', 1, NOW() - INTERVAL '25 days', NOW() - INTERVAL '1 days', 0),
(1, '数仓DWD层加工', 'dwd_process_job', 'ETL', 'ETL', '0 30 2 * * ?', 'DWD层数据加工', 1, NOW() - INTERVAL '24 days', NOW() - INTERVAL '1 days', 0),
(1, '数仓DWS层汇总', 'dws_summary_job', 'ETL', 'ETL', '0 30 4 * * ?', 'DWS层数据汇总', 1, NOW() - INTERVAL '23 days', NOW() - INTERVAL '1 days', 0),
(1, '数仓ADS层报表', 'ads_report_job', 'ETL', 'ETL', '0 30 5 * * ?', 'ADS层报表生成', 1, NOW() - INTERVAL '22 days', NOW() - INTERVAL '1 days', 0),
(1, '日志ETL处理', 'log_etl_job', 'ETL', 'ETL', '0 */30 * * * ?', '日志数据ETL处理', 1, NOW() - INTERVAL '21 days', NOW() - INTERVAL '1 days', 0),
-- 元数据同步分组
(1, '数据源元数据同步', 'metadata_sync_job', '元数据同步', 'METADATA', '0 0 1 * * ?', '数据源元数据全量同步', 1, NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days', 0),
(1, '表结构变更检测', 'schema_change_detect', '元数据同步', 'METADATA', '0 */60 * * * ?', '表结构变更检测', 1, NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, '数据血缘更新', 'lineage_update_job', '元数据同步', 'METADATA', '0 0 6 * * ?', '数据血缘关系更新', 1, NOW() - INTERVAL '18 days', NOW() - INTERVAL '3 days', 0),
(1, '数据资产标签同步', 'asset_tag_sync', '元数据同步', 'METADATA', '0 0 7 * * ?', '数据资产标签同步', 1, NOW() - INTERVAL '17 days', NOW() - INTERVAL '2 days', 0),
-- 其他分组
(1, 'BI报表刷新', 'bi_refresh_job', 'BI报表', 'BI', '0 0 8 * * ?', 'BI报表数据刷新', 1, NOW() - INTERVAL '16 days', NOW() - INTERVAL '1 days', 0),
(1, '用户画像计算', 'profile_calc_job', '用户画像', 'PROFILE', '0 0 9 * * ?', '用户画像标签计算', 1, NOW() - INTERVAL '15 days', NOW() - INTERVAL '2 days', 0),
(1, '缓存清理任务', 'cache_clean_job', '系统运维', 'SYSTEM', '0 0 3 * * ?', '系统缓存清理', 1, NOW() - INTERVAL '14 days', NOW() - INTERVAL '5 days', 0),
(1, '日志归档任务', 'log_archive_job', '系统运维', 'SYSTEM', '0 0 5 * * ?', '日志归档清理', 1, NOW() - INTERVAL '13 days', NOW() - INTERVAL '3 days', 0),
(1, '备份任务', 'backup_job', '系统运维', 'SYSTEM', '0 0 2 * * ?', '数据库备份', 1, NOW() - INTERVAL '12 days', NOW() - INTERVAL '1 days', 0),
(1, '监控告警任务', 'monitor_alert_job', '系统运维', 'SYSTEM', '0 */5 * * * ?', '系统监控告警检查', 1, NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0),
(1, '工作流调度', 'workflow_schedule', '工作流', 'WORKFLOW', '0 0 6 * * ?', '每日工作流调度', 1, NOW() - INTERVAL '10 days', NOW() - INTERVAL '2 days', 0),
(1, '权限同步任务', 'permission_sync_job', '系统运维', 'SYSTEM', '0 0 4 * * ?', '权限数据同步', 1, NOW() - INTERVAL '9 days', NOW() - INTERVAL '4 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 12. scheduler_log - 调度日志 (≥100条)
-- ==========================================
DO $$
DECLARE
    i INT;
    job_cnt INT;
    rand_job_id INT;
    rand_status VARCHAR(20);
    start_time TIMESTAMP;
    rand_cost INT;
    status_arr VARCHAR[] := ARRAY['SUCCESS', 'FAILED', 'RUNNING', 'TIMEOUT', 'PENDING'];
BEGIN
    SELECT COUNT(*) INTO job_cnt FROM scheduler_job WHERE tenant_id = 1 AND status = 1;
    
    FOR i IN 1..120 LOOP
        rand_job_id := FLOOR(1 + random() * job_cnt)::INT;
        
        -- 状态概率分布
        IF random() < 0.7 THEN
            rand_status := 'SUCCESS';
        ELSIF random() < 0.85 THEN
            rand_status := 'FAILED';
        ELSIF random() < 0.92 THEN
            rand_status := 'RUNNING';
        ELSIF random() < 0.97 THEN
            rand_status := 'TIMEOUT';
        ELSE
            rand_status := 'PENDING';
        END IF;
        
        start_time := NOW() - (random() * 30 || ' days')::interval;
        rand_cost := FLOOR(100 + random() * 60000)::INT;
        
        INSERT INTO scheduler_log (tenant_id, job_id, job_name, trigger_type, status, start_time, end_time, cost_ms, retry_count, create_time, update_time, deleted)
        VALUES (
            1,
            rand_job_id,
            '调度任务' || rand_job_id,
            CASE WHEN random() < 0.9 THEN 'CRON' ELSE 'MANUAL' END,
            rand_status,
            start_time,
            CASE WHEN rand_status IN ('SUCCESS', 'FAILED', 'TIMEOUT') THEN start_time + (rand_cost || ' ms')::interval ELSE NULL END,
            CASE WHEN rand_status IN ('SUCCESS', 'FAILED', 'TIMEOUT') THEN rand_cost ELSE NULL END,
            CASE WHEN rand_status = 'FAILED' THEN FLOOR(random() * 3)::INT ELSE 0 END,
            start_time,
            start_time,
            0
        );
    END LOOP;
END$$;

-- ==========================================
-- 13. catalog_category - 资产分类 (≥15条，二级树形)
-- ==========================================
INSERT INTO catalog_category (tenant_id, parent_id, category_name, category_code, icon, sort_order, description, create_time, update_time, deleted) VALUES
-- 一级分类 (parent_id=0)
(1, 0, '业务数据', 'business_data', 'Folder', 1, '核心业务数据表', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, 0, '用户数据', 'user_data', 'User', 2, '用户相关数据表', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, 0, '日志数据', 'log_data', 'Document', 3, '日志相关数据表', NOW() - INTERVAL '24 days', NOW() - INTERVAL '24 days', 0),
(1, 0, '报表数据', 'report_data', 'DataLine', 4, '报表汇总数据', NOW() - INTERVAL '24 days', NOW() - INTERVAL '24 days', 0),
(1, 0, '画像数据', 'profile_data', 'Avatar', 5, '用户画像标签数据', NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0),
-- 业务数据子分类
(1, 1, '订单数据', 'order_data', 'ShoppingCart', 1, '订单相关数据', NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0),
(1, 1, '商品数据', 'product_data', 'Goods', 2, '商品相关数据', NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0),
(1, 1, '支付数据', 'payment_data', 'Wallet', 3, '支付相关数据', NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0),
-- 用户数据子分类
(1, 2, '用户基础数据', 'user_base_data', 'UserFilled', 1, '用户基础信息', NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0),
(1, 2, '用户行为数据', 'user_behavior_data', 'View', 2, '用户行为数据', NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0),
-- 日志数据子分类
(1, 3, '访问日志', 'access_log', 'Connection', 1, '访问日志数据', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days', 0),
(1, 3, '业务日志', 'business_log', 'Tickets', 2, '业务操作日志', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days', 0),
-- 报表数据子分类
(1, 4, '销售报表', 'sales_report', 'TrendCharts', 1, '销售类报表', NOW() - INTERVAL '19 days', NOW() - INTERVAL '19 days', 0),
(1, 4, '运营报表', 'operation_report', 'DataAnalysis', 2, '运营类报表', NOW() - INTERVAL '19 days', NOW() - INTERVAL '19 days', 0),
-- 画像数据子分类
(1, 5, '基础画像', 'base_profile', 'User', 1, '用户基础画像', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days', 0),
(1, 5, '行为画像', 'behavior_profile', 'Promotion', 2, '用户行为画像', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days', 0),
(1, 5, '消费画像', 'consume_profile', 'Money', 3, '用户消费画像', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 14. catalog_asset - 数据资产 (≥80条)
-- ==========================================
DO $$
DECLARE
    i INT;
    cat_cnt INT;
    ds_cnt INT;
    rand_cat_id INT;
    rand_ds_id INT;
    table_cnt INT;
    t_row record;
    asset_type_arr VARCHAR[] := ARRAY['TABLE', 'API', 'METRIC', 'FILE', 'REPORT'];
    owners VARCHAR[] := ARRAY['张三', '李四', '王五', '赵六', '钱七', '孙八', '周九', '吴十'];
    tags_arr VARCHAR[] := ARRAY['核心数据', '敏感数据', '高质量', '待治理', '已认证', '热门', '新增', '重要'];
BEGIN
    SELECT COUNT(*) INTO cat_cnt FROM catalog_category WHERE tenant_id = 1;
    SELECT COUNT(*) INTO ds_cnt FROM data_source WHERE tenant_id = 1;
    
    -- 从meta_table生成表资产
    i := 1;
    FOR t_row IN SELECT id, datasource_id, table_name, table_comment FROM meta_table WHERE tenant_id = '1' LIMIT 60 LOOP
        rand_cat_id := FLOOR(1 + random() * cat_cnt)::INT;
        
        INSERT INTO catalog_asset (tenant_id, category_id, asset_name, asset_code, asset_type, datasource_id, schema_name, table_name, description, owner, tags, status, visit_count, create_time, update_time, deleted)
        VALUES (
            1,
            rand_cat_id,
            t_row.table_comment,
            'asset_' || t_row.table_name,
            'TABLE',
            t_row.datasource_id,
            'public',
            t_row.table_name,
            t_row.table_comment || '，详细数据资产信息',
            owners[FLOOR(1 + random() * 8)::INT],
            tags_arr[FLOOR(1 + random() * 5)::INT] || ',' || tags_arr[FLOOR(4 + random() * 5)::INT],
            1,
            FLOOR(10 + random() * 5000)::INT,
            NOW() - (random() * 25 || ' days')::interval,
            NOW() - (random() * 5 || ' days')::interval,
            0
        );
        i := i + 1;
    END LOOP;
    
    -- 添加API资产
    FOR i IN 1..8 LOOP
        rand_cat_id := FLOOR(1 + random() * cat_cnt)::INT;
        INSERT INTO catalog_asset (tenant_id, category_id, asset_name, asset_code, asset_type, datasource_id, description, owner, tags, status, visit_count, create_time, update_time, deleted)
        VALUES (
            1,
            rand_cat_id,
            CASE i 
                WHEN 1 THEN '用户查询API'
                WHEN 2 THEN '订单创建API'
                WHEN 3 THEN '支付回调API'
                WHEN 4 THEN '商品搜索API'
                WHEN 5 THEN '库存查询API'
                WHEN 6 THEN '报表导出API'
                WHEN 7 THEN '消息推送API'
                WHEN 8 THEN '文件上传API'
            END,
            'api_asset_' || i,
            'API',
            FLOOR(30 + random() * 5)::INT,
            '对外提供的RESTful API接口',
            owners[FLOOR(1 + random() * 8)::INT],
            tags_arr[FLOOR(1 + random() * 8)::INT],
            1,
            FLOOR(100 + random() * 10000)::INT,
            NOW() - (random() * 20 || ' days')::interval,
            NOW() - (random() * 3 || ' days')::interval,
            0
        );
    END LOOP;
    
    -- 添加指标资产
    FOR i IN 1..10 LOOP
        rand_cat_id := FLOOR(1 + random() * cat_cnt)::INT;
        INSERT INTO catalog_asset (tenant_id, category_id, asset_name, asset_code, asset_type, description, owner, tags, status, visit_count, create_time, update_time, deleted)
        VALUES (
            1,
            rand_cat_id,
            CASE i 
                WHEN 1 THEN '日活用户数(DAU)'
                WHEN 2 THEN '月活用户数(MAU)'
                WHEN 3 THEN '订单转化率'
                WHEN 4 THEN '客单价'
                WHEN 5 THEN '复购率'
                WHEN 6 THEN 'GMV成交总额'
                WHEN 7 THEN '用户留存率'
                WHEN 8 THEN '页面浏览量(PV)'
                WHEN 9 THEN '独立访客数(UV)'
                WHEN 10 THEN '平均响应时间'
            END,
            'metric_asset_' || i,
            'METRIC',
            '核心业务指标数据',
            owners[FLOOR(1 + random() * 8)::INT],
            '核心数据,重要',
            1,
            FLOOR(50 + random() * 8000)::INT,
            NOW() - (random() * 15 || ' days')::interval,
            NOW() - (random() * 2 || ' days')::interval,
            0
        );
    END LOOP;
    
    -- 添加报表资产
    FOR i IN 1..5 LOOP
        rand_cat_id := FLOOR(1 + random() * cat_cnt)::INT;
        INSERT INTO catalog_asset (tenant_id, category_id, asset_name, asset_code, asset_type, description, owner, tags, status, visit_count, create_time, update_time, deleted)
        VALUES (
            1,
            rand_cat_id,
            CASE i 
                WHEN 1 THEN '销售日报表'
                WHEN 2 THEN '用户周报表'
                WHEN 3 THEN '运营月报'
                WHEN 4 THEN '财务季报表'
                WHEN 5 THEN '年度总结报告'
            END,
            'report_asset_' || i,
            'REPORT',
            '定时生成的数据报表',
            owners[FLOOR(1 + random() * 8)::INT],
            '报表数据,已认证',
            1,
            FLOOR(200 + random() * 3000)::INT,
            NOW() - (random() * 20 || ' days')::interval,
            NOW() - (random() * 5 || ' days')::interval,
            0
        );
    END LOOP;
END$$;

-- ==========================================
-- 15. catalog_tag - 数据标签 (≥20条)
-- ==========================================
INSERT INTO catalog_tag (tenant_id, tag_name, tag_code, color, description, create_time, update_time, deleted) VALUES
(1, '核心数据', 'core_data', '#f56c6c', '核心业务关键数据', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, '敏感数据', 'sensitive_data', '#e6a23c', '包含敏感信息的数据', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, '高质量', 'high_quality', '#67c23a', '数据质量评分高', NOW() - INTERVAL '24 days', NOW() - INTERVAL '24 days', 0),
(1, '待治理', 'to_govern', '#909399', '需要进行数据治理', NOW() - INTERVAL '24 days', NOW() - INTERVAL '24 days', 0),
(1, '已认证', 'certified', '#409eff', '经过数据认证的数据', NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0),
(1, '热门数据', 'hot_data', '#f56c6c', '访问量高的热门数据', NOW() - INTERVAL '23 days', NOW() - INTERVAL '23 days', 0),
(1, '新增资产', 'new_asset', '#67c23a', '新上架的数据资产', NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0),
(1, '重要数据', 'important', '#e6a23c', '业务重要数据资产', NOW() - INTERVAL '22 days', NOW() - INTERVAL '22 days', 0),
(1, '公共数据', 'public_data', '#409eff', '公开可访问数据', NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0),
(1, '保密数据', 'confidential', '#909399', '高度保密数据', NOW() - INTERVAL '21 days', NOW() - INTERVAL '21 days', 0),
(1, '事实表', 'fact_table', '#409eff', '数仓事实表', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days', 0),
(1, '维度表', 'dim_table', '#67c23a', '数仓维度表', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days', 0),
(1, '汇总表', 'summary_table', '#e6a23c', '数据汇总表', NOW() - INTERVAL '19 days', NOW() - INTERVAL '19 days', 0),
(1, 'ODS层', 'ods_layer', '#909399', 'ODS原始数据层', NOW() - INTERVAL '19 days', NOW() - INTERVAL '19 days', 0),
(1, 'DWD层', 'dwd_layer', '#409eff', 'DWD明细数据层', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days', 0),
(1, 'DWS层', 'dws_layer', '#67c23a', 'DWS汇总数据层', NOW() - INTERVAL '18 days', NOW() - INTERVAL '18 days', 0),
(1, 'ADS层', 'ads_layer', '#e6a23c', 'ADS应用数据层', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days', 0),
(1, 'DIM层', 'dim_layer', '#f56c6c', 'DIM维度数据层', NOW() - INTERVAL '17 days', NOW() - INTERVAL '17 days', 0),
(1, '用户主题', 'user_topic', '#409eff', '用户相关数据主题', NOW() - INTERVAL '16 days', NOW() - INTERVAL '16 days', 0),
(1, '订单主题', 'order_topic', '#f56c6c', '订单相关数据主题', NOW() - INTERVAL '16 days', NOW() - INTERVAL '16 days', 0),
(1, '商品主题', 'product_topic', '#67c23a', '商品相关数据主题', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days', 0),
(1, '财务主题', 'finance_topic', '#e6a23c', '财务相关数据主题', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 16. bi_dashboard - BI仪表盘 (≥10条)
-- ==========================================
INSERT INTO bi_dashboard (tenant_id, dashboard_name, dashboard_code, description, status, create_time, update_time, deleted) VALUES
(1, '销售仪表盘', 'sales_dashboard', '销售数据综合仪表盘，展示销售额、订单量等核心指标', 1, NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days', 0),
(1, '用户运营看板', 'user_operation_dashboard', '用户运营数据看板，含用户增长、留存等指标', 1, NOW() - INTERVAL '19 days', NOW() - INTERVAL '2 days', 0),
(1, '订单监控仪表盘', 'order_monitor_dashboard', '订单实时监控仪表盘', 1, NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, '财务分析看板', 'finance_analysis_dashboard', '财务数据分析看板', 1, NOW() - INTERVAL '17 days', NOW() - INTERVAL '3 days', 0),
(1, '商品运营仪表盘', 'product_operation_dashboard', '商品运营数据仪表盘', 1, NOW() - INTERVAL '16 days', NOW() - INTERVAL '2 days', 0),
(1, '数据质量看板', 'quality_dashboard', '数据质量监控看板', 1, NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 days', 0),
(1, '运营总览仪表盘', 'operation_overview_dashboard', '运营数据总览仪表盘', 1, NOW() - INTERVAL '14 days', NOW() - INTERVAL '2 days', 0),
(1, '客户分析看板', 'customer_analysis_dashboard', '客户数据分析看板', 1, NOW() - INTERVAL '13 days', NOW() - INTERVAL '3 days', 0),
(1, '营销活动仪表盘', 'marketing_dashboard', '营销活动效果仪表盘', 1, NOW() - INTERVAL '12 days', NOW() - INTERVAL '1 days', 0),
(1, '系统运维看板', 'ops_dashboard', '系统运维监控看板', 1, NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0),
(1, '供应链仪表盘', 'supply_chain_dashboard', '供应链管理仪表盘', 1, NOW() - INTERVAL '10 days', NOW() - INTERVAL '2 days', 0),
(1, '人效分析看板', 'hr_analysis_dashboard', '人力资源效能分析', 1, NOW() - INTERVAL '9 days', NOW() - INTERVAL '5 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 17. bi_dataset + bi_chart - BI数据集和图表 (≥30条图表)
-- ==========================================

-- 先创建一些数据集
INSERT INTO bi_dataset (tenant_id, dataset_name, dataset_code, datasource_id, dataset_type, query_sql, description, create_time, update_time, deleted) VALUES
(1, '销售趋势数据集', 'sales_trend_ds', 17, 'SQL', 'SELECT dt, SUM(amount) as sales FROM dws_sales_daily GROUP BY dt', '每日销售趋势数据', NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days', 0),
(1, '用户增长数据集', 'user_growth_ds', 17, 'SQL', 'SELECT dt, COUNT(*) as new_users FROM dws_user_daily GROUP BY dt', '每日新增用户数据', NOW() - INTERVAL '19 days', NOW() - INTERVAL '2 days', 0),
(1, '订单状态分布', 'order_status_ds', 4, 'SQL', 'SELECT order_status, COUNT(*) as cnt FROM order_info GROUP BY order_status', '订单状态分布数据', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, '销售品类分析', 'sales_category_ds', 17, 'SQL', 'SELECT category, SUM(amount) as sales FROM dws_sales_daily GROUP BY category', '各品类销售数据', NOW() - INTERVAL '17 days', NOW() - INTERVAL '2 days', 0),
(1, '用户地域分布', 'user_region_ds', 17, 'SQL', 'SELECT region, COUNT(*) as user_cnt FROM dim_user GROUP BY region', '用户地域分布', NOW() - INTERVAL '16 days', NOW() - INTERVAL '3 days', 0),
(1, '核心指标数据集', 'core_metric_ds', 17, 'SQL', 'SELECT * FROM ads_revenue_report', '核心业务指标', NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 days', 0),
(1, '支付渠道分布', 'pay_channel_ds', 5, 'SQL', 'SELECT pay_channel, COUNT(*) as cnt FROM pay_transaction GROUP BY pay_channel', '支付渠道占比', NOW() - INTERVAL '14 days', NOW() - INTERVAL '2 days', 0),
(1, '库存预警数据集', 'inventory_alert_ds', 1, 'SQL', 'SELECT * FROM product_inventory WHERE quantity < 100', '库存预警数据', NOW() - INTERVAL '13 days', NOW() - INTERVAL '1 days', 0),
(1, '用户留存数据集', 'user_retention_ds', 17, 'SQL', 'SELECT * FROM ads_user_report', '用户留存率数据', NOW() - INTERVAL '12 days', NOW() - INTERVAL '2 days', 0),
(1, '数据质量得分', 'quality_score_ds', 17, 'SQL', 'SELECT report_date, overall_score FROM quality_report', '数据质量得分趋势', NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0)
ON CONFLICT DO NOTHING;

-- 创建图表 (≥30条)
INSERT INTO bi_chart (tenant_id, chart_name, chart_code, dataset_id, chart_type, description, create_time, update_time, deleted) VALUES
-- 销售仪表盘相关
(1, '销售趋势图', 'sales_trend_line', 1, 'line', '近30天销售额趋势分析', NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days', 0),
(1, '销售额柱状图', 'sales_bar_chart', 1, 'bar', '月度销售额柱状图', NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days', 0),
(1, '销售目标完成率', 'sales_target_gauge', 1, 'metric', '销售目标完成率', NOW() - INTERVAL '19 days', NOW() - INTERVAL '2 days', 0),
-- 用户运营相关
(1, '用户增长曲线', 'user_growth_line', 2, 'line', '用户增长趋势曲线', NOW() - INTERVAL '19 days', NOW() - INTERVAL '2 days', 0),
(1, '新增用户柱状图', 'new_user_bar', 2, 'bar', '每日新增用户柱状图', NOW() - INTERVAL '19 days', NOW() - INTERVAL '2 days', 0),
(1, '用户总数据卡', 'total_user_metric', 2, 'metric', '总用户数指标卡', NOW() - INTERVAL '18 days', NOW() - INTERVAL '2 days', 0),
(1, '用户留存趋势', 'user_retention_line', 9, 'line', '用户留存率趋势', NOW() - INTERVAL '12 days', NOW() - INTERVAL '2 days', 0),
-- 订单相关
(1, '订单状态饼图', 'order_status_pie', 3, 'pie', '订单状态分布占比', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, '订单量趋势', 'order_count_line', 3, 'line', '订单量趋势图', NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, '订单数据表', 'order_data_table', 3, 'table', '订单详细数据表', NOW() - INTERVAL '17 days', NOW() - INTERVAL '1 days', 0),
(1, '订单金额指标', 'order_amount_metric', 1, 'metric', '订单总金额指标', NOW() - INTERVAL '17 days', NOW() - INTERVAL '1 days', 0),
-- 商品相关
(1, '品类销售饼图', 'category_sales_pie', 4, 'pie', '各品类销售占比', NOW() - INTERVAL '17 days', NOW() - INTERVAL '2 days', 0),
(1, '品类销售柱状图', 'category_sales_bar', 4, 'bar', '各品类销售额对比', NOW() - INTERVAL '17 days', NOW() - INTERVAL '2 days', 0),
(1, 'TOP10商品排行', 'top10_product_bar', 4, 'bar', '销量TOP10商品', NOW() - INTERVAL '16 days', NOW() - INTERVAL '2 days', 0),
(1, '商品库存预警表', 'inventory_alert_table', 8, 'table', '库存预警商品列表', NOW() - INTERVAL '13 days', NOW() - INTERVAL '1 days', 0),
-- 财务相关
(1, '收入趋势图', 'revenue_trend_line', 6, 'line', '收入趋势分析图', NOW() - INTERVAL '17 days', NOW() - INTERVAL '3 days', 0),
(1, '营收指标卡', 'revenue_metric', 6, 'metric', '总营收指标卡', NOW() - INTERVAL '16 days', NOW() - INTERVAL '3 days', 0),
(1, '利润趋势柱状图', 'profit_bar_chart', 6, 'bar', '利润趋势柱状图', NOW() - INTERVAL '16 days', NOW() - INTERVAL '3 days', 0),
-- 用户地域
(1, '地域分布饼图', 'region_pie_chart', 5, 'pie', '用户地域分布占比', NOW() - INTERVAL '16 days', NOW() - INTERVAL '3 days', 0),
(1, '地域用户柱状图', 'region_user_bar', 5, 'bar', '各地区用户数对比', NOW() - INTERVAL '15 days', NOW() - INTERVAL '3 days', 0),
-- 支付相关
(1, '支付渠道饼图', 'pay_channel_pie', 7, 'pie', '支付渠道占比', NOW() - INTERVAL '14 days', NOW() - INTERVAL '2 days', 0),
(1, '支付趋势线', 'pay_trend_line', 7, 'line', '支付金额趋势', NOW() - INTERVAL '14 days', NOW() - INTERVAL '2 days', 0),
-- 数据质量
(1, '质量得分趋势', 'quality_score_trend', 10, 'line', '数据质量得分趋势图', NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0),
(1, '质量评分指标卡', 'quality_score_metric', 10, 'metric', '当前质量评分', NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0),
(1, '规则通过率柱状图', 'rule_pass_rate_bar', 10, 'bar', '各规则通过率', NOW() - INTERVAL '10 days', NOW() - INTERVAL '1 days', 0),
-- 其他
(1, '核心指标总览表', 'core_metric_table', 6, 'table', '核心指标数据表格', NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 days', 0),
(1, '日活用户指标', 'dau_metric', 2, 'metric', '日活跃用户数', NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 days', 0),
(1, '月活用户指标', 'mau_metric', 2, 'metric', '月活跃用户数', NOW() - INTERVAL '14 days', NOW() - INTERVAL '1 days', 0),
(1, '转化率指标', 'conversion_rate_metric', 3, 'metric', '订单转化率', NOW() - INTERVAL '13 days', NOW() - INTERVAL '1 days', 0),
(1, '客单价指标', 'avg_order_value_metric', 1, 'metric', '客单价指标', NOW() - INTERVAL '13 days', NOW() - INTERVAL '1 days', 0),
(1, '复购率趋势', 'repurchase_rate_line', 9, 'line', '用户复购率趋势', NOW() - INTERVAL '12 days', NOW() - INTERVAL '2 days', 0),
(1, 'GMV指标卡', 'gmv_metric', 1, 'metric', 'GMV成交总额', NOW() - INTERVAL '11 days', NOW() - INTERVAL '1 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 18. wh_layer - 数仓分层 (≥6条)
-- ==========================================
INSERT INTO wh_layer (tenant_id, layer_code, layer_name, layer_order, description, color, create_time, update_time, deleted) VALUES
(1, 'STG', '数据接入层', 0, '数据接入层，原始数据临时存储', '#909399', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, 'ODS', '原始数据层', 1, '原始数据层，与源系统数据结构保持一致', '#606266', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, 'DWD', '明细数据层', 2, '明细数据层，清洗、规范化后的明细数据', '#409EFF', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, 'DWS', '汇总数据层', 3, '汇总数据层，按主题轻度汇总', '#67C23A', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, 'DIM', '维度数据层', 4, '维度数据层，公共维度表', '#E6A23C', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0),
(1, 'ADS', '应用数据层', 5, '应用数据层，面向应用的指标数据', '#F56C6C', NOW() - INTERVAL '25 days', NOW() - INTERVAL '25 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 19. wh_model - 数仓模型 (≥15条)
-- ==========================================
INSERT INTO wh_model (tenant_id, model_name, model_code, description, layer_type, datasource_id, target_table, source_tables, refresh_strategy, schedule_cron, status, create_time, update_time, deleted) VALUES
-- ODS层
(1, 'ODS用户表', 'ods_user_model', '用户原始数据模型', 'ODS', 17, 'ods_user', 'sys_user', 'FULL', '0 30 0 * * ?', 1, NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days', 0),
(1, 'ODS订单表', 'ods_order_model', '订单原始数据模型', 'ODS', 17, 'ods_order', 'order_info', 'INCREMENTAL', '0 0 0 * * ?', 1, NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, 'ODS商品表', 'ods_product_model', '商品原始数据模型', 'ODS', 17, 'ods_product', 'product_info', 'FULL', '0 30 1 * * ?', 1, NOW() - INTERVAL '19 days', NOW() - INTERVAL '2 days', 0),
-- DWD层
(1, 'DWD订单明细', 'dwd_order_detail_model', '订单明细事实表模型', 'DWD', 17, 'dwd_order_detail', 'ods_order, ods_order_item', 'INCREMENTAL', '0 30 2 * * ?', 1, NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, 'DWD用户行为', 'dwd_user_action_model', '用户行为事实表模型', 'DWD', 17, 'dwd_user_action', 'ods_user_action_log', 'INCREMENTAL', '0 0 3 * * ?', 1, NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
(1, 'DWD支付明细', 'dwd_payment_detail_model', '支付明细事实表模型', 'DWD', 17, 'dwd_payment_detail', 'ods_payment', 'INCREMENTAL', '0 30 3 * * ?', 1, NOW() - INTERVAL '18 days', NOW() - INTERVAL '1 days', 0),
-- DWS层
(1, 'DWS销售日汇总', 'dws_sales_daily_model', '销售日汇总模型', 'DWS', 17, 'dws_sales_daily', 'dwd_order_detail', 'INCREMENTAL', '0 30 4 * * ?', 1, NOW() - INTERVAL '17 days', NOW() - INTERVAL '1 days', 0),
(1, 'DWS用户日汇总', 'dws_user_daily_model', '用户日活汇总模型', 'DWS', 17, 'dws_user_daily', 'dwd_user_action', 'INCREMENTAL', '0 0 5 * * ?', 1, NOW() - INTERVAL '17 days', NOW() - INTERVAL '1 days', 0),
(1, 'DWS商品日汇总', 'dws_product_daily_model', '商品销售日汇总', 'DWS', 17, 'dws_product_daily', 'dwd_order_detail', 'INCREMENTAL', '0 30 5 * * ?', 1, NOW() - INTERVAL '16 days', NOW() - INTERVAL '2 days', 0),
-- DIM层
(1, 'DIM用户维度', 'dim_user_model', '用户维度表模型', 'DIM', 17, 'dim_user', 'ods_user', 'FULL', '0 0 4 * * ?', 1, NOW() - INTERVAL '16 days', NOW() - INTERVAL '2 days', 0),
(1, 'DIM商品维度', 'dim_product_model', '商品维度表模型', 'DIM', 17, 'dim_product', 'ods_product', 'FULL', '0 30 4 * * ?', 1, NOW() - INTERVAL '15 days', NOW() - INTERVAL '2 days', 0),
(1, 'DIM日期维度', 'dim_date_model', '日期维度表模型', 'DIM', 17, 'dim_date', 'calendar', 'FULL', '0 0 1 * * 1', 1, NOW() - INTERVAL '15 days', NOW() - INTERVAL '20 days', 0),
(1, 'DIM地域维度', 'dim_region_model', '地域维度表模型', 'DIM', 17, 'dim_region', 'ods_region', 'FULL', '0 0 2 * * 1', 1, NOW() - INTERVAL '14 days', NOW() - INTERVAL '15 days', 0),
-- ADS层
(1, 'ADS营收报表', 'ads_revenue_model', '营收报表模型', 'ADS', 17, 'ads_revenue_report', 'dws_sales_daily', 'INCREMENTAL', '0 0 6 * * ?', 1, NOW() - INTERVAL '14 days', NOW() - INTERVAL '1 days', 0),
(1, 'ADS用户报表', 'ads_user_report_model', '用户分析报表模型', 'ADS', 17, 'ads_user_report', 'dws_user_daily, dim_user', 'INCREMENTAL', '0 30 6 * * ?', 1, NOW() - INTERVAL '13 days', NOW() - INTERVAL '1 days', 0),
(1, 'ADS商品报表', 'ads_product_report_model', '商品分析报表模型', 'ADS', 17, 'ads_product_report', 'dws_product_daily', 'INCREMENTAL', '0 0 7 * * ?', 1, NOW() - INTERVAL '13 days', NOW() - INTERVAL '2 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 20. wh_table - 数仓表 (≥40条)
-- ==========================================
DO $$
DECLARE
    i INT;
    model_cnt INT;
    rand_model_id INT;
    rand_layer VARCHAR(20);
    layer_types VARCHAR[] := ARRAY['ODS', 'DWD', 'DWS', 'DIM', 'ADS', 'STG'];
    table_prefixes VARCHAR[] := ARRAY['ods_', 'dwd_', 'dws_', 'dim_', 'ads_', 'stg_'];
    table_names VARCHAR[] := ARRAY['user', 'order', 'product', 'payment', 'log', 'customer', 'inventory', 'supplier', 'category', 'brand', 'region', 'date', 'sales', 'traffic', 'conversion'];
    t_comments VARCHAR[] := ARRAY['用户表', '订单表', '商品表', '支付表', '日志表', '客户表', '库存表', '供应商表', '分类表', '品牌表', '地域表', '日期表', '销售表', '流量表', '转化表'];
BEGIN
    SELECT COUNT(*) INTO model_cnt FROM wh_model WHERE tenant_id = 1 AND status = 1;
    
    -- 每个模型生成2-3张表
    FOR i IN 1..45 LOOP
        rand_model_id := FLOOR(1 + random() * model_cnt)::INT;
        rand_layer := layer_types[FLOOR(1 + random() * 6)::INT];
        
        INSERT INTO wh_table (tenant_id, model_id, table_name, table_comment, layer_type, row_count, table_size, last_refresh_time, create_time, update_time, deleted)
        VALUES (
            1,
            rand_model_id,
            table_prefixes[FLOOR(1 + random() * 6)::INT] || table_names[FLOOR(1 + random() * 15)::INT] || '_' || i,
            t_comments[FLOOR(1 + random() * 15)::INT] || '(' || i || ')',
            rand_layer,
            FLOOR(100 + random() * 10000000)::BIGINT,
            FLOOR(10240 + random() * 10737418240)::BIGINT,
            NOW() - (random() * 2 || ' days')::interval,
            NOW() - (random() * 25 || ' days')::interval,
            NOW() - (random() * 5 || ' days')::interval,
            0
        );
    END LOOP;
END$$;

-- ==========================================
-- 21. wf_definition - 工作流定义 (≥10条)
-- ==========================================
INSERT INTO wf_definition (tenant_id, wf_name, wf_code, description, category, schedule_cron, status, version, create_time, update_time, deleted) VALUES
(1, '用户数据同步工作流', 'user_data_sync_wf', '用户数据全链路同步工作流', '数据同步', '0 30 0 * * ?', 1, 1, NOW() - INTERVAL '20 days', NOW() - INTERVAL '2 days', 0),
(1, '订单ETL工作流', 'order_etl_wf', '订单数据ETL处理工作流', '数据同步', '0 0 0 * * ?', 1, 1, NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 days', 0),
(1, '数据质量检查工作流', 'quality_check_wf', '全面数据质量检查工作流', '质量检查', '0 0 2 * * ?', 1, 1, NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, '每日报表生成工作流', 'daily_report_wf', '每日运营报表生成工作流', '报表生成', '0 0 6 * * ?', 1, 1, NOW() - INTERVAL '19 days', NOW() - INTERVAL '1 days', 0),
(1, '用户画像计算工作流', 'user_profile_wf', '用户画像标签计算工作流', '数据同步', '0 0 8 * * ?', 1, 1, NOW() - INTERVAL '18 days', NOW() - INTERVAL '2 days', 0),
(1, '数据归档工作流', 'data_archive_wf', '历史数据归档工作流', '数据同步', '0 0 3 * * ?', 1, 1, NOW() - INTERVAL '18 days', NOW() - INTERVAL '3 days', 0),
(1, '周质量报告工作流', 'weekly_quality_wf', '周度数据质量报告生成', '质量检查', '0 0 3 ? * MON', 1, 1, NOW() - INTERVAL '17 days', NOW() - INTERVAL '2 days', 0),
(1, '月度运营报告工作流', 'monthly_ops_wf', '月度运营报告生成', '报表生成', '0 0 7 1 * ?', 1, 1, NOW() - INTERVAL '17 days', NOW() - INTERVAL '5 days', 0),
(1, '数据备份工作流', 'data_backup_wf', '数据库备份工作流', '系统运维', '0 0 2 * * ?', 1, 1, NOW() - INTERVAL '16 days', NOW() - INTERVAL '1 days', 0),
(1, '监控告警工作流', 'monitor_alert_wf', '系统监控告警处理', '系统运维', '0 */5 * * * ?', 1, 1, NOW() - INTERVAL '16 days', NOW() - INTERVAL '1 days', 0),
(1, '元数据同步工作流', 'metadata_sync_wf', '元数据采集同步工作流', '数据同步', '0 0 1 * * ?', 1, 1, NOW() - INTERVAL '15 days', NOW() - INTERVAL '2 days', 0),
(1, '财务对账工作流', 'finance_recon_wf', '每日财务对账工作流', '质量检查', '0 0 5 * * ?', 1, 1, NOW() - INTERVAL '15 days', NOW() - INTERVAL '2 days', 0)
ON CONFLICT DO NOTHING;

-- ==========================================
-- 22. sql_history - SQL执行历史 (≥50条)
-- ==========================================
DO $$
DECLARE
    i INT;
    ds_cnt INT;
    rand_ds_id INT;
    rand_sql_type VARCHAR(20);
    rand_status INT;
    exec_time TIMESTAMP;
    sql_types VARCHAR[] := ARRAY['SELECT', 'INSERT', 'UPDATE', 'DELETE', 'CREATE', 'ALTER', 'DROP'];
    status_arr INT[] := ARRAY[1, 0];
    sample_sqls TEXT[] := ARRAY[
        'SELECT * FROM sys_user WHERE status = 1 LIMIT 100',
        'SELECT COUNT(*) FROM order_info WHERE create_time >= NOW() - INTERVAL ''1 day''',
        'INSERT INTO user_profile (user_id, nickname) VALUES (1, ''test'')',
        'UPDATE product_info SET price = price * 1.1 WHERE category_id = 10',
        'DELETE FROM user_login_log WHERE create_time < NOW() - INTERVAL ''90 days''',
        'SELECT u.username, COUNT(o.id) as order_count FROM sys_user u LEFT JOIN order_info o ON u.id = o.user_id GROUP BY u.id',
        'CREATE TABLE IF NOT EXISTS temp_table (id BIGSERIAL PRIMARY KEY, name VARCHAR(100))',
        'SELECT * FROM dwd_order_detail WHERE dt = ''2024-01-15'' LIMIT 1000',
        'SELECT SUM(total_amount) FROM order_info WHERE order_status = ''COMPLETED''',
        'ALTER TABLE user_profile ADD COLUMN IF NOT EXISTS avatar VARCHAR(255)',
        'SELECT * FROM dim_user WHERE user_level = ''VIP''',
        'INSERT INTO catalog_tag (tag_name, tag_code) VALUES (''新标签'', ''new_tag'')',
        'UPDATE quality_rule SET threshold = 95 WHERE rule_type = ''NOT_NULL''',
        'SELECT table_name, row_count FROM meta_table ORDER BY row_count DESC LIMIT 10',
        'SELECT DATE_TRUNC(''day'', create_time) as dt, COUNT(*) FROM etl_task WHERE status = ''SUCCESS'' GROUP BY dt ORDER BY dt DESC'
    ];
BEGIN
    SELECT COUNT(*) INTO ds_cnt FROM data_source WHERE tenant_id = 1 AND status = 1;
    
    FOR i IN 1..60 LOOP
        rand_ds_id := FLOOR(1 + random() * ds_cnt)::INT;
        
        -- 状态分布
        IF random() < 0.85 THEN
            rand_status := 1;
        ELSE
            rand_status := 0;
        END IF;
        
        exec_time := NOW() - (random() * 30 || ' days')::interval;
        
        INSERT INTO sql_history (tenant_id, datasource_id, sql_content, sql_type, execute_status, execute_time, affected_rows, result_summary, error_message, user_id, database_name, schema_name, create_time, update_time, deleted)
        VALUES (
            '1',
            rand_ds_id,
            sample_sqls[FLOOR(1 + random() * 15)::INT],
            sql_types[FLOOR(1 + random() * 7)::INT],
            rand_status,
            FLOOR(10 + random() * 30000)::BIGINT,
            FLOOR(0 + random() * 10000)::BIGINT,
            CASE WHEN rand_status = 1 THEN '执行成功，返回' || FLOOR(0 + random() * 1000)::INT || '条记录' ELSE NULL END,
            CASE WHEN rand_status = 0 THEN '语法错误或执行异常' ELSE NULL END,
            1,
            'datahub',
            'public',
            exec_time,
            exec_time,
            0
        );
    END LOOP;
END$$;

-- ==========================================
-- 数据量验证
-- ==========================================
SELECT 'data_source' as table_name, COUNT(*) as record_count FROM data_source WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'meta_database', COUNT(*) FROM meta_database WHERE tenant_id = '1' AND deleted = 0
UNION ALL
SELECT 'meta_table', COUNT(*) FROM meta_table WHERE tenant_id = '1' AND deleted = 0
UNION ALL
SELECT 'meta_column', COUNT(*) FROM meta_column WHERE tenant_id = '1' AND deleted = 0
UNION ALL
SELECT 'quality_rule', COUNT(*) FROM quality_rule WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'quality_task', COUNT(*) FROM quality_task WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'quality_task_log', COUNT(*) FROM quality_task_log WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'quality_report', COUNT(*) FROM quality_report WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'etl_pipeline', COUNT(*) FROM etl_pipeline WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'etl_task', COUNT(*) FROM etl_task WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'scheduler_job', COUNT(*) FROM scheduler_job WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'scheduler_log', COUNT(*) FROM scheduler_log WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'catalog_category', COUNT(*) FROM catalog_category WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'catalog_asset', COUNT(*) FROM catalog_asset WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'catalog_tag', COUNT(*) FROM catalog_tag WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'bi_dashboard', COUNT(*) FROM bi_dashboard WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'bi_chart', COUNT(*) FROM bi_chart WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'wh_layer', COUNT(*) FROM wh_layer WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'wh_model', COUNT(*) FROM wh_model WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'wh_table', COUNT(*) FROM wh_table WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'wf_definition', COUNT(*) FROM wf_definition WHERE tenant_id = 1 AND deleted = 0
UNION ALL
SELECT 'sql_history', COUNT(*) FROM sql_history WHERE tenant_id = '1' AND deleted = 0
ORDER BY table_name;
