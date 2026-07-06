package com.dataphub.datasource.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 连接测试结果
 *
 * @author DataHub
 */
@Data
@Builder
@Schema(description = "连接测试结果")
public class TestResultVO {

    @Schema(description = "是否成功")
    private Boolean success;

    @Schema(description = "提示消息")
    private String message;

    @Schema(description = "耗时（毫秒）")
    private Long costMs;
}
