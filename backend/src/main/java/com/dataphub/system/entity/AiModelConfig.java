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
    /** 数据库存储的加密密钥，不参与 JSON 序列化/反序列化 */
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

    /** 前端传入的明文密钥，Service 层加密后写入 apiKey。WRITE_ONLY: 反序列化可读，序列化不输出 */
    @TableField(exist = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @JsonAlias("apiKey")
    private String plainApiKey;

    /** 是否已配置 API Key（只读，由 Service 层设置） */
    @TableField(exist = false)
    private Boolean hasApiKey;

}
