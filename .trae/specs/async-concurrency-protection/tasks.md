# Tasks

- [x] Task 1: 创建 TenantContextTaskDecorator，为线程池传递租户上下文
  - [x] SubTask 1.1: 新建 `com.dataphub.common.config.TenantContextTaskDecorator` 实现 `TaskDecorator`
  - [x] SubTask 1.2: 在装饰器中复制主线程的 tenantId/userId 到子线程，执行后清理
  - [x] SubTask 1.3: 在 `AsyncExecutorConfig.buildExecutor()` 中为所有 ThreadPoolTaskExecutor 设置该装饰器

- [x] Task 2: AI 调用记录异步写入
  - [x] SubTask 2.1: `AiCallRecordService.recordCall()` 方法添加 `@Async("logExecutor")` 注解
  - [x] SubTask 2.2: 确认 AiRouter 调用 recordCall() 后不需要等待其完成

- [x] Task 3: RAG 向量化异步执行
  - [x] SubTask 3.1: 读取 `EmbeddingServiceImpl` 和 `KnowledgeIngestService` 当前代码
  - [x] SubTask 3.2: 批量向量化方法改为 `@Async("ragExecutor")` 返回 `CompletableFuture`
  - [x] SubTask 3.3: 文档入库方法改为 `@Async("ragExecutor")`

- [x] Task 4: MCP 远程调用异步执行
  - [x] SubTask 4.1: 读取 `McpClientImpl` 当前代码
  - [x] SubTask 4.2: 远程调用方法改为 `@Async("mcpExecutor")` 返回 `CompletableFuture`
  - [x] SubTask 4.3: 调用方（McpServerController）适配 CompletableFuture 获取结果

- [x] Task 5: AiRouter LLM 调用超时保护
  - [x] SubTask 5.1: 在 `AiRouter.trySkill()` 中用 `CompletableFuture.supplyAsync()` 包装 LLM 调用
  - [x] SubTask 5.2: 添加 `.orTimeout(60, TimeUnit.SECONDS)` 超时控制
  - [x] SubTask 5.3: 超时后返回降级 SkillOutput 并记录日志

- [x] Task 6: 清理冗余注解
  - [x] SubTask 6.1: `DataHubApplication` 移除 `@EnableAsync`
  - [x] SubTask 6.2: `AsyncExecutorConfig` 移除 `@EnableScheduling`

- [x] Task 7: 编译验证
  - [x] SubTask 7.1: 后端 `mvn -q -DskipTests compile` 通过
  - [x] SubTask 7.2: 前端 `npm run build` 不受影响

# Task Dependencies
- Task 2/3/4/5 依赖 Task 1（TaskDecorator 是异步安全的前提）
- Task 6 与其他任务无依赖，可并行
