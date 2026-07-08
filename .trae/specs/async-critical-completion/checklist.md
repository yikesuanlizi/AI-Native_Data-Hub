# Checklist

## P0 执行引擎异步化
- [x] SchedulerJobServiceImpl.trigger() 立即返回 RUNNING 日志，executeJob 在 aiExecutor 异步执行
- [x] EtlPipelineServiceImpl.start() 不再阻塞，executePipeline 在 aiExecutor 后台执行（fire-and-forget）
- [x] WfDefinitionServiceImpl.execute() / WfInstanceServiceImpl.retry() 改 @Async("aiExecutor")，先落库 RUNNING 实例
- [x] WfExecutionEngine.executeSqlNode() 的 Statement 已补 setQueryTimeout(60)
- [x] QualityTaskServiceImpl.execute() 改 @Async("aiExecutor")，先返回 RUNNING 任务记录 ID
- [x] WhModelServiceImpl.executeDdl() 改 @Async("aiExecutor")，先创建 RUNNING 历史记录返回 historyId
- [x] 5 个执行引擎的 @Async 方法均通过 Bean 注入调用（无 this. 自调用陷阱）

## P1 高频/一致性补全
- [x] LogRecordService.saveLog() 标注 @Async("logExecutor")，连带 ES indexLog 一并异步
- [x] AuditLogInterceptor 写请求响应不再等待日志写入
- [x] AiRouter.trySmallModel() 使用 CompletableFuture.supplyAsync + orTimeout(60s)，与 trySkill 行为一致
- [x] MetadataService.syncMetadata() 标注 @Async("ragExecutor") 返回 CompletableFuture<Void>
- [x] MetadataService.syncMetadata() 单条 insert 已改 saveBatch 批量提交
- [x] MetadataService 元数据查询已补 setQueryTimeout（DatabaseMetaData 不支持 setQueryTimeout，已说明跳过）
- [x] DatasourceConfigServiceImpl.syncMeta() 已拆分长事务，扫描写入改 @Async("ragExecutor")

## P2 超时保护补全
- [x] AiController.chat() 用 CompletableFuture.supplyAsync(aiExecutor).orTimeout(60s) 包装，超时返回友好提示
- [x] AgentOrchestrator.decomposeTask() 的 plannerAgent.call().block() 已用 CompletableFuture.orTimeout(60s) 包装
- [x] AgentOrchestrator.dispatchTask() 的 target.call().block() 已用 CompletableFuture.orTimeout(60s) 包装
- [x] SqlStudioService.execute() 的 Statement 已补 setQueryTimeout(60)
- [x] SqlStudioService.execute() 历史记录 insert 已改 @Async("logExecutor")
- [x] LogSearchService.reindexAll() 标注 @Async("logExecutor") 返回 CompletableFuture<Long>

## 通用验证
- [x] 所有 @Async 方法使用的线程池名与 AsyncExecutorConfig 定义一致（aiExecutor/ragExecutor/logExecutor/mcpExecutor）
- [x] 租户上下文通过 TenantContextTaskDecorator 透传到异步线程（无需额外处理）
- [x] 后端 mvn -q -DskipTests compile 通过
- [x] 前端 npm run build 通过
