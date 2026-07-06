package com.dataphub.scheduler.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.dataphub.scheduler.entity.SchedulerJob;
import org.apache.ibatis.annotations.Mapper;

/**
 * 调度任务 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface SchedulerJobMapper extends MPJBaseMapper<SchedulerJob> {
}
