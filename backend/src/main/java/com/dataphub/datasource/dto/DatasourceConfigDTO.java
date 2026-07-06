package com.dataphub.datasource.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 数据源配置 DTO
 *
 * @author DataHub
 */
@Data
@Schema(description = "数据源配置")
public class DatasourceConfigDTO {

    @Schema(description = "数据源ID（修改时必填）")
    private Long id;

    @NotBlank(message = "数据源名称不能为空")
    @Schema(description = "数据源名称")
    private String datasourceName;

    @NotBlank(message = "数据库类型不能为空")
    @Schema(description = "数据库类型：mysql/postgresql/clickhouse/oracle/sqlserver")
    private String dbType;

    @Schema(description = "主机地址")
    private String host;

    @Schema(description = "端口")
    private Integer port;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "密码（明文，service 层 AES 加密后存储）")
    private String password;

    @Schema(description = "数据库名")
    private String databaseName;

    @Schema(description = "Schema名")
    private String schemaName;

    @Schema(description = "JDBC扩展参数（JSON字符串）")
    private String jdbcParams;

    @Schema(description = "状态：1启用 0禁用")
    private Integer status;
}
