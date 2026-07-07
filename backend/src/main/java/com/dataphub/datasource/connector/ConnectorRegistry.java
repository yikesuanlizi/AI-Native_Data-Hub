package com.dataphub.datasource.connector;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Connector 注册中心
 * <p>
 * 在 Spring 启动时自动收集所有 {@link DataSourceConnector} Bean，
 * 并按 sourceType 建立索引。业务侧通过 sourceType 路由到对应 Connector。
 *
 * @author DataHub
 */
@Slf4j
@Component
public class ConnectorRegistry {

    private final Map<String, DataSourceConnector> connectorMap = new ConcurrentHashMap<>();

    /**
     * Spring 自动注入所有 DataSourceConnector Bean。
     */
    public ConnectorRegistry(List<DataSourceConnector> connectors) {
        if (connectors != null) {
            for (DataSourceConnector connector : connectors) {
                String type = connector.getSourceType();
                if (type == null || type.isBlank()) {
                    log.warn("Connector [{}] 未声明 sourceType，跳过注册", connector.getClass().getName());
                    continue;
                }
                String key = type.toLowerCase(Locale.ROOT);
                if (connectorMap.containsKey(key)) {
                    log.warn("sourceType={} 已被 {} 注册，{} 将覆盖前者",
                            key, connectorMap.get(key).getClass().getName(), connector.getClass().getName());
                }
                connectorMap.put(key, connector);
                log.info("注册 Connector: sourceType={}, class={}", key, connector.getClass().getSimpleName());
            }
        }
        log.info("ConnectorRegistry 初始化完成，已注册 {} 个 Connector: {}",
                connectorMap.size(), connectorMap.keySet());
    }

    /**
     * 根据 sourceType 获取 Connector，找不到返回 null。
     */
    public DataSourceConnector getConnector(String sourceType) {
        if (sourceType == null) {
            return null;
        }
        return connectorMap.get(sourceType.toLowerCase(Locale.ROOT));
    }

    /**
     * 获取所有支持的 sourceType 集合。
     */
    public Set<String> getSupportedTypes() {
        return Collections.unmodifiableSet(connectorMap.keySet());
    }

    /**
     * 根据 sourceType 获取分类，找不到返回 null。
     */
    public DataSourceCategory getCategoryByType(String sourceType) {
        if (sourceType == null) {
            return null;
        }
        DataSourceConnector connector = connectorMap.get(sourceType.toLowerCase(Locale.ROOT));
        return connector != null ? connector.getCategory() : null;
    }

    /**
     * 获取某个分类下的所有 sourceType。
     */
    public List<String> getTypesByCategory(DataSourceCategory category) {
        List<String> types = new ArrayList<>();
        for (DataSourceConnector connector : connectorMap.values()) {
            if (connector.getCategory() == category) {
                types.add(connector.getSourceType());
            }
        }
        Collections.sort(types);
        return types;
    }

    /**
     * 按 {@link DataSourceCategory} 分组返回所有 sourceType。
     */
    public Map<DataSourceCategory, List<String>> getCategoryMapping() {
        Map<DataSourceCategory, List<String>> mapping = new EnumMap<>(DataSourceCategory.class);
        for (DataSourceConnector connector : connectorMap.values()) {
            mapping.computeIfAbsent(connector.getCategory(), k -> new ArrayList<>())
                    .add(connector.getSourceType());
        }
        // 排序保证输出稳定
        mapping.values().forEach(Collections::sort);
        return mapping;
    }
}
