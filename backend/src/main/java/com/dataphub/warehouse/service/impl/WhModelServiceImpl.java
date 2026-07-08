package com.dataphub.warehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.warehouse.engine.WhExecutionEngine;
import com.dataphub.warehouse.entity.WhDdlHistory;
import com.dataphub.warehouse.entity.WhModel;
import com.dataphub.warehouse.mapper.WhModelMapper;
import com.dataphub.warehouse.service.WhDdlHistoryService;
import com.dataphub.warehouse.service.WhModelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * 数仓模型服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WhModelServiceImpl extends ServiceImpl<WhModelMapper, WhModel> implements WhModelService {

    private final WhDdlHistoryService whDdlHistoryService;
    private final WhExecutionEngine whExecutionEngine;

    /**
     * 执行引擎线程池：数仓 DDL 异步执行专用，已挂载 TenantContextTaskDecorator 传递租户上下文
     */
    @Autowired
    @Qualifier("engineExecutor")
    private Executor engineExecutor;

    @Override
    public PageResult<WhModel> list(int pageNum, int pageSize, String keyword, String layerType, Integer status) {
        LambdaQueryWrapper<WhModel> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(WhModel::getModelName, keyword)
                    .or().like(WhModel::getModelCode, keyword));
        }
        if (StringUtils.hasText(layerType)) {
            wrapper.eq(WhModel::getLayerType, layerType);
        }
        if (status != null) {
            wrapper.eq(WhModel::getStatus, status);
        }
        wrapper.orderByDesc(WhModel::getCreateTime);

        Page<WhModel> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public WhModel getDetail(Long id) {
        WhModel model = baseMapper.selectById(id);
        if (model == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓模型不存在");
        }
        // 附加最近一次执行时间（取最新一条 DDL 历史）
        List<WhDdlHistory> histories = whDdlHistoryService.listByModel(id);
        if (histories != null && !histories.isEmpty()) {
            model.setLastExecuteTime(histories.get(0).getExecuteTime());
        }
        return model;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(WhModel model) {
        // 校验编码唯一
        long count = this.count(new LambdaQueryWrapper<WhModel>()
                .eq(WhModel::getModelCode, model.getModelCode()));
        if (count > 0) {
            throw new BusinessException("模型编码已存在");
        }
        if (model.getStatus() == null) {
            model.setStatus(1);
        }
        if (!StringUtils.hasText(model.getRefreshStrategy())) {
            model.setRefreshStrategy("FULL");
        }
        baseMapper.insert(model);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WhModel model) {
        WhModel existing = baseMapper.selectById(model.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓模型不存在");
        }
        baseMapper.updateById(model);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WhModel existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓模型不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public Long executeDdl(Long id) {
        WhModel model = baseMapper.selectById(id);
        if (model == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓模型不存在");
        }
        // 并发保护：检查是否已有 RUNNING/PENDING 状态的未完成 DDL
        LambdaQueryWrapper<WhDdlHistory> runningWrapper = new LambdaQueryWrapper<>();
        runningWrapper.eq(WhDdlHistory::getModelId, id)
                .in(WhDdlHistory::getExecuteStatus, "RUNNING", "PENDING");
        long runningCount = whDdlHistoryService.count(runningWrapper);
        if (runningCount > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "模型已有正在执行的 DDL 任务，请等待完成后再触发");
        }
        // 1. 同步创建一条 RUNNING 状态的 DDL 历史记录并持久化，让 HTTP 请求立即响应（不等待执行完成）
        WhDdlHistory history = whExecutionEngine.createRunningHistory(id);
        // 2. 实际 DDL 执行提交到 engineExecutor 线程池异步运行，完成后回写历史记录最终状态（SUCCESS/FAILED）
        //    使用 CompletableFuture.runAsync 而非 @Async，避免代理自调用问题，且 TenantContextTaskDecorator 仍生效
        CompletableFuture.runAsync(() -> whExecutionEngine.executeDdlAndUpdateHistory(history), engineExecutor);
        // 3. 立即返回 RUNNING 历史记录 ID，前端可凭此轮询历史状态
        return history.getId();
    }

    @Override
    public List<WhModel> listByLayer(String layerType) {
        LambdaQueryWrapper<WhModel> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(layerType)) {
            wrapper.eq(WhModel::getLayerType, layerType);
        }
        wrapper.orderByDesc(WhModel::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

}
