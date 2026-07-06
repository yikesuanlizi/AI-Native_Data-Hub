package com.dataphub.sqlstudio.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.TenantEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SQL 快照（收藏）表
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sql_snapshot")
public class SqlSnapshot extends TenantEntity {

    /** 用户ID */
    private Long userId;

    /** 快照名称 */
    private String name;

    /** SQL文本 */
    private String sqlText;

    /** 描述 */
    private String description;
}
