package com.dataphub.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.workflow.entity.WfNodeLog;

import java.util.List;

/**
 * 节点执行日志服务
 *
 * @author DataHub
 */
public interface WfNodeLogService extends IService<WfNodeLog> {

    /**
     * 按实例查询节点执行日志
     */
    List<WfNodeLog> listByInstance(Long instanceId);

    /**
     * 保存节点执行日志
     */
    void saveLog(WfNodeLog nodeLog);

}
