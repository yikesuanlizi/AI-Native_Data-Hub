package com.dataphub.quality.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class QualityTaskLogVO {

    private Long id;
    private Long taskId;
    private Long ruleId;
    private String ruleName;
    private String checkStatus;
    private String tableName;
    private String columnName;
    private Integer result;
    private BigDecimal actualValue;
    private BigDecimal threshold;
    private BigDecimal score;
    private LocalDateTime startTime;
    private String duration;
    private String errorMessage;
    private Long totalCount;
    private Long errorCount;
    private BigDecimal passRate;
    private Long costMs;
}
