package com.dataphub.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.workflow.engine.WfExecutionEngine;
import com.dataphub.workflow.entity.WfDefinition;
import com.dataphub.workflow.entity.WfInstance;
import com.dataphub.workflow.mapper.WfDefinitionMapper;
import com.dataphub.workflow.service.WfDefinitionService;
import com.dataphub.workflow.service.WfInstanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * 工作流定义服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WfDefinitionServiceImpl extends ServiceImpl<WfDefinitionMapper, WfDefinition> implements WfDefinitionService {

    /** 调度引擎，@Lazy 打破与 WfExecutionEngine 的循环依赖 */
    @Autowired
    @Lazy
    private WfExecutionEngine wfExecutionEngine;

    @Autowired
    private WfInstanceService wfInstanceService;

    /** 执行引擎线程池：工作流异步执行专用，已挂载 TenantContextTaskDecorator 传递租户上下文 */
    @Autowired
    @Qualifier("engineExecutor")
    private Executor engineExecutor;

    @Override
    public PageResult<WfDefinition> list(int pageNum, int pageSize, String keyword, String category, Integer status) {
        LambdaQueryWrapper<WfDefinition> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(WfDefinition::getWfName, keyword)
                    .or().like(WfDefinition::getWfCode, keyword));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(WfDefinition::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(WfDefinition::getStatus, status);
        }
        wrapper.orderByDesc(WfDefinition::getCreateTime);

        Page<WfDefinition> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public WfDefinition getDetailById(Long id) {
        WfDefinition definition = baseMapper.selectById(id);
        if (definition == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流定义不存在");
        }
        return definition;
    }

    @Override
    public void create(WfDefinition definition) {
        // 新建定义默认禁用，版本号默认 1
        if (definition.getStatus() == null) {
            definition.setStatus(0);
        }
        if (definition.getVersion() == null) {
            definition.setVersion(1);
        }
        baseMapper.insert(definition);
    }

    @Override
    public void update(WfDefinition definition) {
        WfDefinition existing = baseMapper.selectById(definition.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流定义不存在");
        }
        baseMapper.updateById(definition);
    }

    @Override
    public void delete(Long id) {
        WfDefinition existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流定义不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public void publish(Long id) {
        WfDefinition existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流定义不存在");
        }
        WfDefinition update = new WfDefinition();
        update.setId(id);
        update.setStatus(1);
        baseMapper.updateById(update);
    }

    @Override
    public WfDefinition copy(Long id) {
        WfDefinition existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流定义不存在");
        }
        WfDefinition copy = new WfDefinition();
        copy.setTenantId(existing.getTenantId());
        // 新名称加 _copy 后缀
        copy.setWfName(existing.getWfName() + "_copy");
        // 编码加 _copy 后缀，避免唯一约束冲突
        copy.setWfCode(existing.getWfCode() + "_copy");
        copy.setDescription(existing.getDescription());
        copy.setCategory(existing.getCategory());
        copy.setDagJson(existing.getDagJson());
        copy.setScheduleCron(existing.getScheduleCron());
        // 复制后默认禁用，版本重置为 1
        copy.setStatus(0);
        copy.setVersion(1);
        baseMapper.insert(copy);
        return copy;
    }

    @Override
    public Long execute(Long id) {
        WfDefinition def = baseMapper.selectById(id);
        if (def == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流定义不存在");
        }
        // 并发保护：检查是否已有 RUNNING/PENDING 状态的未完成实例
        LambdaQueryWrapper<WfInstance> runningWrapper = new LambdaQueryWrapper<>();
        runningWrapper.eq(WfInstance::getWfId, id)
                .in(WfInstance::getStatus, "RUNNING", "PENDING");
        long runningCount = wfInstanceService.count(runningWrapper);
        if (runningCount > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "工作流已有正在执行的实例，请等待完成后再触发");
        }
        // 先同步创建 RUNNING 实例并落库，拿到可轮询的 instanceId 立即返回给前端；
        // 再把实际节点执行提交到 engineExecutor 异步线程池，避免阻塞 Tomcat 主线程。
        // 租户上下文由 TenantContextTaskDecorator 自动传递到异步线程。
        Long instanceId = wfExecutionEngine.createRunningInstance(id, "MANUAL");
        CompletableFuture.runAsync(() -> wfExecutionEngine.executeExistingInstance(instanceId), engineExecutor);
        return instanceId;
    }

}
