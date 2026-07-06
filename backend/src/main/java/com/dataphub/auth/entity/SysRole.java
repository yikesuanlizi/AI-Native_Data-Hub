package com.dataphub.auth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    private String roleName;
    private String roleCode;
    private Integer roleSort;
    private Integer status;
    private String remark;

}
