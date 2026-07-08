# Checklist

- [x] TenantContextTaskDecorator 已创建，实现 TaskDecorator 接口
- [x] 装饰器在任务执行前复制主线程的 tenantId/userId，执行后清理 ThreadLocal
- [x] AsyncExecutorConfig 的 buildExecutor() 为所有 4 个线程池设置了 TaskDecorator
- [x] AiCallRecordService.recordCall() 标注了 @Async("logExecutor")
- [x] EmbeddingServiceImpl 批量向量化方法标注 @Async("ragExecutor") 并返回 CompletableFuture
- [x] KnowledgeIngestService 文档入库方法标注 @Async("ragExecutor")
- [x] McpClientImpl 远程调用方法标注 @Async("mcpExecutor") 并返回 CompletableFuture
- [x] McpServerController 调用方已适配 CompletableFuture 获取结果
- [x] AiRouter.trySkill() 内部 LLM 调用有 CompletableFuture 超时保护（默认 60s）
- [x] 超时后返回降级 SkillOutput 并记录日志
- [x] DataHubApplication 移除了 @EnableAsync
- [x] AsyncExecutorConfig 移除了 @EnableScheduling
- [x] 后端 mvn -q -DskipTests compile 通过
- [x] 前端 npm run build 通过
