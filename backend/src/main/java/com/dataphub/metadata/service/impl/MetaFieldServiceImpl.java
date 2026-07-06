package com.dataphub.metadata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.metadata.entity.MetaField;
import com.dataphub.metadata.mapper.MetaFieldMapper;
import com.dataphub.metadata.service.MetaFieldService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 元数据字段服务实现
 *
 * @author DataHub
 */
@Service
public class MetaFieldServiceImpl extends ServiceImpl<MetaFieldMapper, MetaField> implements MetaFieldService {

    @Override
    public List<MetaField> listByTableId(Long tableId) {
        return this.list(new LambdaQueryWrapper<MetaField>()
                .eq(MetaField::getTableId, tableId)
                .orderByAsc(MetaField::getId));
    }
}
