package com.dataphub.warehouse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.warehouse.entity.WhTable;

import java.util.List;

/**
 * 数仓表服务
 *
 * @author DataHub
 */
public interface WhTableService extends IService<WhTable> {

    /**
     * 按模型查询数仓表列表
     */
    List<WhTable> listByModel(Long modelId);

    /**
     * 查询数仓表详情
     */
    WhTable getDetail(Long id);

    /**
     * 新增数仓表
     */
    void create(WhTable table);

    /**
     * 修改数仓表
     */
    void update(WhTable table);

    /**
     * 删除数仓表
     */
    void delete(Long id);

    /**
     * 刷新元数据：查询 information_schema/pg_class 并更新 column_json/row_count/table_size
     */
    void refreshMetadata(Long id);

}
