package com.dataphub.etl.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.dataphub.etl.entity.EtlNode;
import org.apache.ibatis.annotations.Mapper;

/**
 * ETL 节点 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface EtlNodeMapper extends MPJBaseMapper<EtlNode> {
}
