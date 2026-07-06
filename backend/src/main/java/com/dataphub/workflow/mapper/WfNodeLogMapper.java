package com.dataphub.workflow.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.dataphub.workflow.entity.WfNodeLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 节点执行日志 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface WfNodeLogMapper extends MPJBaseMapper<WfNodeLog> {
}
