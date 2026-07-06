package com.dataphub.etl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.etl.engine.EtlExecutionEngine;
import com.dataphub.etl.entity.EtlPipeline;
import com.dataphub.etl.mapper.EtlPipelineMapper;
import com.dataphub.etl.service.EtlPipelineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ETL 流水线服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EtlPipelineServiceImpl extends ServiceImpl<EtlPipelineMapper, EtlPipeline> implements EtlPipelineService {

    private final EtlExecutionEngine executionEngine;

    @Override
    public PageResult<EtlPipeline> list(int pageNum, int pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<EtlPipeline> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(EtlPipeline::getPipelineName, keyword)
                    .or().like(EtlPipeline::getPipelineCode, keyword));
        }
        if (status != null) {
            wrapper.eq(EtlPipeline::getStatus, status);
        }
        wrapper.orderByDesc(EtlPipeline::getCreateTime);

        Page<EtlPipeline> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public EtlPipeline getDetail(Long id) {
        EtlPipeline pipeline = baseMapper.selectById(id);
        if (pipeline == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        return pipeline;
    }

    @Override
    public void create(EtlPipeline pipeline) {
        // 默认状态：启用
        if (pipeline.getStatus() == null) {
            pipeline.setStatus(1);
        }
        baseMapper.insert(pipeline);
    }

    @Override
    public void update(EtlPipeline pipeline) {
        EtlPipeline existing = baseMapper.selectById(pipeline.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        baseMapper.updateById(pipeline);
    }

    @Override
    public void delete(Long id) {
        EtlPipeline existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public void start(Long id) {
        EtlPipeline existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        // 先启用流水线
        EtlPipeline update = new EtlPipeline();
        update.setId(id);
        update.setStatus(1);
        baseMapper.updateById(update);
        // 触发实际执行（同步）
        executionEngine.executePipeline(id, "MANUAL");
    }

    @Override
    public void stop(Long id) {
        EtlPipeline existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        EtlPipeline update = new EtlPipeline();
        update.setId(id);
        update.setStatus(0);
        baseMapper.updateById(update);
    }

}
