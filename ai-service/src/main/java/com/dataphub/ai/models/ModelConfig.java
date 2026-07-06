package com.dataphub.ai.models;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class ModelConfig {

    private Long id;
    private Long tenantId;
    private String provider;
    private String apiKey;
    private String baseUrl;
    private String modelName;
    private String modelType;
    private Double temperature;
    private Integer maxTokens;
    private Boolean isDefault;

}
