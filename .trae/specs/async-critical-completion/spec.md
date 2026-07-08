# 异步刚需函数补全 Spec

## Why
上一轮 `async-concurrency-protection` 仅覆盖 5 个函数（AI 记录 / RAG 向量化 / MCP / AiRouter.trySkill）。排查发现仍有大量"刚需"函数同步阻塞 Tomcat 主线程：
- **5 个执行引擎入口**（调度/ETL/工作流/质量/数仓 DDL）单次可阻塞数分钟到 10 分钟，且 HTTP 请求必须等任务跑完才返回；
- **审计日志写入**作用于每个 POST/PUT/DELETE 请求，同步落 PG + ES 索引，抬高所有写接口延迟；
- **元数据全量同步**逐行 insert、无超时、持事务扫描，大库可阻塞数十分钟；
- **AI 调用链多处无超时**：`AiController.chat` 直接 `.block()`、`AgentOrchestrator` 串联多次 LLM `.block()`、`AiRouter.trySmallModel` 与已保护的 `trySkill` 形成一致性缺口；
- **SQL Studio 执行未设 `setQueryTimeout`**，慢查询可无限期阻塞主线程。

这些是真正高频/长耗时/外部依赖的刚需路径，需要补全 `@Async` 或 `CompletableFuture` 并发保护。

## What Changes
- **P0 执行引擎异步化**（5 处）：改为"先同步落库 RUNNING 记录 → `@Async("aiExecutor")` 后台执行并回写结果 → HTTP 立即返回记录 ID"，前端通过现有日志/历史接口轮询。
  - `SchedulerJobServiceImpl.trigger()`
  - `EtlPipelineServiceImpl.start()`（void，改为 fire-and-forget `@Async`）
  - `WfDefinitionServiceImpl.execute()` / `WfInstanceServiceImpl.retry()`（+ 给工作流 SQL 节点补 `setQueryTimeout`）
  - `QualityTaskServiceImpl.execute()`
  - `WhModelServiceImpl.executeDdl()`
- **P1 高频/一致性补全**：
  - `LogRecordService.saveLog()` 改 `@Async("logExecutor")`（连带 ES `indexLog` 一并异步）
  - `AiRouter.trySmallModel()` 复制 `trySkill` 的 `CompletableFuture.supplyAsync + orTimeout(60s)` 模式
  - `MetadataService.syncMetadata()` 改 `@Async("ragExecutor")` + `saveBatch` + `setQueryTimeout`
  - `DatasourceConfigServiceImpl.syncMeta()` 拆长事务 + `@Async("ragExecutor")`
- **P2 超时保护补全**：
  - `AiController.chat()` 用 `CompletableFuture.supplyAsync(aiExecutor).orTimeout(60s)`
  - `AgentOrchestrator.decomposeTask()/dispatchTask()` 每个 `.block()` 用 `CompletableFuture.orTimeout(60s)` 包装
  - `SqlStudioService.execute()` 补 `stmt.setQueryTimeout(60)` + 历史 insert 改 `@Async("logExecutor")`
  - `LogSearchService.reindexAll()` 改 `@Async("logExecutor")` 返回 `CompletableFuture<Long>`

## Impact
- Affected code: scheduler/etl/workflow/quality/warehouse 五大执行引擎 Service 与 Engine、AuditLogInterceptor、LogRecordService、LogSearchService、MetadataService、DatasourceConfigServiceImpl、AiRouter、AiController、AgentOrchestrator、SqlStudioService
- Affected contracts: 5 个执行引擎 HTTP 端点由"同步返回最终结果"改为"立即返回 RUNNING 记录 ID"，前端需改为轮询日志/历史状态（前端已有部分轮询能力）
- 复用基础设施：`AsyncExecutorConfig` 4 个线程池 + `TenantContextTaskDecorator`（已就绪，无需新增线程池）

## ADDED Requirements

### Requirement: 执行引擎异步化
系统 SHALL 将调度/ETL/工作流/质量/数仓 DDL 五类执行引擎入口改为异步执行：先同步创建 `RUNNING` 状态的日志/历史记录并返回其 ID，实际执行在 `aiExecutor` 线程池后台进行，完成后回写最终状态。HTTP 请求 SHALL NOT 等待任务执行完成。

