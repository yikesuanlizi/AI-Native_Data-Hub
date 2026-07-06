package com.dataphub.sqlstudio.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.sqlstudio.entity.SqlHistory;
import com.dataphub.sqlstudio.mapper.SqlHistoryMapper;
import com.dataphub.sqlstudio.service.SqlHistoryService;
import org.springframework.stereotype.Service;

/**
 * SQL 历史服务实现
 *
 * @author DataHub
 */
@Service
public class SqlHistoryServiceImpl extends ServiceImpl<SqlHistoryMapper, SqlHistory> implements SqlHistoryService {

    @Override
    public IPage<SqlHistory> page(long pageNum, long pageSize, Long userId, Long datasourceId) {
        Page<SqlHistory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SqlHistory> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(SqlHistory::getUserId, userId);
        }
        if (datasourceId != null) {
            wrapper.eq(SqlHistory::getDatasourceId, datasourceId);
        }
        wrapper.orderByDesc(SqlHistory::getCreateTime);
        return this.page(page, wrapper);
    }
}
