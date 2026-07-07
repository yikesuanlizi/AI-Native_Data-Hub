package com.dataphub.dashboard.vo;

import lombok.Data;

@Data
public class DashboardStatsVO {
    private Long datasourceCount;
    private Long tableCount;
    private Long sqlCount;
    private Long aiCallCount;
}
