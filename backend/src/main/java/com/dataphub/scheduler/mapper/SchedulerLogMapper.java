package com.dataphub.scheduler.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.dataphub.scheduler.entity.SchedulerLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 调度日志 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface SchedulerLogMapper extends MPJBaseMapper<SchedulerLog> {
}
