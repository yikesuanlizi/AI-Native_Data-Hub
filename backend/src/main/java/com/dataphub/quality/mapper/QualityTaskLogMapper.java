package com.dataphub.quality.mapper;

import com.dataphub.quality.entity.QualityTaskLog;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 质量任务执行日志 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface QualityTaskLogMapper extends MPJBaseMapper<QualityTaskLog> {
}
