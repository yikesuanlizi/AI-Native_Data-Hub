package com.dataphub.ai.monitor;

import com.dataphub.common.TenantContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * AI 调用记录服务
 * <p>
 * 内存级调用记录，由 AiRouter 在每次 AI 调用后写入，
 * AiMonitorController 读取展示。
 */
@Slf4j
@Service
public class AiCallRecordService {

    private final ConcurrentLinkedQueue<AiCallRecordVO> callRecords = new ConcurrentLinkedQueue<>();
    private final AtomicLong callIdGenerator = new AtomicLong(0);

    private static final int MAX_RECORDS = 2000;

    /**
     * 记录一次 AI 调用
     */
    @Async("logExecutor")
    public void recordCall(String skillName, String model, boolean success,
                           int inputTokens, int outputTokens, long latencyMs,
                           String errorMessage, String request, String response) {
        try {
            AiCallRecordVO record = new AiCallRecordVO();
            record.setId(callIdGenerator.incrementAndGet());
            record.setTraceId(UUID.randomUUID().toString().replace("-", ""));
            record.setSkillName(skillName);
            record.setModel(model != null ? model : "unknown");
            record.setUsername(TenantContext.getUserId() != null ? "user-" + TenantContext.getUserId() : "system");
            record.setPromptTokens(inputTokens);
            record.setCompletionTokens(outputTokens);
            record.setTotalTokens(inputTokens + outputTokens);
            // 粗略成本估算：输入 $0.0015/1K tokens, 输出 $0.002/1K tokens, 汇率 7.2
            double cost = (inputTokens * 0.0000015 + outputTokens * 0.000002) * 7.2;
            record.setCost(Math.round(cost * 10000) / 10000.0);
            record.setDuration((int) latencyMs);
            record.setStatus(success ? 1 : 0);
            record.setErrorMessage(errorMessage);
            record.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            // 截断请求/响应，避免内存膨胀
            record.setRequest(truncate(request, 500));
            record.setResponse(truncate(response, 500));

            callRecords.add(record);

            // 超出容量时移除最旧记录
            while (callRecords.size() > MAX_RECORDS) {
                callRecords.poll();
            }
        } catch (Exception e) {
            log.warn("记录AI调用日志失败: {}", e.getMessage());
        }
    }

    public long getTotalCalls() {
        return callRecords.size();
    }

    public List<AiCallRecordVO> getAllRecords() {
        return new ArrayList<>(callRecords);
    }

    public void clearAll() {
        callRecords.clear();
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
