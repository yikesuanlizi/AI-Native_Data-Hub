package com.dataphub.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("ai_model_provider")
public class AiModelProvider {

    private Long id;
    private String providerCode;
    private String providerName;
    private String defaultBaseUrl;
    private String docsUrl;
    private String icon;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
