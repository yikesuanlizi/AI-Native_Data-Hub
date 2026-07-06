package com.dataphub.datasource.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("data_source")
public class DataSource extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    private String sourceName;
    private String sourceType;
    private String host;
    private Integer port;
    private String databaseName;
    private String schemaName;
    private String username;
    private String password;
    private String url;
    private String driverClassName;
    private Integer poolSize;
    private Integer connectTimeout;
    private Integer queryTimeout;
    private Integer status;
    private String remark;

    @TableField(exist = false)
    private String plainPassword;

}
