package com.dataphub.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.workflow.entity.WfInstance;
import com.dataphub.workflow.entity.WfNodeLog;

import java.util.List;

/**
 * 工作流实例服务
 *
 * @author DataHub
 */
public interface WfInstanceService extends IService<WfInstance> {

    /**
     * 分页查询工作流实例
     *
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param wfId      工作流定义 ID
     * @param status    实例状态
     * @param triggerType 触发类型
     */
    PageResult<WfInstance> list(int pageNum, int pageSize, Long wfId, String status, String triggerType);

    /**
     * 查询实例详情
     */
    WfInstance getById(Long id);

    /**
     * 取消实例（仅修改状态为 CANCELED，不实际执行）
     */
    void cancel(Long id);

    /**
     * 重试实例：基于原实例对应的工作流定义重新创建 RUNNING 实例并异步执行。
     * <p>
     * 同步创建 RUNNING 实例并落库后立即返回新实例 ID，实际节点执行异步进行。
     *
     * @param id 原实例 ID
     * @return 新创建的 RUNNING 实例 ID，供前端轮询进度
     */
    Long retry(Long id);

    /**
     * 查询实例下的节点执行日志
     */
    List<WfNodeLog> listNodeLogs(Long instanceId);

}
