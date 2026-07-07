package com.dataphub.ai.strategy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class FallbackManager {

    private final ConcurrentHashMap<String, AtomicInteger> failureCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> degradedUntil = new ConcurrentHashMap<>();

    private static final int FAILURE_THRESHOLD = 3;
    private static final long DEGRADATION_DURATION_MS = 5 * 60 * 1000L;

    public void recordSuccess(String modelKey) {
        AtomicInteger count = failureCounts.get(modelKey);
        if (count != null) {
            count.set(0);
        }
        degradedUntil.remove(modelKey);
    }

    public void recordFailure(String modelKey) {
        AtomicInteger count = failureCounts.computeIfAbsent(modelKey, k -> new AtomicInteger(0));
        int failures = count.incrementAndGet();
        if (failures >= FAILURE_THRESHOLD) {
            degradedUntil.put(modelKey, System.currentTimeMillis() + DEGRADATION_DURATION_MS);
            log.warn("模型 {} 连续失败 {} 次，已触发降级，5 分钟后恢复", modelKey, failures);
        }
    }

    public boolean isDegraded(String modelKey) {
        Long until = degradedUntil.get(modelKey);
        if (until == null) return false;
        if (System.currentTimeMillis() > until) {
            degradedUntil.remove(modelKey);
            failureCounts.get(modelKey).set(0);
            return false;
        }
        return true;
    }

    public int getFailureCount(String modelKey) {
        AtomicInteger count = failureCounts.get(modelKey);
        return count != null ? count.get() : 0;
    }

}
