package com.dataphub.sqlstudio.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * SQL 快照请求
 *
 * @author DataHub
 */
@Data
@Schema(description = "SQL 快照请求")
public class SqlSnapshotDTO {

    @Schema(description = "快照ID（修改时必填）")
    private Long id;

    @NotBlank(message = "快照名称不能为空")
    @Schema(description = "快照名称")
    private String name;

    @NotBlank(message = "SQL 不能为空")
    @Schema(description = "SQL 文本")
    private String sqlText;

    @Schema(description = "描述")
    private String description;
}
