package com.dataphub.sqlstudio.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.sqlstudio.entity.SqlHistory;

/**
 * SQL 历史服务
 *
 * @author DataHub
 */
public interface SqlHistoryService extends IService<SqlHistory> {

    /**
     * 分页查询（按用户 + 可选数据源）
     */
    IPage<SqlHistory> page(long pageNum, long pageSize, Long userId, Long datasourceId);
}
