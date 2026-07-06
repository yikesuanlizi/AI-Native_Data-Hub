package com.dataphub.etl.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.dataphub.etl.entity.EtlTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * ETL 任务实例 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface EtlTaskMapper extends MPJBaseMapper<EtlTask> {
}
