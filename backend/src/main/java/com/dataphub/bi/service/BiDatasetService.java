package com.dataphub.bi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.bi.entity.BiDataset;
import com.dataphub.common.PageResult;

/**
 * BI 数据集服务
 *
 * @author DataHub
 */
public interface BiDatasetService extends IService<BiDataset> {

    /**
     * 分页查询数据集
     *
     * @param pageNum       页码
     * @param pageSize      每页大小
     * @param keyword       名称/编码模糊关键字
     * @param datasetType   数据集类型：SQL/VIEW/TABLE
     * @param datasourceId  关联数据源ID
     */
    PageResult<BiDataset> list(int pageNum, int pageSize, String keyword, String datasetType, Long datasourceId);

    /**
     * 查询数据集详情
     */
    BiDataset getById(Long id);

    /**
     * 新增数据集
     */
    void create(BiDataset dataset);

    /**
     * 修改数据集
     */
    void update(BiDataset dataset);

    /**
     * 删除数据集
     */
    void delete(Long id);

    /**
     * 预览数据集数据
     * <p>
     * Phase 4.6 实现：通过 JDBC 实际执行 query_sql，返回前 N 行数据。
     * 返回 JSON 字符串，结构：{"columns": [...], "rows": [...], "total": N, "truncated": bool, "costMs": long}
     * 如果 query_sql 为空或数据源未配置，回退返回 schema_json。
     */
    String preview(Long id);

    /**
     * 获取数据集字段 schema
     */
    String getSchema(Long id);

}
