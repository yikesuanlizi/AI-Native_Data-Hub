package com.dataphub.metadata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.metadata.entity.MetaField;

import java.util.List;

/**
 * 元数据字段服务
 *
 * @author DataHub
 */
public interface MetaFieldService extends IService<MetaField> {

    /**
     * 按表ID查询字段列表
     */
    List<MetaField> listByTableId(Long tableId);
}
