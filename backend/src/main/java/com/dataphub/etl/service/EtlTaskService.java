package com.dataphub.etl.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.etl.entity.EtlTask;

/**
 * ETL 任务实例服务
 *
 * @author DataHub
 */
public interface EtlTaskService extends IService<EtlTask> {

    /**
     * 分页查询任务实例
     *
     * @param pageNum     页码
     * @param pageSize    每页大小
     * @param pipelineId  流水线 ID（可选）
     * @param status      任务状态（可选）
     * @param triggerType 触发类型（可选）
     */
    PageResult<EtlTask> list(int pageNum, int pageSize, Long pipelineId, String status, String triggerType);

    /**
     * 查询任务详情
     */
    EtlTask getById(Long id);

    /**
     * 取消任务（仅修改状态为 CANCELED）
     */
    void cancel(Long id);

    /**
     * 重试任务（仅修改状态为 PENDING，等待后续调度执行）
     */
    void retry(Long id);

}
