package com.dataphub.etl.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.etl.entity.EtlPipeline;

/**
 * ETL 流水线服务
 *
 * @author DataHub
 */
public interface EtlPipelineService extends IService<EtlPipeline> {

    /**
     * 分页查询流水线
     *
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param keyword   名称/编码模糊关键字
     * @param status    状态：1 启用，0 禁用
     */
    PageResult<EtlPipeline> list(int pageNum, int pageSize, String keyword, Integer status);

    /**
     * 查询流水线详情
     */
    EtlPipeline getDetail(Long id);

    /**
     * 新增流水线
     */
    void create(EtlPipeline pipeline);

    /**
     * 修改流水线
     */
    void update(EtlPipeline pipeline);

    /**
     * 删除流水线
     */
    void delete(Long id);

    /**
     * 启用流水线（仅修改状态）
     */
    void start(Long id);

    /**
     * 禁用流水线（仅修改状态）
     */
    void stop(Long id);

}
