# 异步并发保护 Spec

## Why
项目定义了 4 个专用线程池（aiExecutor / ragExecutor / logExecutor / mcpExecutor），但没有任何业务代码实际使用它们。AI 调用记录写入、RAG 文档向量化、MCP 远程调用等耗时操作全部同步执行，阻塞 Tomcat 主线程。同时 `TenantContext` 使用 `ThreadLocal`，一旦启用异步将导致租户上下文丢失。

## What Changes
- 新增 `TenantContextTaskDecorator`，为所有线程池传递租户/用户上下文
- `AiCallRecordService.recordCall()` 改为 `@Async("logExecutor")` 异步写入
- `EmbeddingServiceImpl` 批量向量化方法改为 `@Async("ragExecutor")` + `CompletableFuture`
- `KnowledgeIngestService` 文档入库改为 `@Async("ragExecutor")`
- `McpClientImpl` 远程调用改为 `@Async("mcpExecutor")` + `CompletableFuture`
- `AiRouter` 内部 LLM 调用增加 `CompletableFuture` 超时保护
- 移除 `DataHubApplication` 上重复的 `@EnableAsync`
- 移除未使用的 `@EnableScheduling`（项目无 `@Scheduled` 方法）

## Impact
- Affected code: AsyncExecutorConfig, AiCallRecordService, EmbeddingServiceImpl, KnowledgeIngestService, McpClientImpl, AiRouter, DataHubApplication, TenantContext
- 新增文件: TenantContextTaskDecorator

## ADDED Requirements

### Requirement: 租户上下文跨线程传递
系统 SHALL 在异步线程池执行任务时自动传递 `TenantContext` 的 tenantId 和 userId，确保多租户隔离在异步场景下不失效。

#### Scenario: 异步任务中获取租户上下文
- **WHEN** 主线程设置了 tenantId=tenant_001 并调用 `@Async` 方法
- **THEN** 异步线程中 `TenantContext.getTenantId()` 返回 `tenant_001`
- **AND** 任务执行完毕后异步线程的 ThreadLocal 被清理

### Requirement: AI 调用记录异步写入
系统 SHALL 将 AI 调用记录写入操作改为异步执行，使用 `logExecutor` 线程池，不阻塞 AI 调用主流程。

#### Scenario: AI 调用后记录写入
- **WHEN** AiRouter.route() 完成一次 AI 调用
- **THEN** recordCall() 在 logExecutor 线程池异步执行
- **AND** route() 不等待记录写入完成即返回

### Requirement: RAG 向量化异步执行
系统 SHALL 将文档批量向量化操作改为异步执行，使用 `ragExecutor` 线程池，返回 `CompletableFuture` 供调用方协调。

#### Scenario: 批量文档向量化
- **WHEN** 调用 embedBatch() 方法
- **THEN** 方法立即返回 CompletableFuture
- **AND** 实际向量化在 ragExecutor 线程池执行
- **AND** 调用方可通过 future.get(timeout) 获取结果或超时

### Requirement: MCP 远程调用异步执行
系统 SHALL 将 MCP 远程调用改为异步执行，使用 `mcpExecutor` 线程池，返回 `CompletableFuture`。

#### Scenario: MCP 工具调用
- **WHEN** 调用 MCP 远程工具
- **THEN** 方法立即返回 CompletableFuture
- **AND** 实际网络调用在 mcpExecutor 线程池执行

### Requirement: AI 路由超时保护
系统 SHALL 在 AiRouter 调用 LLM 时增加超时保护，防止单次 LLM 调用无限阻塞。

#### Scenario: LLM 调用超时
- **WHEN** LLM 调用超过配置的超时时间（默认 60s）
- **THEN** 路由返回降级结果
- **AND** 记录超时错误日志

## MODIFIED Requirements

### Requirement: 线程池配置
[AsyncExecutorConfig 中所有 ThreadPoolTaskExecutor 添加 TaskDecorator，移除 @EnableScheduling]

### Requirement: 启动类注解
[DataHubApplication 移除 @EnableAsync（由 AsyncExecutorConfig 统一管理），移除 @EnableScheduling]
