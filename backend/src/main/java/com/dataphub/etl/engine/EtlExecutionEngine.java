package com.dataphub.etl.engine;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.dataphub.common.BusinessException;
import com.dataphub.etl.entity.EtlNode;
import com.dataphub.etl.entity.EtlPipeline;
import com.dataphub.etl.entity.EtlTask;
import com.dataphub.etl.service.EtlNodeService;
import com.dataphub.etl.service.EtlPipelineService;
import com.dataphub.etl.service.EtlTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * ETL 执行引擎
 * <p>
 * 负责编排流水线的实际执行：创建任务实例、按节点拓扑顺序逐个执行、回写任务状态与统计信息。
 * <p>
 * 简化说明：
 * <ul>
 *   <li>采用同步执行 + try-catch，未引入 @Async，避免增加线程池复杂度。</li>
 *   <li>节点间数据传递为简化版：仅 SOURCE 查询结果直传给后续 SINK 节点；
 *       TRANSFORM/JOIN/FILTER 节点各自独立执行 SQL（依赖临时表/同库对象），不做真正的内存数据流转。</li>
 * </ul>
 * <p>
 * 依赖注入说明：本类与 {@link com.dataphub.etl.service.impl.EtlPipelineServiceImpl}、
 * {@link com.dataphub.etl.service.impl.EtlTaskServiceImpl} 存在相互引用（start/retry 会回调本引擎），
 * 为打断构造器循环依赖，对 EtlPipelineService / EtlTaskService 使用 {@link Lazy} 注入代理。
 *
 * @author DataHub
 */
@Slf4j
@Service
public class EtlExecutionEngine {

    private final EtlPipelineService etlPipelineService;
    private final EtlNodeService etlNodeService;
    private final EtlTaskService etlTaskService;
    private final EtlNodeExecutor etlNodeExecutor;

    public EtlExecutionEngine(@Lazy EtlPipelineService etlPipelineService,
                              EtlNodeService etlNodeService,
                              @Lazy EtlTaskService etlTaskService,
                              EtlNodeExecutor etlNodeExecutor) {
        this.etlPipelineService = etlPipelineService;
        this.etlNodeService = etlNodeService;
        this.etlTaskService = etlTaskService;
        this.etlNodeExecutor = etlNodeExecutor;
    }

    /**
     * 执行流水线主入口
     *
     * @param pipelineId  流水线 ID
     * @param triggerType 触发类型：MANUAL / RETRY / SCHEDULE
     * @return 已创建的任务实例
     */
    public EtlTask executePipeline(Long pipelineId, String triggerType) {
        // 1. 查询流水线并校验状态
        EtlPipeline pipeline = etlPipelineService.getDetail(pipelineId);
        if (pipeline.getStatus() == null || pipeline.getStatus() != 1) {
            throw new BusinessException("ETL 流水线未启用，无法执行: pipelineId=" + pipelineId);
        }

        // 2. 创建任务实例
        EtlTask task = new EtlTask();
        task.setPipelineId(pipelineId);
        task.setTaskCode(UUID.randomUUID().toString().replace("-", ""));
        task.setStatus("RUNNING");
        task.setTriggerType(triggerType);
        task.setStartTime(LocalDateTime.now());
        etlTaskService.save(task);

        long startMs = System.currentTimeMillis();
        long totalRecords = 0;
        try {
            // 3. 查询全部节点并按线性拓扑排序
            List<EtlNode> nodes = etlNodeService.listByPipeline(pipelineId);
            List<EtlNode> ordered = buildExecutionOrder(nodes);
            if (ordered.isEmpty()) {
                log.warn("ETL 流水线无节点，直接完成: pipelineId={}", pipelineId);
            }

            // 流水线默认数据源（供 TRANSFORM/JOIN/FILTER 节点使用）
            Long defaultDatasourceId = pipeline.getDatasourceId();
            // 简化版数据上下文：SOURCE 产出数据直传给后续 SINK
            List<Map<String, Object>> carryData = null;

            // 4. 逐个执行节点
            for (EtlNode node : ordered) {
                NodeResult result = executeNode(node, task, defaultDatasourceId, carryData);
                totalRecords += result.recordCount;
                if (result.data != null) {
                    carryData = result.data;
                }
                log.info("节点执行成功: taskId={}, nodeId={}, nodeType={}, 记录数={}",
                        task.getId(), node.getId(), node.getNodeType(), result.recordCount);
            }

            // 5. 全部成功
            task.setStatus("SUCCESS");
            task.setRecordCount(totalRecords);
        } catch (Exception e) {
            log.error("ETL 任务执行失败: taskId={}, pipelineId={}", task.getId(), pipelineId, e);
            task.setStatus("FAILED");
            String msg = e.getMessage();
            task.setErrorMessage(msg == null ? e.getClass().getSimpleName() : msg);
        } finally {
            // 6. 回写结束时间与耗时
            task.setEndTime(LocalDateTime.now());
            task.setCostMs(System.currentTimeMillis() - startMs);
            etlTaskService.updateById(task);
        }
        return task;
    }

