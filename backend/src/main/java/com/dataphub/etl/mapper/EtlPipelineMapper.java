package com.dataphub.etl.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.dataphub.etl.entity.EtlPipeline;
import org.apache.ibatis.annotations.Mapper;

/**
 * ETL 流水线 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface EtlPipelineMapper extends MPJBaseMapper<EtlPipeline> {
}
