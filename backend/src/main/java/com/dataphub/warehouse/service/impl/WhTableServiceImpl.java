package com.dataphub.warehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.ResultCode;
import com.dataphub.warehouse.engine.WhExecutionEngine;
import com.dataphub.warehouse.entity.WhTable;
import com.dataphub.warehouse.mapper.WhTableMapper;
import com.dataphub.warehouse.service.WhTableService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 数仓表服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WhTableServiceImpl extends ServiceImpl<WhTableMapper, WhTable> implements WhTableService {

    private final WhExecutionEngine whExecutionEngine;

    @Override
    public List<WhTable> listByModel(Long modelId) {
        LambdaQueryWrapper<WhTable> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WhTable::getModelId, modelId);
        wrapper.orderByDesc(WhTable::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public WhTable getDetail(Long id) {
        WhTable table = baseMapper.selectById(id);
        if (table == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓表不存在");
        }
        return table;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(WhTable table) {
        baseMapper.insert(table);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WhTable table) {
        WhTable existing = baseMapper.selectById(table.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓表不存在");
        }
        baseMapper.updateById(table);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WhTable existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓表不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public void refreshMetadata(Long id) {
        // 委托给执行引擎：查询 information_schema/pg_class 并更新 column_json/row_count/table_size
        whExecutionEngine.executeRefreshMetadata(id);
    }

}
