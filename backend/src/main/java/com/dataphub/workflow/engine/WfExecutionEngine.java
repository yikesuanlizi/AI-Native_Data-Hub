package com.dataphub.workflow.engine;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.dataphub.common.BusinessException;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.datasource.service.DatasourceService;
import com.dataphub.workflow.entity.WfDefinition;
import com.dataphub.workflow.entity.WfInstance;
import com.dataphub.workflow.entity.WfNodeLog;
import com.dataphub.workflow.service.WfDefinitionService;
import com.dataphub.workflow.service.WfInstanceService;
import com.dataphub.workflow.service.WfNodeLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Workflow DAG 调度引擎。
 *
 * <p>职责：解析 {@link WfDefinition#getDagJson()} 为 {@link DagGraph}，
 * 按拓扑顺序逐个执行节点，落库 {@link WfInstance} 与 {@link WfNodeLog}，
 * 任一节点失败则中断后续节点并将实例标记为 FAILED。
 *
 * <p>循环依赖说明：本引擎依赖三个 workflow 服务，而两个 ServiceImpl 又反向依赖本引擎，
 * 故服务注入使用 {@link Lazy} 打破启动期循环依赖。
 *
 * @author DataHub
 */
@Slf4j
@Service
public class WfExecutionEngine {

    /** 节点类型 */
    public static final String TYPE_SQL = "SQL";
    public static final String TYPE_ETL = "ETL";
    public static final String TYPE_AI = "AI";
    public static final String TYPE_SHELL = "SHELL";
    public static final String TYPE_CONDITION = "CONDITION";

    /** 实例/节点状态 */
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_CANCELED = "CANCELED";

    private final WfDefinitionService wfDefinitionService;
    private final WfInstanceService wfInstanceService;
    private final WfNodeLogService wfNodeLogService;
    private final DatasourceService datasourceService;

    public WfExecutionEngine(@Lazy WfDefinitionService wfDefinitionService,
                             @Lazy WfInstanceService wfInstanceService,
                             @Lazy WfNodeLogService wfNodeLogService,
                             DatasourceService datasourceService) {
        this.wfDefinitionService = wfDefinitionService;
        this.wfInstanceService = wfInstanceService;
        this.wfNodeLogService = wfNodeLogService;
        this.datasourceService = datasourceService;
    }

    /**
     * 执行工作流主入口（同步：创建实例 + 执行 + 回写状态）。
     * <p>
     * 保留给调度器等需要同步拿到结果的场景调用；手动触发请使用
     * {@link #createRunningInstance} + {@link #executeExistingInstance} 配合异步线程池。
     *
     * @param definitionId 工作流定义 ID
     * @param triggerType  触发类型：MANUAL / SCHEDULE / API / RETRY
     * @return 新创建的工作流实例 ID
     */
    public Long executeWorkflow(Long definitionId, String triggerType) {
        // 1. 同步创建 RUNNING 实例并落库，拿到可轮询的 instanceId
        Long instanceId = createRunningInstance(definitionId, triggerType);
        // 2. 同步执行已存在的实例（保持原同步行为不变，供调度器调用）
        executeExistingInstance(instanceId);
        return instanceId;
    }

    /**
     * 同步创建 RUNNING 状态的工作流实例并落库。
     * <p>
     * 完成定义校验、DAG 解析、环检测、拓扑排序与实例创建，返回实例 ID。
     * 校验失败抛出 {@link BusinessException}（让 HTTP 返回 400）。
     * <p>
     * 供异步触发场景使用：调用方先同步调用本方法拿到 instanceId（让 HTTP 立即响应），
     * 再把实际执行 {@link #executeExistingInstance} 提交到异步线程池。
     *
     * @param definitionId 工作流定义 ID
     * @param triggerType  触发类型：MANUAL / SCHEDULE / API / RETRY
     * @return 新创建并已落库的 RUNNING 实例 ID
     */
    public Long createRunningInstance(Long definitionId, String triggerType) {
        // 1. 查定义并校验启用状态
        WfDefinition definition = wfDefinitionService.getDetailById(definitionId);
        if (definition.getStatus() == null || definition.getStatus() != 1) {
            throw new BusinessException("工作流定义未启用，无法执行");
        }

        // 2. 解析 dag_json 为 DagGraph
        DagGraph graph = DagGraph.fromDagJson(definition.getDagJson());

        // 3. 检测环
        if (graph.detectCycle()) {
            throw new BusinessException("工作流 DAG 存在环，无法调度");
        }

        // 4. 拓扑排序得到执行顺序（顺带校验 DAG 合法性）
        graph.topologicalSort();

        // 5. 创建并落库 RUNNING 实例
        WfInstance instance = new WfInstance();
        instance.setWfId(definitionId);
        instance.setInstanceCode(UUID.randomUUID().toString());
        instance.setStatus(STATUS_RUNNING);
        instance.setTriggerType(triggerType);
        instance.setStartTime(LocalDateTime.now());
        wfInstanceService.save(instance);

        return instance.getId();
    }

    /**
     * 执行已存在的 RUNNING 实例并回写最终状态。
     * <p>
     * 供异步触发场景使用：调用方需先通过 {@link #createRunningInstance} 创建并持久化 RUNNING 实例，
     * 再把本方法提交到异步线程池。执行成功更新为 SUCCESS，异常则更新为 FAILED 并记录错误信息，
     * 异常被内部捕获不向外抛（因为可能运行在异步线程中）。
     *
     * @param instanceId 已存在的 RUNNING 状态实例 ID
     */
    public void executeExistingInstance(Long instanceId) {
        // 1. 查回实例
        WfInstance instance = wfInstanceService.getById(instanceId);

        // 2. 重新查定义并解析 DAG + 拓扑排序（与 createRunningInstance 一致的逻辑）
        WfDefinition definition = wfDefinitionService.getDetailById(instance.getWfId());
        DagGraph graph = DagGraph.fromDagJson(definition.getDagJson());
        if (graph.detectCycle()) {
            // 理论不会发生（createRunningInstance 已校验），此处防御性处理
            instance.setStatus(STATUS_FAILED);
            instance.setErrorMessage("工作流 DAG 存在环，无法调度");
            instance.setEndTime(LocalDateTime.now());
            wfInstanceService.updateById(instance);
            return;
        }
        List<DagNode> sortedNodes = graph.topologicalSort();

        // 3. 按拓扑顺序逐个执行节点并回写实例最终状态
        long startMs = System.currentTimeMillis();
        try {
            for (DagNode node : sortedNodes) {
                executeNode(node, instance);
            }
            instance.setStatus(STATUS_SUCCESS);
        } catch (Exception e) {
            log.error("工作流实例执行失败 instanceId={}: {}", instance.getId(), e.getMessage(), e);
            instance.setStatus(STATUS_FAILED);
            instance.setErrorMessage(e.getMessage());
        } finally {
            instance.setEndTime(LocalDateTime.now());
            instance.setCostMs(System.currentTimeMillis() - startMs);
            wfInstanceService.updateById(instance);
        }
    }

    /**
     * 执行单个节点：执行前创建 RUNNING 日志，执行后更新 SUCCESS/FAILED。
     * 节点失败时记录 error_message 并抛出异常以中断后续节点。
     */
    private void executeNode(DagNode node, WfInstance instance) {
        log.info("执行节点 instanceId={} nodeId={} type={}", instance.getId(), node.getId(), node.getType());

        WfNodeLog nodeLog = new WfNodeLog();
        nodeLog.setInstanceId(instance.getId());
        nodeLog.setNodeId(node.getId());
        nodeLog.setNodeName(node.getName());
        nodeLog.setNodeType(node.getType());
        nodeLog.setStatus(STATUS_RUNNING);
        nodeLog.setStartTime(LocalDateTime.now());
        nodeLog.setInputData(node.getConfigJson());
        wfNodeLogService.saveLog(nodeLog);

        long startMs = System.currentTimeMillis();
        try {
            String output = dispatchNode(node);
            nodeLog.setStatus(STATUS_SUCCESS);
            nodeLog.setOutputData(output);
            nodeLog.setEndTime(LocalDateTime.now());
            nodeLog.setCostMs(System.currentTimeMillis() - startMs);
            wfNodeLogService.updateById(nodeLog);
        } catch (Exception e) {
            nodeLog.setStatus(STATUS_FAILED);
            nodeLog.setErrorMessage(e.getMessage());
            nodeLog.setEndTime(LocalDateTime.now());
            nodeLog.setCostMs(System.currentTimeMillis() - startMs);
            wfNodeLogService.updateById(nodeLog);
            throw new BusinessException("节点执行失败[" + node.getName() + "]: " + e.getMessage(), e);
        }
    }

    /**
     * 根据 node.type 分发到具体执行逻辑。
     */
    private String dispatchNode(DagNode node) {
        String type = node.getType() == null ? "" : node.getType().toUpperCase();
        switch (type) {
            case TYPE_SQL:
                return executeSqlNode(node);
            case TYPE_ETL:
                return executeEtlNode(node);
            case TYPE_AI:
                return executeAiNode(node);
            case TYPE_SHELL:
                return executeShellNode(node);
            case TYPE_CONDITION:
                return executeConditionNode(node);
            default:
                throw new BusinessException("不支持的节点类型: " + node.getType());
        }
    }

    /**
     * SQL 节点：configJson 含 datasourceId 与 sql，直接 JDBC 执行。
     * 数据源信息（含解密密码）通过 {@link DatasourceService#getDetailById} 获取。
     */
    private String executeSqlNode(DagNode node) {
        JSONObject cfg = JSONUtil.parseObj(node.getConfigJson());
        Long datasourceId = cfg.getLong("datasourceId");
        String sql = cfg.getStr("sql");
        if (datasourceId == null || sql == null || sql.isEmpty()) {
            throw new BusinessException("SQL 节点缺少 datasourceId 或 sql 配置");
        }

        DataSource ds = datasourceService.getDetailById(datasourceId);
        try (Connection conn = DriverManager.getConnection(ds.getUrl(), ds.getUsername(), ds.getPlainPassword());
             Statement stmt = conn.createStatement()) {
            // 设置查询超时 60 秒，防止慢查询无限阻塞异步执行线程
            stmt.setQueryTimeout(60);
            boolean hasResultSet = stmt.execute(sql);
            if (hasResultSet) {
                int rows = 0;
                try (ResultSet rs = stmt.getResultSet()) {
                    while (rs.next()) {
                        rows++;
                    }
                }
                return "查询成功，行数: " + rows;
            }
            return "执行成功，影响行数: " + stmt.getUpdateCount();
        } catch (SQLException e) {
            throw new BusinessException("SQL 执行失败: " + e.getMessage(), e);
        }
    }

    /**
     * ETL 节点：configJson 含 pipelineId。
     * 当前模块尚未提供 EtlPipelineService，简化为记录日志，不实际执行。
     */
    private String executeEtlNode(DagNode node) {
        log.warn("ETL 节点简化执行（EtlPipelineService 未接入）: {}", node.getConfigJson());
        return "ETL 节点已跳过（未接入 EtlPipelineService）";
    }

    /**
     * AI 节点：configJson 含 skillName 与 input。
     * 跨模块依赖 ai-service（AiRouter.route），本模块不直接调用，简化为记录日志。
     */
    private String executeAiNode(DagNode node) {
        log.warn("AI 节点简化执行（跨模块依赖 ai-service 未接入）: {}", node.getConfigJson());
        return "AI 节点已跳过（未接入 ai-service）";
    }

    /**
     * SHELL 节点：出于安全考虑不实际执行命令，仅记录日志。
     */
    private String executeShellNode(DagNode node) {
        log.warn("SHELL 节点简化执行（安全考虑不执行实际命令）: {}", node.getConfigJson());
        return "SHELL 节点已跳过（安全考虑）";
    }

    /**
     * CONDITION 节点：解析 configJson 中的 condition 表达式，简化求值为 true（继续后续）。
     */
    private String executeConditionNode(DagNode node) {
        JSONObject cfg = JSONUtil.parseObj(node.getConfigJson());
        String condition = cfg.getStr("condition");
        log.info("CONDITION 节点求值（简化为 true）: {}", condition);
        return "true";
    }

    /**
     * 取消实例：将 status 改为 CANCELED 并记录结束时间。
     */
    public void cancelInstance(Long instanceId) {
        // 校验存在性（不存在会抛 BusinessException）
        wfInstanceService.getById(instanceId);
        WfInstance update = new WfInstance();
        update.setId(instanceId);
        update.setStatus(STATUS_CANCELED);
        update.setEndTime(LocalDateTime.now());
        wfInstanceService.updateById(update);
    }

}