    /**
     * 执行单个节点，根据 node_type 分发到对应执行器
     * <p>
     * node_config 约定（JSON）：
     * <pre>
     * SOURCE:    {"datasourceId": 1, "sql": "SELECT * FROM users"}
     * TRANSFORM: {"transformSql": "SELECT id, name, UPPER(email) AS email_upper FROM temp_stage"}
     * SINK:      {"targetDatasourceId": 2, "targetTable": "ods_users", "columns": ["id","name","email"]}
     * JOIN:      {"joinSql": "SELECT a.id, a.name, b.order_id FROM users a JOIN orders b ON a.id = b.user_id"}
     * FILTER:    {"filterSql": "SELECT * FROM stage_users WHERE status = 1"}
     * </pre>
     *
     * @param node                节点
     * @param task                所属任务
     * @param defaultDatasourceId 默认数据源（取自流水线，用于未指定数据源的节点）
     * @param inputData           上游传入数据（简化版仅 SOURCE→SINK 直传）
     * @return 节点执行结果
     */
    private NodeResult executeNode(EtlNode node, EtlTask task,
                                   Long defaultDatasourceId,
                                   List<Map<String, Object>> inputData) {
        String nodeType = node.getNodeType();
        if (nodeType == null) {
            throw new BusinessException("节点类型为空: nodeId=" + node.getId());
        }
        String configJson = node.getNodeConfig();
        if (configJson == null || configJson.isBlank()) {
            throw new BusinessException("节点配置为空: nodeId=" + node.getId());
        }
        JSONObject config = JSONUtil.parseObj(configJson);

        switch (nodeType.toUpperCase()) {
            case "SOURCE": {
                Long datasourceId = config.getLong("datasourceId");
                String sql = config.getStr("sql");
                if (datasourceId == null || sql == null) {
                    throw new BusinessException("SOURCE 节点配置缺少 datasourceId/sql: nodeId=" + node.getId());
                }
                List<Map<String, Object>> rows = etlNodeExecutor.executeSource(datasourceId, sql);
                NodeResult r = new NodeResult();
                r.recordCount = rows.size();
                r.data = rows;
                return r;
            }
            case "TRANSFORM": {
                String transformSql = config.getStr("transformSql");
                if (transformSql == null) {
                    throw new BusinessException("TRANSFORM 节点配置缺少 transformSql: nodeId=" + node.getId());
                }
                Long datasourceId = config.getLong("datasourceId");
                Long ds = datasourceId != null ? datasourceId : defaultDatasourceId;
                int affected = etlNodeExecutor.executeSql(ds, transformSql);
                NodeResult r = new NodeResult();
                r.recordCount = affected;
                return r;
            }
            case "JOIN": {
                String joinSql = config.getStr("joinSql");
                if (joinSql == null) {
                    throw new BusinessException("JOIN 节点配置缺少 joinSql: nodeId=" + node.getId());
                }
                Long datasourceId = config.getLong("datasourceId");
                Long ds = datasourceId != null ? datasourceId : defaultDatasourceId;
                int affected = etlNodeExecutor.executeSql(ds, joinSql);
                NodeResult r = new NodeResult();
                r.recordCount = affected;
                return r;
            }
            case "FILTER": {
                String filterSql = config.getStr("filterSql");
                if (filterSql == null) {
                    throw new BusinessException("FILTER 节点配置缺少 filterSql: nodeId=" + node.getId());
                }
                Long datasourceId = config.getLong("datasourceId");
                Long ds = datasourceId != null ? datasourceId : defaultDatasourceId;
                int affected = etlNodeExecutor.executeSql(ds, filterSql);
                NodeResult r = new NodeResult();
                r.recordCount = affected;
                return r;
            }
            case "SINK": {
                Long targetDatasourceId = config.getLong("targetDatasourceId");
                String targetTable = config.getStr("targetTable");
                if (targetDatasourceId == null || targetTable == null) {
                    throw new BusinessException("SINK 节点配置缺少 targetDatasourceId/targetTable: nodeId=" + node.getId());
                }
                int written = etlNodeExecutor.executeSink(targetDatasourceId, targetTable, inputData);
                NodeResult r = new NodeResult();
                r.recordCount = written;
                return r;
            }
            default:
                throw new BusinessException("不支持的节点类型: " + nodeType + ", nodeId=" + node.getId());
        }
    }

