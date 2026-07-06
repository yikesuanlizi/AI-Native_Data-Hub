package com.dataphub.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * AI 模型配置请求
 *
 * @author DataHub
 */
@Data
@Schema(description = "AI 模型配置请求")
public class AiModelConfigDTO {

    @Schema(description = "配置ID（修改时必填）")
    private Long id;

    @NotBlank(message = "供应商不能为空")
    @Schema(description = "供应商编码")
    private String provider;

    @Schema(description = "API Key（明文，service 层 AES 加密后存储；修改时留空则保留原值）")
    private String apiKey;

    @Schema(description = "API地址")
    private String baseUrl;

    @NotBlank(message = "模型名称不能为空")
    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "模型类型：chat/embedding")
    private String modelType;

    @Schema(description = "温度参数（0~1）")
    private BigDecimal temperature;

    @Schema(description = "最大Token数")
    private Integer maxTokens;

    @Schema(description = "状态：1启用 0禁用")
    private Integer status;
}
