package com.dataphub.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_model_config")
public class AiModelConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    private String provider;
    private String modelName;
    private String modelType;
    private String apiKey;
    @JsonProperty("baseUrl")
    private String apiUrl;
    private String apiVersion;
    private Integer maxTokens;
    private Double temperature;
    private Double topP;
    private Integer timeout;
    private Integer status;
    private Integer isDefault;
    private String remark;

    @TableField(exist = false)
    private String plainApiKey;

}
