package com.dataphub.warehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.ResultCode;
import com.dataphub.warehouse.entity.WhLayer;
import com.dataphub.warehouse.mapper.WhLayerMapper;
import com.dataphub.warehouse.service.WhLayerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 数仓分层配置服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WhLayerServiceImpl extends ServiceImpl<WhLayerMapper, WhLayer> implements WhLayerService {

    @Override
    public List<WhLayer> listAll() {
        LambdaQueryWrapper<WhLayer> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(WhLayer::getLayerOrder);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<WhLayer> listByOrder() {
        return listAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(WhLayer layer) {
        // 校验同租户下编码唯一
        long count = this.count(new LambdaQueryWrapper<WhLayer>()
                .eq(WhLayer::getLayerCode, layer.getLayerCode()));
        if (count > 0) {
            throw new BusinessException("分层编码已存在");
        }
        if (layer.getLayerOrder() == null) {
            layer.setLayerOrder(0);
        }
        baseMapper.insert(layer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WhLayer layer) {
        WhLayer existing = baseMapper.selectById(layer.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓分层不存在");
        }
        baseMapper.updateById(layer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WhLayer existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓分层不存在");
        }
        baseMapper.deleteById(id);
    }

}
