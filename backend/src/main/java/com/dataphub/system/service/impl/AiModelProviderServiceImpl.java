package com.dataphub.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.system.entity.AiModelProvider;
import com.dataphub.system.mapper.AiModelProviderMapper;
import com.dataphub.system.service.AiModelProviderService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI 模型供应商服务实现
 *
 * @author DataHub
 */
@Service
public class AiModelProviderServiceImpl extends ServiceImpl<AiModelProviderMapper, AiModelProvider> implements AiModelProviderService {

    @Override
    public List<AiModelProvider> listEnabled() {
        return this.list(new LambdaQueryWrapper<AiModelProvider>()
                .eq(AiModelProvider::getStatus, 1)
                .orderByAsc(AiModelProvider::getId));
    }
}
