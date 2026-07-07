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
    SELECT COUNT(*) INTO model_cnt FROM wh_model WHERE tenant_id = 1 AND status = '1';
    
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
