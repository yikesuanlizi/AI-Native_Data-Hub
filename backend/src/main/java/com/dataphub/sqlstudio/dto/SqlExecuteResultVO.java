package com.dataphub.sqlstudio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * SQL 执行结果
 *
 * @author DataHub
 */
@Data
@Builder
@Schema(description = "SQL 执行结果")
public class SqlExecuteResultVO {

    @Schema(description = "是否成功")
    private Boolean success;

    @Schema(description = "SQL 类型：SELECT/INSERT/UPDATE/DELETE/DDL")
    private String sqlType;

    @Schema(description = "列名列表（SELECT 时返回）")
    private List<String> columns;

    @Schema(description = "数据行（SELECT 时返回）")
    private List<Map<String, Object>> rows;

    @Schema(description = "影响行数（非 SELECT 时返回）")
    private Integer affectRows;

    @Schema(description = "耗时（毫秒）")
    private Long costMs;

    @Schema(description = "错误信息")
    private String errorMsg;
}
