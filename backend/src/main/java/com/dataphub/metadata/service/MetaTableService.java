package com.dataphub.metadata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.metadata.entity.MetaTable;

/**
 * 元数据表服务
 *
 * @author DataHub
 */
public interface MetaTableService extends IService<MetaTable> {

    /**
     * 按数据库ID分页查询表
     */
    IPage<MetaTable> pageByDbId(long pageNum, long pageSize, Long dbId, String tableName);

    /**
     * 按表名模糊搜索（跨数据源/库）
     */
    IPage<MetaTable> searchByName(long pageNum, long pageSize, String tableName);
}