#### Scenario: 手动触发调度任务
- **WHEN** 用户调用 `POST /api/scheduler/job/trigger/{id}`
- **THEN** 立即返回 `status=RUNNING` 的 SchedulerLog
- **AND** 实际任务在 aiExecutor 线程池执行
- **AND** 执行完成后日志状态更新为 SUCCESS/FAILED

#### Scenario: ETL 流水线启动
- **WHEN** 用户调用 `POST /api/etl/pipeline/start/{id}`
- **THEN** 流水线状态置为启用并立即返回
- **AND** executePipeline 在 aiExecutor 后台执行
- **AND** 租户上下文透传到异步线程

### Requirement: 审计日志异步写入
系统 SHALL 将审计日志写入（含 PG 落库与 ES 索引）改为 `@Async("logExecutor")` 异步执行，不阻塞被审计的写请求主流程。

#### Scenario: 写接口审计
- **WHEN** 任意 POST/PUT/DELETE 请求完成
- **THEN** saveLog() 在 logExecutor 线程池异步执行
- **AND** 主请求响应不等待日志写入
- **AND** 日志写入失败不影响主流程

### Requirement: 小模型调用超时保护
系统 SHALL 为 `AiRouter.trySmallModel()` 提供与大模型 `trySkill()` 一致的超时保护，使用 `CompletableFuture.supplyAsync + orTimeout(60s)`，超时后返回降级结果。

#### Scenario: 小模型调用超时
- **WHEN** 小模型调用超过 60s
- **THEN** 返回 fallback SkillOutput
- **AND** 记录超时日志

### Requirement: 元数据同步异步化与批量优化
系统 SHALL 将 `MetadataService.syncMetadata()` 改为 `@Async("ragExecutor")` 异步执行，字段/表写入使用 `saveBatch` 批量提交，元数据查询补 `setQueryTimeout`，返回 `CompletableFuture<Void>`。

#### Scenario: 全量元数据同步
- **WHEN** 调用 syncMetadata()
- **THEN** 立即返回 CompletableFuture
- **AND** 实际扫描与写入在 ragExecutor 执行
- **AND** 写入采用批量提交

### Requirement: 数据源元数据同步拆事务
系统 SHALL 将 `DatasourceConfigServiceImpl.syncMeta()` 的长事务拆分：删除旧元数据同步提交后，扫描写入改为 `@Async("ragExecutor")`，避免扫描期间长时间持有 DB 连接与事务。

### Requirement: AI 对话超时保护
系统 SHALL 为 `AiController.chat()` 的 `dataHubAgent.call().block()` 增加 `CompletableFuture.supplyAsync(aiExecutor).orTimeout(60s)` 保护，超时返回友好提示。

### Requirement: Multi-Agent 编排超时保护
系统 SHALL 为 `AgentOrchestrator` 中每次 `agent.call().block()` 增加 `CompletableFuture.orTimeout(60s)` 保护，单次 LLM 调用超时即降级，避免编排链路无限阻塞。

### Requirement: SQL Studio 查询超时与历史异步
系统 SHALL 为 `SqlStudioService.execute()` 补 `Statement.setQueryTimeout(60)`，并将历史记录 insert 改为 `@Async("logExecutor")`。

#### Scenario: SQL 执行慢查询
- **WHEN** 执行的 SQL 超过 60s
- **THEN** 查询被超时中断
- **AND** 返回超时错误而非无限阻塞

### Requirement: 日志重建异步化
系统 SHALL 将 `LogSearchService.reindexAll()` 改为 `@Async("logExecutor")` 返回 `CompletableFuture<Long>`，避免全量重建阻塞主线程。

## MODIFIED Requirements

### Requirement: 线程池使用
[aiExecutor 承载 5 类执行引擎 + AI 对话/编排；ragExecutor 承载元数据同步；logExecutor 承载审计日志/SQL 历史/日志重建；mcpExecutor 保持不变]

## REMOVED Requirements
（无）
