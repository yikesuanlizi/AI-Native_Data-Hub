package com.dataphub.warehouse.mapper;

import com.dataphub.warehouse.entity.WhDdlHistory;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * DDL 执行历史 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface WhDdlHistoryMapper extends MPJBaseMapper<WhDdlHistory> {
}
