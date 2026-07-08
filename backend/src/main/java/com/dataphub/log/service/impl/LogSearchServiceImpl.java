package com.dataphub.log.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.log.config.LogSearchProperties;
import com.dataphub.log.entity.LogRecord;
import com.dataphub.log.mapper.LogRecordMapper;
import com.dataphub.log.service.LogSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 日志检索服务实现（Phase 7.5）
 * <p>
 * 优先 Elasticsearch 全文检索，ES 不可用时降级为 PostgreSQL like 查询。
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogSearchServiceImpl implements LogSearchService {

    private final LogRecordMapper logRecordMapper;
    private final LogSearchProperties properties;

    /**
     * ElasticsearchClient 由 spring-boot-starter-data-elasticsearch 自动配置。
     * 当 ES 端点不可达时，Spring Boot 仍会创建 Bean，但首次调用会失败；
     * 因此用 try-catch 降级，不阻塞应用启动。
     */
    @Autowired(required = false)
    private ElasticsearchClient esClient;

    @Override
    public PageResult<LogRecord> search(String keyword, String logType, String moduleName,
                                         String username, LocalDateTime startTime, LocalDateTime endTime,
                                         int pageNum, int pageSize) {
        if (!isEsAvailable()) {
            log.warn("ES 不可用，降级为数据库 like 查询");
            return searchFromDatabase(keyword, logType, moduleName, username, startTime, endTime, pageNum, pageSize);
        }
        try {
            return searchFromEs(keyword, logType, moduleName, username, startTime, endTime, pageNum, pageSize);
        } catch (Exception e) {
            log.error("ES 检索异常，降级为数据库查询", e);
            return searchFromDatabase(keyword, logType, moduleName, username, startTime, endTime, pageNum, pageSize);
        }
    }

    @Override
    public void indexLog(LogRecord logRecord) {
        if (!isEsAvailable() || logRecord == null || logRecord.getId() == null) {
            return;
        }
        try {
            esClient.index(i -> i
                    .index(properties.getIndexName())
                    .id(String.valueOf(logRecord.getId()))
                    .document(logRecord)
            );
        } catch (Exception e) {
            // 索引失败不影响主流程，仅记日志
            log.warn("ES 索引日志失败 id={}, err={}", logRecord.getId(), e.getMessage());
        }
    }

    @Async("logExecutor")
    @Override
    public CompletableFuture<Long> reindexAll() {
        // Phase 7.5 改造：全量重建索引改为异步执行，避免长时间占用 Tomcat 主线程池。
        // 重活儿在 logExecutor 线程池执行，与其他日志写入共享线程池。
        // 方法体内同步执行游标分页 + bulk 写入，最终以 CompletableFuture 返回处理条数；
        // Spring 会将该 CompletableFuture 的完成状态传递给调用方拿到的代理 Future。
        if (!isEsAvailable()) {
            log.warn("ES 不可用，无法重建索引");
            return CompletableFuture.completedFuture(0L);
        }
        long total = 0L;
        int batchSize = Math.max(50, properties.getReindexBatchSize());
        long lastId = 0L;
        try {
            ensureIndex();
            while (true) {
                // 基于主键游标分页，避免一次性加载
                LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<LogRecord>()
                        .gt(LogRecord::getId, lastId)
                        .orderByAsc(LogRecord::getId)
                        .last(" LIMIT " + batchSize);
                List<LogRecord> batch = logRecordMapper.selectList(wrapper);
                if (batch.isEmpty()) {
                    break;
                }
                bulkIndex(batch);
                total += batch.size();
                lastId = batch.get(batch.size() - 1).getId();
                if (batch.size() < batchSize) {
                    break;
                }
            }
            log.info("ES 日志索引重建完成，共索引 {} 条", total);
        } catch (Exception e) {
            log.error("ES 重建索引异常，已索引 {} 条", total, e);
            throw new BusinessException(ResultCode.FAIL.getCode(), "ES 重建索引失败: " + e.getMessage());
        }
        return CompletableFuture.completedFuture(total);
    }

    @Override
    public boolean isEsAvailable() {
        return properties.isEsEnabled() && esClient != null;
    }

    // ============================== 内部方法 ==============================

    /**
     * ES 全文检索
     */
    private PageResult<LogRecord> searchFromEs(String keyword, String logType, String moduleName,
                                                String username, LocalDateTime startTime, LocalDateTime endTime,
                                                int pageNum, int pageSize) throws Exception {
        ensureIndex();
        Query query = buildQuery(keyword, logType, moduleName, username, startTime, endTime);
        int from = Math.max(0, (pageNum - 1) * pageSize);

        SearchResponse<LogRecord> response = esClient.search(s -> s
                        .index(properties.getIndexName())
                        .query(query)
                        .from(from)
                        .size(pageSize)
                        .sort(so -> so.field(f -> f.field("logTime").order(co.elastic.clients.elasticsearch._types.SortOrder.Desc))),
                LogRecord.class
        );

        List<LogRecord> records = new ArrayList<>();
        for (Hit<LogRecord> hit : response.hits().hits()) {
            if (hit.source() != null) {
                records.add(hit.source());
            }
        }
        long total = response.hits().total() == null ? 0 : response.hits().total().value();
        return PageResult.of(records, total, pageNum, pageSize);
    }

    /**
     * 构造 ES 查询：关键词 multi_match + 过滤条件
     */
    private Query buildQuery(String keyword, String logType, String moduleName,
                              String username, LocalDateTime startTime, LocalDateTime endTime) {
        BoolQuery.Builder bool = new BoolQuery.Builder();

        if (StringUtils.hasText(keyword)) {
            bool.must(m -> m.multiMatch(mm -> mm
                    .query(keyword)
                    .fields("actionName^3", "errorMessage^3", "username^2",
                            "moduleName^2", "requestUrl", "requestParams", "extrasJson")
            ));
        }
        if (StringUtils.hasText(logType)) {
            bool.filter(f -> f.term(t -> t.field("logType").value(logType)));
        }
        if (StringUtils.hasText(moduleName)) {
            bool.filter(f -> f.term(t -> t.field("moduleName").value(moduleName)));
        }
        if (StringUtils.hasText(username)) {
            bool.filter(f -> f.term(t -> t.field("username").value(username)));
        }
        if (startTime != null || endTime != null) {
            bool.filter(f -> f.range(r -> r
                    .field("logTime")
                    .from(startTime == null ? null : startTime.toString())
                    .to(endTime == null ? null : endTime.toString())
            ));
        }
        return Query.of(q -> q.bool(bool.build()));
    }

    /**
     * 批量索引
     */
    private void bulkIndex(List<LogRecord> batch) throws Exception {
        if (batch.isEmpty()) {
            return;
        }
        esClient.bulk(b -> {
            b.index(properties.getIndexName());
            for (LogRecord record : batch) {
                b.operations(op -> op.index(idx -> idx
                        .id(String.valueOf(record.getId()))
                        .document(record)
                ));
            }
            return b;
        });
    }

    /**
     * 确保索引存在，不存在则按预定义映射创建
     */
    private void ensureIndex() throws Exception {
        boolean exists = esClient.indices().exists(e -> e.index(properties.getIndexName())).value();
        if (exists) {
            return;
        }
        esClient.indices().create(c -> c
                .index(properties.getIndexName())
                .mappings(m -> m
                        .properties("tenantId", p -> p.keyword(k -> k))
                        .properties("logType", p -> p.keyword(k -> k))
                        .properties("moduleName", p -> p.keyword(k -> k))
                        .properties("actionName", p -> p.text(t -> t
                                .analyzer("ik_max_word")
                                .fields("keyword", k -> k.keyword(kk -> kk.ignoreAbove(256)))))
                        .properties("username", p -> p.keyword(k -> k))
                        .properties("userId", p -> p.long_(l -> l))
                        .properties("requestMethod", p -> p.keyword(k -> k))
                        .properties("requestUrl", p -> p.text(t -> t.analyzer("ik_max_word")))
                        .properties("requestParams", p -> p.text(t -> t.analyzer("ik_max_word")))
                        .properties("responseStatus", p -> p.integer(i -> i))
                        .properties("costMs", p -> p.long_(l -> l))
                        .properties("ip", p -> p.ip(i -> i))
                        .properties("userAgent", p -> p.keyword(k -> k.ignoreAbove(512)))
                        .properties("errorMessage", p -> p.text(t -> t.analyzer("ik_max_word")))
                        .properties("extrasJson", p -> p.text(t -> t.analyzer("ik_max_word")))
                        .properties("logTime", p -> p.date(d -> d.format("yyyy-MM-dd HH:mm:ss||yyyy-MM-dd'T'HH:mm:ss||epoch_millis")))
                        .properties("createTime", p -> p.date(d -> d.format("yyyy-MM-dd HH:mm:ss||yyyy-MM-dd'T'HH:mm:ss||epoch_millis")))
                        .properties("updateTime", p -> p.date(d -> d.format("yyyy-MM-dd HH:mm:ss||yyyy-MM-dd'T'HH:mm:ss||epoch_millis")))
                )
        );
        log.info("ES 索引 {} 创建完成", properties.getIndexName());
    }

    /**
     * 数据库降级查询
     */
    private PageResult<LogRecord> searchFromDatabase(String keyword, String logType, String moduleName,
                                                      String username, LocalDateTime startTime, LocalDateTime endTime,
                                                      int pageNum, int pageSize) {
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(LogRecord::getActionName, keyword)
                    .or().like(LogRecord::getUsername, keyword)
                    .or().like(LogRecord::getModuleName, keyword)
                    .or().like(LogRecord::getRequestUrl, keyword)
                    .or().like(LogRecord::getRequestParams, keyword)
                    .or().like(LogRecord::getErrorMessage, keyword)
            );
        }
        if (StringUtils.hasText(logType)) {
            wrapper.eq(LogRecord::getLogType, logType);
        }
        if (StringUtils.hasText(moduleName)) {
            wrapper.eq(LogRecord::getModuleName, moduleName);
        }
        if (StringUtils.hasText(username)) {
            wrapper.eq(LogRecord::getUsername, username);
        }
        if (startTime != null) {
            wrapper.ge(LogRecord::getLogTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(LogRecord::getLogTime, endTime);
        }
        wrapper.orderByDesc(LogRecord::getLogTime);

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<LogRecord> page =
                logRecordMapper.selectPage(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

}
