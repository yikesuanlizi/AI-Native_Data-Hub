DO $$
DECLARE
    i INT;
    ds_cnt INT;
    rand_ds_id INT;
    rand_sql_type VARCHAR(20);
    rand_status VARCHAR(32);
    exec_time TIMESTAMP;
    sql_types VARCHAR[] := ARRAY['SELECT', 'INSERT', 'UPDATE', 'DELETE', 'CREATE', 'ALTER', 'DROP'];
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
        
        IF random() < 0.85 THEN
            rand_status := 'SUCCESS';
        ELSE
            rand_status := 'FAILED';
        END IF;
        
        exec_time := NOW() - (random() * 30 || ' days')::interval;
        
        INSERT INTO sql_history (tenant_id, datasource_id, sql_content, sql_type, execute_status, execute_time, affected_rows, result_summary, error_message, user_id, database_name, schema_name, create_time, update_time, deleted)
        VALUES (
            1,
            rand_ds_id,
            sample_sqls[FLOOR(1 + random() * 15)::INT],
            sql_types[FLOOR(1 + random() * 7)::INT],
            rand_status,
            exec_time,
            FLOOR(0 + random() * 10000)::BIGINT,
            CASE WHEN rand_status = 'SUCCESS' THEN '执行成功，返回' || FLOOR(0 + random() * 1000)::INT || '条记录' ELSE NULL END,
            CASE WHEN rand_status = 'FAILED' THEN '语法错误或执行异常' ELSE NULL END,
            1,
            'datahub',
            'public',
            exec_time,
            exec_time,
            0
        );
    END LOOP;
END$$;
