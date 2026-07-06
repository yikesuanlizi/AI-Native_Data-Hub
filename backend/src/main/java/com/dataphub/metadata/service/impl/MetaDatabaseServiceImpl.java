package com.dataphub.metadata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.metadata.entity.MetaDatabase;
import com.dataphub.metadata.mapper.MetaDatabaseMapper;
import com.dataphub.metadata.service.MetaDatabaseService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 元数据库服务实现
 *
 * @author DataHub
 */
@Service
public class MetaDatabaseServiceImpl extends ServiceImpl<MetaDatabaseMapper, MetaDatabase> implements MetaDatabaseService {

    @Override
    public List<MetaDatabase> listByDatasource(Long datasourceId) {
        return this.list(new LambdaQueryWrapper<MetaDatabase>()
                .eq(MetaDatabase::getDatasourceId, datasourceId)
                .orderByDesc(MetaDatabase::getCreatedAt));
    }
}
