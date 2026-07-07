package com.dataphub.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonAlias;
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
    /** 数据库存储的加密密钥，不接收前端直接传入（防止明文落库） */
    @JsonIgnore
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

    /** 前端传入的明文密钥，Service 层加密后写入 apiKey */
    @TableField(exist = false)
    @JsonAlias("apiKey")
    private String plainApiKey;

}