    /**
     * 取消任务：仅将状态标记为 CANCELED，实际不中断执行线程
     *
     * @param taskId 任务 ID
     */
    public void cancelTask(Long taskId) {
        EtlTask task = etlTaskService.getById(taskId);
        String current = task.getStatus();
        if (!"RUNNING".equals(current) && !"PENDING".equals(current)) {
            throw new BusinessException("仅 RUNNING/PENDING 状态的任务可取消，当前状态: " + current);
        }
        EtlTask update = new EtlTask();
        update.setId(taskId);
        update.setStatus("CANCELED");
        etlTaskService.updateById(update);
        log.info("ETL 任务已取消: taskId={}", taskId);
    }

    /**
     * 按线性拓扑（prev_node_id / next_node_id）构建节点执行顺序
     * <p>
     * 从 prev_node_id 为 null 或 0 的节点开始，沿 next_node_id 串联；
     * 未接入链路的孤立节点追加到末尾，保证不丢失。
     */
    private List<EtlNode> buildExecutionOrder(List<EtlNode> nodes) {
        List<EtlNode> ordered = new ArrayList<>();
        if (nodes == null || nodes.isEmpty()) {
            return ordered;
        }
        Map<Long, EtlNode> byId = new HashMap<>();
        for (EtlNode n : nodes) {
            byId.put(n.getId(), n);
        }
        // 找到头节点
        EtlNode head = null;
        for (EtlNode n : nodes) {
            Long prev = n.getPrevNodeId();
            if (prev == null || prev == 0L) {
                head = n;
                break;
            }
        }
        if (head == null) {
            head = nodes.get(0);
        }

        EtlNode cur = head;
        int guard = 0;
        while (cur != null && guard <= nodes.size()) {
            ordered.add(cur);
            Long nextId = cur.getNextNodeId();
            cur = (nextId == null || nextId == 0L) ? null : byId.get(nextId);
            guard++;
        }
        // 兜底：补齐未串联的孤立节点
        if (ordered.size() < nodes.size()) {
            for (EtlNode n : nodes) {
                if (!ordered.contains(n)) {
                    ordered.add(n);
                }
            }
        }
        return ordered;
    }

    /**
     * 节点执行结果内部载体
     */
    private static class NodeResult {
        /** 处理记录数 */
        long recordCount;
        /** 产出数据（仅 SOURCE 节点非空，用于直传给后续 SINK） */
        List<Map<String, Object>> data;
    }

}
