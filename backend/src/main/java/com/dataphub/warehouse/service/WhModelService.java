package com.dataphub.warehouse.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.warehouse.entity.WhModel;

import java.util.List;

/**
 * 数仓模型服务
 *
 * @author DataHub
 */
public interface WhModelService extends IService<WhModel> {

    /**
     * 分页查询数仓模型
     *
     * @param pageNum    页码
     * @param pageSize   每页大小
     * @param keyword    模型名称/编码模糊关键字
     * @param layerType  分层类型：ODS/DWD/DWS/ADS
     * @param status     状态：1 启用，0 禁用
     */
    PageResult<WhModel> list(int pageNum, int pageSize, String keyword, String layerType, Integer status);

    /**
     * 查询模型详情
     */
    WhModel getDetail(Long id);

    /**
     * 新增模型
     */
    void create(WhModel model);

    /**
     * 修改模型
     */
    void update(WhModel model);

    /**
     * 删除模型
     */
    void delete(Long id);

    /**
     * 执行 DDL：同步创建 RUNNING 状态历史记录并返回其 historyId，实际 DDL 执行在 aiExecutor 线程池异步进行。
     * 前端可凭返回的 historyId 轮询 DDL 历史状态（SUCCESS/FAILED）。
     *
     * @param id 数仓模型 ID
     * @return RUNNING 状态 DDL 历史记录 ID
     */
    Long executeDdl(Long id);

    /**
     * 按分层类型查询模型列表
     */
    List<WhModel> listByLayer(String layerType);

}
