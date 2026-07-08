# Tasks

- [x] Task 1: 调度引擎异步化（SchedulerJobServiceImpl.trigger）
  - [x] SubTask 1.1: 读取 `SchedulerExecutionEngine.executeJob()` 与 `SchedulerLog` 落库逻辑，确认日志创建点
  - [x] SubTask 1.2: 重构 trigger()：先同步创建 `status=RUNNING` 的 SchedulerLog 并返回其 ID，实际 executeJob 改 `@Async("aiExecutor")` 后台执行并回写最终状态
  - [x] SubTask 1.3: 确认 `SchedulerJobController.trigger()` 返回 RUNNING 日志，前端可轮询日志状态

- [x] Task 2: ETL 引擎异步化（EtlPipelineServiceImpl.start）
  - [x] SubTask 2.1: 读取 `EtlExecutionEngine.executePipeline()` 与 ETL 执行日志落库逻辑
  - [x] SubTask 2.2: 新增 `@Async("aiExecutor")` 包装方法执行 executePipeline，start() 调用后立即返回（fire-and-forget）；避免 @Async 自调用陷阱
  - [x] SubTask 2.3: 确认 start() 不再阻塞，执行状态通过现有 ETL 执行日志接口查询

- [x] Task 3: 工作流引擎异步化 + SQL 节点超时
  - [x] SubTask 3.1: 读取 `WfExecutionEngine.executeWorkflow()` 与 `executeSqlNode()`（确认未设 setQueryTimeout）
  - [x] SubTask 3.2: `WfDefinitionServiceImpl.execute()` / `WfInstanceServiceImpl.retry()` 改 `@Async("aiExecutor")`，先落库 RUNNING 实例再异步执行
  - [x] SubTask 3.3: `executeSqlNode()` 的 Statement 补 `setQueryTimeout(60)`

- [x] Task 4: 质量检查引擎异步化（QualityTaskServiceImpl.execute）
  - [x] SubTask 4.1: 读取 `QualityExecutionEngine.executeTask()` 与任务日志落库逻辑
  - [x] SubTask 4.2: execute() 改 `@Async("aiExecutor")`，先返回 RUNNING 任务记录 ID，前端轮询 `/{taskId}/logs`

- [x] Task 5: 数仓 DDL 引擎异步化（WhModelServiceImpl.executeDdl）
  - [x] SubTask 5.1: 读取 `WhExecutionEngine.executeDdl()` 与 `wh_ddl_history` 落库逻辑
  - [x] SubTask 5.2: executeDdl 改 `@Async("aiExecutor")`，先创建 RUNNING 历史记录返回 historyId，后台执行回写状态

- [x] Task 6: 审计日志异步写入
  - [x] SubTask 6.1: 读取 `LogRecordService.saveLog()` 及内部 `logSearchService.indexLog()` 调用
  - [x] SubTask 6.2: `saveLog()` 加 `@Async("logExecutor")`，确保 LogRecord 对象在主线程构建完成后再传递（避免 ThreadLocal 读取问题）
  - [x] SubTask 6.3: 验证 AuditLogInterceptor 调用 saveLog 后立即返回，写请求延迟不再包含日志写入

- [x] Task 7: AiRouter.trySmallModel 超时保护
  - [x] SubTask 7.1: 复制 trySkill() 的 `CompletableFuture.supplyAsync + orTimeout(60s) + exceptionally` 模式到 trySmallModel()
  - [x] SubTask 7.2: 确保超时返回 fallback SkillOutput 并记录日志，与 trySkill 行为一致

- [x] Task 8: 元数据同步异步化与批量优化
  - [x] SubTask 8.1: `MetadataService.syncMetadata()` 改 `@Async("ragExecutor")` 返回 `CompletableFuture<Void>`
  - [x] SubTask 8.2: 单条 insert 改 `saveBatch` 批量提交
  - [x] SubTask 8.3: 元数据查询补 `setQueryTimeout`（DatabaseMetaData 不支持 setQueryTimeout，已说明跳过），调用方适配 CompletableFuture

- [x] Task 9: 数据源元数据同步拆事务
  - [x] SubTask 9.1: `DatasourceConfigServiceImpl.syncMeta()` 拆分：删除旧元数据同步提交，扫描写入改 `@Async("ragExecutor")`
  - [x] SubTask 9.2: 去除扫描段的 `@Transactional`，改为分批提交

- [x] Task 10: AI 对话超时保护（AiController.chat）
  - [x] SubTask 10.1: `chat()` 用 `CompletableFuture.supplyAsync(() -> dataHubAgent.call(...).block(), aiExecutor).orTimeout(60, SECONDS).exceptionally(...)` 包装
  - [x] SubTask 10.2: 超时返回友好提示，与 AiRouter 60s 策略一致

- [x] Task 11: Multi-Agent 编排超时保护
  - [x] SubTask 11.1: `AgentOrchestrator.decomposeTask()` 的 `plannerAgent.call().block()` 用 `CompletableFuture.orTimeout(60s)` 包装
  - [x] SubTask 11.2: `dispatchTask()` 的 `target.call().block()` 同样包装，单次超时即降级
  - [x] SubTask 11.3: 无依赖子任务间可选用 `CompletableFuture.allOf` 并发分发（可选优化）

- [x] Task 12: SQL Studio 查询超时 + 历史异步
  - [x] SubTask 12.1: `SqlStudioService.execute()` 的 Statement 补 `setQueryTimeout(60)`
  - [x] SubTask 12.2: `finally` 中 `sqlHistoryMapper.insert` 改为 `@Async("logExecutor")` 异步写入

- [x] Task 13: 日志重建异步化
  - [x] SubTask 13.1: `LogSearchService.reindexAll()` 改 `@Async("logExecutor")` 返回 `CompletableFuture<Long>`
  - [x] SubTask 13.2: 调用方 `LogSearchController.reindex()` 适配 CompletableFuture，返回任务句柄或进度

- [x] Task 14: 编译验证
  - [x] SubTask 14.1: 后端 `mvn -q -DskipTests compile` 通过（exit code 0）
  - [x] SubTask 14.2: 前端 `npx vite build` 通过（✓ built in 21.39s，仅后端改动，前端不受影响）

- [x] Task 15: 修复检查点 3 和 5（工作流/质量引擎先落库 RUNNING 记录）
  - [x] SubTask 15.1: WfExecutionEngine 拆分 createRunningInstance(同步) + executeExistingInstance(异步执行节点)
  - [x] SubTask 15.2: WfDefinitionServiceImpl.execute() / WfInstanceServiceImpl.retry() 先同步创建 RUNNING 实例返回 instanceId，再异步执行
  - [x] SubTask 15.3: WfDefinitionService/WfInstanceService 接口与 Controller 适配返回 Long instanceId
  - [x] SubTask 15.4: QualityExecutionEngine 新增 createRunningSummaryLog(同步) + executeTaskAndUpdateSummary(异步)
  - [x] SubTask 15.5: QualityTaskServiceImpl.execute() 先同步创建 RUNNING 汇总日志返回 logId，再异步执行
  - [x] SubTask 15.6: 重新编译验证 mvn -q -DskipTests compile（exit code 0）

# Task Dependencies
- Task 1-5（执行引擎）相互独立，可并行
- Task 6/7/8/9/10/11/12/13 相互独立，可并行
- 所有任务依赖上一轮已就绪的 `TenantContextTaskDecorator` 与 `AsyncExecutorConfig`（已完成，无需重复）
- Task 14 依赖所有前置任务完成
