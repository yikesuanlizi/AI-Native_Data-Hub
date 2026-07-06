package com.dataphub.warehouse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.warehouse.entity.WhLayer;

import java.util.List;

/**
 * 数仓分层配置服务
 *
 * @author DataHub
 */
public interface WhLayerService extends IService<WhLayer> {

    /**
     * 查询全部分层（按 layer_order 升序）
     */
    List<WhLayer> listAll();

    /**
     * 按层级顺序查询分层
     */
    List<WhLayer> listByOrder();

    /**
     * 新增分层
     */
    void create(WhLayer layer);

    /**
     * 修改分层
     */
    void update(WhLayer layer);

    /**
     * 删除分层
     */
    void delete(Long id);

}
