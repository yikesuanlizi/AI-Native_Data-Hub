package com.dataphub.warehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.PageResult;
import com.dataphub.warehouse.entity.WhDdlHistory;
import com.dataphub.warehouse.mapper.WhDdlHistoryMapper;
import com.dataphub.warehouse.service.WhDdlHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * DDL 执行历史服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WhDdlHistoryServiceImpl extends ServiceImpl<WhDdlHistoryMapper, WhDdlHistory> implements WhDdlHistoryService {

    @Override
    public List<WhDdlHistory> listByModel(Long modelId) {
        LambdaQueryWrapper<WhDdlHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WhDdlHistory::getModelId, modelId);
        wrapper.orderByDesc(WhDdlHistory::getExecuteTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public PageResult<WhDdlHistory> page(int pageNum, int pageSize, String tableName) {
        LambdaQueryWrapper<WhDdlHistory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(tableName)) {
            wrapper.like(WhDdlHistory::getTableName, tableName);
        }
        wrapper.orderByDesc(WhDdlHistory::getExecuteTime);
        Page<WhDdlHistory> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveHistory(WhDdlHistory history) {
        baseMapper.insert(history);
    }

}
