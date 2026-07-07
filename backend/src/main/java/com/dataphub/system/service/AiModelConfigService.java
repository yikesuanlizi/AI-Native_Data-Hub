package com.dataphub.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dataphub.common.AesEncryptor;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.common.TenantContext;
import com.dataphub.system.entity.AiModelConfig;
import com.dataphub.system.entity.AiModelProvider;
import com.dataphub.system.mapper.AiModelConfigMapper;
import com.dataphub.system.mapper.AiModelProviderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiModelConfigService {

    private final AiModelConfigMapper aiModelConfigMapper;
    private final AiModelProviderMapper aiModelProviderMapper;

    public PageResult<AiModelConfig> list(int pageNum, int pageSize, String provider, String modelType) {
        LambdaQueryWrapper<AiModelConfig> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(provider)) {
            wrapper.eq(AiModelConfig::getProvider, provider);
        }
        if (StringUtils.hasText(modelType)) {
            wrapper.eq(AiModelConfig::getModelType, modelType);
        }
        wrapper.orderByDesc(AiModelConfig::getIsDefault)
                .orderByDesc(AiModelConfig::getCreateTime);

        Page<AiModelConfig> page = aiModelConfigMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        page.getRecords().forEach(c -> {
            c.setHasApiKey(c.getApiKey() != null && !c.getApiKey().isEmpty());
            c.setApiKey(null);
        });
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    public AiModelConfig getById(Long id) {
        AiModelConfig config = aiModelConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException(ResultCode.MODEL_CONFIG_NOT_FOUND);
        }
        config.setHasApiKey(config.getApiKey() != null && !config.getApiKey().isEmpty());
        config.setApiKey(null);
        config.setPlainApiKey(null);
        return config;
    }

    public void create(AiModelConfig config) {
        if (config.getPlainApiKey() != null && !config.getPlainApiKey().isEmpty()) {
            config.setApiKey(AesEncryptor.encrypt(config.getPlainApiKey()));
        }
        if (config.getIsDefault() != null && config.getIsDefault() == 1) {
            clearDefault();
        }
        aiModelConfigMapper.insert(config);
    }

    public void update(AiModelConfig config) {
        AiModelConfig existing = aiModelConfigMapper.selectById(config.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.MODEL_CONFIG_NOT_FOUND);
        }
        if (config.getPlainApiKey() != null && !config.getPlainApiKey().isEmpty()) {
            config.setApiKey(AesEncryptor.encrypt(config.getPlainApiKey()));
        }
        if (config.getIsDefault() != null && config.getIsDefault() == 1) {
            clearDefault();
        }
        aiModelConfigMapper.updateById(config);
    }

    public void delete(Long id) {
        AiModelConfig existing = aiModelConfigMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.MODEL_CONFIG_NOT_FOUND);
        }
        aiModelConfigMapper.deleteById(id);
    }

    public boolean testConnection(AiModelConfig config) {
        String apiKey = config.getPlainApiKey();
        if (apiKey == null && config.getId() != null) {
            AiModelConfig existing = aiModelConfigMapper.selectById(config.getId());
            if (existing != null && existing.getApiKey() != null) {
                apiKey = AesEncryptor.decrypt(existing.getApiKey());
            }
        }
        if (apiKey == null || apiKey.isEmpty()) {
            throw new BusinessException("API Key 不能为空");
        }

        String apiUrl = config.getApiUrl();
        if (!StringUtils.hasText(apiUrl)) {
            apiUrl = buildDefaultApiUrl(config.getProvider());
        }

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(config.getTimeout() != null ? config.getTimeout() : 10))
                    .build();

            String requestBody = buildTestRequestBody(config);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(config.getTimeout() != null ? config.getTimeout() : 10))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return true;
            } else {
                throw new BusinessException(ResultCode.MODEL_CONNECT_FAIL.getCode(),
                        "模型连接失败，HTTP状态码: " + response.statusCode());
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.warn("模型连接测试失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.MODEL_CONNECT_FAIL.getCode(),
                    "模型连接失败: " + e.getMessage());
        }
    }

    public AiModelConfig getDefaultModel() {
        LambdaQueryWrapper<AiModelConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiModelConfig::getIsDefault, 1);
        wrapper.eq(AiModelConfig::getStatus, 1);
        wrapper.last("limit 1");
        AiModelConfig config = aiModelConfigMapper.selectOne(wrapper);
        if (config == null) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AiModelConfig::getStatus, 1);
            wrapper.orderByDesc(AiModelConfig::getCreateTime);
            wrapper.last("limit 1");
            config = aiModelConfigMapper.selectOne(wrapper);
        }
        if (config != null) {
            config.setHasApiKey(config.getApiKey() != null && !config.getApiKey().isEmpty());
            config.setApiKey(null);
            config.setPlainApiKey(null);
        }
        return config;
    }

    public List<AiModelConfig> listAvailable() {
        LambdaQueryWrapper<AiModelConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiModelConfig::getStatus, 1);
        wrapper.orderByDesc(AiModelConfig::getIsDefault)
                .orderByAsc(AiModelConfig::getProvider)
                .orderByAsc(AiModelConfig::getModelName);
        List<AiModelConfig> list = aiModelConfigMapper.selectList(wrapper);
        list.forEach(c -> {
            c.setHasApiKey(c.getApiKey() != null && !c.getApiKey().isEmpty());
            c.setApiKey(null);
        });
        return list;
    }

    public List<AiModelProvider> listProviders() {
        LambdaQueryWrapper<AiModelProvider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiModelProvider::getStatus, 1);
        wrapper.orderByAsc(AiModelProvider::getId);
        return aiModelProviderMapper.selectList(wrapper);
    }

    public void setDefault(Long id) {
        AiModelConfig config = aiModelConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException(ResultCode.MODEL_CONFIG_NOT_FOUND);
        }
        clearDefault();
        config.setIsDefault(1);
        aiModelConfigMapper.updateById(config);
    }

    public List<AiModelConfig> listByTenant(Long tenantId) {
        LambdaQueryWrapper<AiModelConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiModelConfig::getStatus, 1);
        if (tenantId != null) {
            wrapper.eq(AiModelConfig::getTenantId, String.valueOf(tenantId));
        }
        wrapper.orderByDesc(AiModelConfig::getIsDefault)
                .orderByDesc(AiModelConfig::getCreateTime);
        return aiModelConfigMapper.selectList(wrapper);
    }

    private void clearDefault() {
        LambdaQueryWrapper<AiModelConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiModelConfig::getIsDefault, 1);
        List<AiModelConfig> defaults = aiModelConfigMapper.selectList(wrapper);
        for (AiModelConfig d : defaults) {
            d.setIsDefault(0);
            aiModelConfigMapper.updateById(d);
        }
    }

    private String buildDefaultApiUrl(String provider) {
        return switch (provider) {
            case "openai" -> "https://api.openai.com/v1/chat/completions";
            case "deepseek" -> "https://api.deepseek.com/v1/chat/completions";
            case "qwen" -> "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
            case "zhipu" -> "https://open.bigmodel.cn/api/paas/v4/chat/completions";
            case "anthropic" -> "https://api.anthropic.com/v1/messages";
            case "ollama" -> "http://localhost:11434/v1/chat/completions";
            default -> "https://api.openai.com/v1/chat/completions";
        };
    }

    private String buildTestRequestBody(AiModelConfig config) {
        return switch (config.getProvider()) {
            case "anthropic" -> "{\"model\": \"" + config.getModelName() + "\", \"max_tokens\": 10, \"messages\": [{\"role\": \"user\", \"content\": \"hi\"}]}";
            default -> "{\"model\": \"" + config.getModelName() + "\", \"max_tokens\": 10, \"messages\": [{\"role\": \"user\", \"content\": \"hi\"}]}";
        };
    }

}
