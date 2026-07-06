package com.dataphub.metadata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.metadata.entity.MetaTable;
import com.dataphub.metadata.mapper.MetaTableMapper;
import com.dataphub.metadata.service.MetaTableService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 元数据表服务实现
 *
 * @author DataHub
 */
@Service
public class MetaTableServiceImpl extends ServiceImpl<MetaTableMapper, MetaTable> implements MetaTableService {

    @Override
    public IPage<MetaTable> pageByDbId(long pageNum, long pageSize, Long dbId, String tableName) {
        Page<MetaTable> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MetaTable> wrapper = new LambdaQueryWrapper<MetaTable>()
                .eq(MetaTable::getDatasourceId, dbId);
        if (StringUtils.hasText(tableName)) {
            wrapper.like(MetaTable::getTableName, tableName);
        }
        wrapper.orderByAsc(MetaTable::getTableName);
        return this.page(page, wrapper);
    }

    @Override
    public IPage<MetaTable> searchByName(long pageNum, long pageSize, String tableName) {
        Page<MetaTable> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MetaTable> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(tableName)) {
            wrapper.like(MetaTable::getTableName, tableName);
        }
        wrapper.orderByDesc(MetaTable::getCreateTime);
        return this.page(page, wrapper);
    }
}
