package com.dataphub.log.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 日志统计 VO
 *
 * @author DataHub
 */
@Data
public class LogStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private Long totalRecords;
    /** 今日记录数 */
    private Long todayRecords;
    /** 错误日志数 */
    private Long errorCount;
    /** 类型分布 */
    private Map<String, Long> typeDistribution;
    /** 模块分布 */
    private Map<String, Long> moduleDistribution;
    /** 平均耗时（毫秒） */
    private Double avgCostMs;

}
