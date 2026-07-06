package com.dataphub.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.system.entity.AiModelProvider;

import java.util.List;

/**
 * AI 模型供应商服务
 *
 * @author DataHub
 */
public interface AiModelProviderService extends IService<AiModelProvider> {

    /**
     * 查询所有启用的供应商
     */
    List<AiModelProvider> listEnabled();
}
