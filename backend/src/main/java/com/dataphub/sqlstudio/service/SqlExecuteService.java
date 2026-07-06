package com.dataphub.sqlstudio.service;

import com.dataphub.sqlstudio.dto.SqlExecuteDTO;
import com.dataphub.sqlstudio.dto.SqlExecuteResultVO;

/**
 * SQL 执行服务
 * <p>
 * 按数据源配置动态获取连接 → 执行 → 写历史
 *
 * @author DataHub
 */
public interface SqlExecuteService {

    /**
     * 执行 SQL
     */
    SqlExecuteResultVO execute(Long userId, SqlExecuteDTO dto);
}
