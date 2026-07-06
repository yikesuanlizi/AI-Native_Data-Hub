package com.dataphub.log.mapper;

import com.dataphub.log.entity.LogRecord;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 日志记录 Mapper
 *
 * @author DataHub
 */
@Mapper
public interface LogRecordMapper extends MPJBaseMapper<LogRecord> {
}
