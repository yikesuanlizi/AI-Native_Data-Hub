package com.dataphub.metadata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.metadata.entity.MetaDatabase;

import java.util.List;

/**
 * 元数据库服务
 *
 * @author DataHub
 */
public interface MetaDatabaseService extends IService<MetaDatabase> {

    /**
     * 根据数据源ID查询数据库列表
     */
    List<MetaDatabase> listByDatasource(Long datasourceId);
}
