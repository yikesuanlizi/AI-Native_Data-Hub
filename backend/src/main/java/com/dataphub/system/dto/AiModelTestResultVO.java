package com.dataphub.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * AI 模型测试连接结果
 *
 * @author DataHub
 */
@Data
@Builder
@Schema(description = "AI 模型测试连接结果")
public class AiModelTestResultVO {

    @Schema(description = "是否成功")
    private Boolean success;

    @Schema(description = "提示消息")
    private String message;

    @Schema(description = "HTTP状态码")
    private Integer httpStatus;

    @Schema(description = "耗时（毫秒）")
    private Long costMs;
}
