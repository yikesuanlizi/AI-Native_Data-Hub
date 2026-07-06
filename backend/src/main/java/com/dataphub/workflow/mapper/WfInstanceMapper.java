package com.dataphub.workflow.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.dataphub.workflow.entity.WfInstance;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工作流实例 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface WfInstanceMapper extends MPJBaseMapper<WfInstance> {
}
