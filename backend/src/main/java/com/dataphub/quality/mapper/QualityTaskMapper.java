package com.dataphub.quality.mapper;

import com.dataphub.quality.entity.QualityTask;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 质量检查任务 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface QualityTaskMapper extends MPJBaseMapper<QualityTask> {
}
