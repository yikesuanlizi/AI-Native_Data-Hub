package com.dataphub.ai.models;

import com.dataphub.common.AesEncryptor;
import com.dataphub.system.entity.AiModelConfig;
import com.dataphub.system.service.AiModelConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModelConfigService {

    private final AiModelConfigService aiModelConfigService;

    public ModelConfig getDefaultModel(Long tenantId) {
        List<AiModelConfig> configs = aiModelConfigService.listByTenant(tenantId);
        if (configs == null || configs.isEmpty()) {
            return null;
        }
        return configs.stream()
                .filter(c -> c.getIsDefault() != null && c.getIsDefault() == 1)
                .findFirst()
                .map(this::convert)
                .orElseGet(() -> convert(configs.get(0)));
    }

    /**
     * 获取租户下指定类型的模型配置（用于四级分流 L3 小模型层）
     *
     * @param tenantId 租户ID
     * @param modelType 模型类型：small / large / vision 等
     */
    public ModelConfig getModelByType(Long tenantId, String modelType) {
        List<AiModelConfig> configs = aiModelConfigService.listByTenant(tenantId);
        if (configs == null || configs.isEmpty() || modelType == null) {
            return null;
        }
        return configs.stream()
                .filter(c -> modelType.equalsIgnoreCase(c.getModelType()))
                .filter(c -> c.getStatus() == null || c.getStatus() == 1)
                .findFirst()
                .map(this::convert)
                .orElse(null);
    }

    /**
     * 获取小模型（modelType=small），不存在则返回 null
     */
    public ModelConfig getSmallModel(Long tenantId) {
        return getModelByType(tenantId, "small");
    }

    /**
     * 获取大模型（modelType=large），不存在则退化到默认模型
     */
    public ModelConfig getLargeModel(Long tenantId) {
        ModelConfig large = getModelByType(tenantId, "large");
        return large != null ? large : getDefaultModel(tenantId);
    }

    public ModelConfig getModelById(Long id) {
        if (id == null) return null;
        AiModelConfig entity = aiModelConfigService.getById(id);
        return entity != null ? convert(entity) : null;
    }

    private ModelConfig convert(AiModelConfig entity) {
        String decryptedKey = decryptApiKey(entity.getApiKey());
        return new ModelConfig()
                .setId(entity.getId())
                .setTenantId(entity.getTenantId() != null ? Long.parseLong(entity.getTenantId()) : null)
                .setProvider(entity.getProvider())
                .setApiKey(decryptedKey)
                .setBaseUrl(entity.getApiUrl())
                .setModelName(entity.getModelName())
                .setModelType(entity.getModelType())
                .setTemperature(entity.getTemperature() != null ? entity.getTemperature().doubleValue() : 0.7)
                .setMaxTokens(entity.getMaxTokens())
                .setIsDefault(entity.getIsDefault() != null && entity.getIsDefault() == 1);
    }

    private String decryptApiKey(String encrypted) {
        if (encrypted == null || encrypted.isEmpty()) return null;
        try {
            return AesEncryptor.decrypt(encrypted);
        } catch (Exception e) {
            log.warn("API Key 解密失败");
            return encrypted;
        }
    }

}
