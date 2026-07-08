package com.dataphub.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.workflow.entity.WfDefinition;

/**
 * 工作流定义服务
 *
 * @author DataHub
 */
public interface WfDefinitionService extends IService<WfDefinition> {

    /**
     * 分页查询工作流定义
     *
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param keyword   名称/编码模糊关键字
     * @param category  分类
     * @param status    状态：1 启用，0 禁用
     */
    PageResult<WfDefinition> list(int pageNum, int pageSize, String keyword, String category, Integer status);

    /**
     * 查询工作流定义详情
     */
    WfDefinition getDetailById(Long id);

    /**
     * 新增工作流定义
     */
    void create(WfDefinition definition);

    /**
     * 修改工作流定义
     */
    void update(WfDefinition definition);

    /**
     * 删除工作流定义
     */
    void delete(Long id);

    /**
     * 发布工作流（启用，仅修改 status=1）
     */
    void publish(Long id);

    /**
     * 复制工作流定义（新名称加 _copy 后缀，version=1，status=0）
     */
    WfDefinition copy(Long id);

    /**
     * 手动触发执行工作流（MANUAL 触发）。
     * <p>
     * 同步创建 RUNNING 实例并落库后立即返回实例 ID，实际节点执行异步进行。
     *
     * @param id 工作流定义 ID
     * @return 新创建的 RUNNING 实例 ID，供前端轮询进度
     */
    Long execute(Long id);

}
