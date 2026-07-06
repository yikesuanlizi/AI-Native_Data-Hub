package com.dataphub.log.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Phase 7.5 日志中心配置
 *
 * @author DataHub
 */
@Data
@Component
@ConfigurationProperties(prefix = "datahub.log")
public class LogSearchProperties {

    /** 是否启用 ES 日志检索（关闭时降级为数据库 like 查询） */
    private boolean esEnabled = true;

    /** ES 索引名 */
    private String indexName = "log_record";

    /** 重建索引时的批量大小 */
    private int reindexBatchSize = 500;

}
