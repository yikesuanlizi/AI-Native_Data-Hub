package com.dataphub.warehouse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.warehouse.entity.WhDdlHistory;

import java.util.List;

/**
 * DDL 执行历史服务
 *
 * @author DataHub
 */
public interface WhDdlHistoryService extends IService<WhDdlHistory> {

    /**
     * 按模型查询 DDL 执行历史
     */
    List<WhDdlHistory> listByModel(Long modelId);

    /**
     * 分页查询 DDL 执行历史
     */
    PageResult<WhDdlHistory> page(int pageNum, int pageSize, String tableName);

    /**
     * 保存一条 DDL 执行历史
     */
    void saveHistory(WhDdlHistory history);

}
