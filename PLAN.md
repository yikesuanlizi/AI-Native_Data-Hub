# AI-Native Data Hub 总计划文档

> 版本：v1.0  ｜  创建日期：2026-07-05  ｜  状态：设计中

---

## 一、项目定位

**AI-Native Data Hub** 是一个 **AI First（而非 AI Only）** 的数据中台。

核心理念：
- **Domain Service 永远可以脱离 AI 运行** —— 80% 的页面是普通 CRUD + 业务逻辑
- **AI 是增强而不是替代** —— 通过 "AI Mode" 开关，让用户按需调用模型
- **AI Strategy 调度层** —— 缓存 / 规则 / 小模型 / 大模型 四级分流，成本可控
- **大模型 API 在界面可配置** —— 不写死任何模型，租户自助配置 API Key、Base URL、模型选择

定位差异：
| 对比项 | 传统数据中台 | 纯 AI 数据平台 | **AI-Native Data Hub** |
|---|---|---|---|
| AI 角色 | 无 / 附加问数 | AI 强制（每步都走 LLM） | **AI First，按需触发** |
| 成本 | 低 | 不可控 | **可控（Strategy 分流）** |
| 稳定性 | 高 | 低（强依赖 LLM） | **高（Domain 独立）** |
| 落地难度 | 中 | 高 | **中** |

---

## 二、整体架构

### 三层架构

```
┌─────────────────────────────────────────────────────────────────┐
│                     前端管理台 (Vue3 + TS)                       │
│  TailwindCSS + Element Plus + Pinia + Vue Router + ECharts     │
│  每个模块都有 [○ 普通模式] / [● AI模式] 切换                    │
└────────────────────────────┬────────────────────────────────────┘
                             │ REST + WebSocket(SSE)
┌────────────────────────────▼────────────────────────────────────┐
│                    API 网关层 (Spring Cloud Gateway)             │
│              认证 / 路由 / 限流 / 多租户上下文                   │
└──────┬───────────────────────────────────────────────────────────┘
       │
       │  Domain 业务请求 + AI 请求
       │
┌──────▼──────────────────────────────────────────────────────────┐
│          Backend Service (Spring Boot 3 + Java 21)               │
│          （AI 模块融合于 backend，无独立服务）                    │
│                                                                  │
│  ┌─────────────────────────┐    ┌─────────────────────────────┐ │
│  │  Domain Service         │    │  AI Layer（AgentScope 2.0）  │ │
│  │  com.dataphub.*         │◄──►│  com.dataphub.ai.*           │ │
│  │  ETL / Workflow /       │ 进程│  AI Strategy 调度            │ │
│  │  Warehouse / Metadata / │ 内调│  ├ 缓存命中                  │ │
│  │  Catalog / Quality /    │ 用  │  ├ 规则 / 模板               │ │
│  │  Scheduler / BI /       │     │  ├ 小模型                    │ │
│  │  SQL Studio / Log /     │     │  └ 大模型 + 降级             │ │
│  │  Auth / Tenant / System │     │                              │ │
│  └──────────────┬──────────┘     │  ├ Planner Agent（任务规划） │ │
│                 │                 │  ├ Copilot Agent（模块助手） │ │
│                 │                 │  ├ Workflow Agent（生成 DAG）│ │
│                 │                 │  ├ Knowledge Agent（RAG）    │ │
│                 │                 │  ├ Skills 仓库（原子能力）   │ │
│                 │                 │  ├ Memory（分层记忆）        │ │
│                 │                 │  ├ MCP 工具集成              │ │
│                 │                 │  └ Workspace（Markdown 底座）│ │
│                 │                 └──────────────┬──────────────┘ │
└─────────────────┼────────────────────────────────┼────────────────┘
                  │                                │
┌─────────────────▼────────────────────────────────▼────────────────┐
│                       基础设施层                                  │
│  PostgreSQL │ Redis │ Kafka │ Elasticsearch │ Milvus │           │
│  MinIO │ ClickHouse │ DolphinScheduler                         │
└──────────────────────────────────────────────────────────────────┘
```

### 关键设计原则

1. **Domain 与 AI 解耦（同进程分层）**：AI 模块位于 `backend/src/main/java/com/dataphub/ai/`，与 Domain Service 在同一 Spring Boot 进程内，但通过 `MetadataTools` / `SqlExecuteTools` 等 Tool 接口调用业务能力，不直接访问数据库。AI 调用失败可降级到普通模式，业务流程不受影响。
2. **多租户原生隔离**：基于 Sa-Token + MyBatis Plus 多租户拦截器，所有表带 `tenant_id`。AI 层的 AgentScope RuntimeContext 也支持 `org/user/agent/session` 多维度隔离。
3. **大模型 API 配置化**：所有模型配置存数据库（`ai_model_config` 表），租户在设置界面自助配置 Provider / API Key / Base URL / Model / Temperature，后端启动时不依赖任何固定 Key。
4. **虚拟线程**：Java 21 虚拟线程全开（`spring.threads.virtual.enabled=true`），高并发 IO 场景吞吐量提升数倍。

---

## 三、技术栈

| 层 | 选型 | 版本 | 理由 |
|---|---|---|---|
| JDK | OpenJDK | 21 LTS | 虚拟线程 + Pattern Matching + Record |
| 构建工具 | Maven | 3.9+ | 多模块管理 |
| Domain Service | Spring Boot | 3.3.x | Java 21 原生支持 |
| AI Layer（融合于 backend） | Spring Boot + AgentScope | 3.3.x + 2.0.0-RC1 | 阿里 AgentScope Java，企业级 Multi-Agent；与 Domain 同进程 |
| ORM | MyBatis Plus | 3.5.x | 多租户插件 + 代码生成 |
| 数据库 | PostgreSQL | 15 | 主库 + 元数据 |
| OLAP | ClickHouse | 24.x | 数据仓库 |
| 缓存 | Redis | 7.x | 会话 / 限流 / 锁 |
| 消息队列 | Kafka | 3.7 | 实时数据 + 事件总线 |
| 搜索 | Elasticsearch | 8.x | 日志 + 全文检索 |
| 向量库 | Milvus | 2.4 | RAG 检索 |
| 对象存储 | MinIO | 最新 | 文件 / 数据集 |
| 调度 | DolphinScheduler | 3.2 | 任务调度 |
| 权限 | Sa-Token | 1.38+ | 多租户 + RBAC + JWT |
| AI 框架 | AgentScope Java | 2.0.0-RC1 | 阿里达摩院，多租户隔离 + 工程化 |
| LLM | DeepSeek / 通义 / OpenAI / Ollama | - | 配置化，租户可选 |
| 嵌入模型 | bge-m3 | - | 中文效果好 |
| 前端 | Vue 3 + TypeScript | 3.4+ | 标准栈 |
| UI 库 | Element Plus + TailwindCSS | - | EP 做复杂组件，TW 做布局/自定义 |
| 构建 | Vite | 5.x | 极速 HMR |
| 图表 | ECharts | 5.x | 仪表盘 |
| 状态管理 | Pinia | 2.x | Vue3 官方推荐 |
| 部署 | Docker Compose（开发）+ K8s（生产） | - | 一键启动 / 弹性扩展 |

---

## 四、模块清单与 AI 覆盖率

| 模块 | 普通功能 | AI 功能（AI Mode 开关） | AI 比例 |
|---|---|---|---|
| 登录/认证 | 账号密码 / 验证码 / SSO | - | 0% |
| 用户权限 | RBAC / 用户组 / 角色 | - | 0% |
| 多租户 | 租户管理 / 资源隔离 / 配额 | - | 0% |
| 数据源管理 | CRUD / 连接测试 / 元数据扫描 | AI 诊断连接失败 / 自然语言生成连接配置 | 10% |
| ETL | 拖拽节点 / Extract-Transform-Load | Agent 生成 Pipeline / 优化建议 | 40% |
| Workflow | 节点 / 连线 / Cron | Agent 生成 DAG / 失败分析 | 30% |
| SQL Studio | 编辑 / 执行 / 结果查看 / 历史 | 解释 SQL / 优化 SQL / 生成 SQL / Review | 60% |
| 元数据 | 浏览 / 搜索 / 血缘 / 影响分析 | 字段说明生成（按钮触发）/ 自动打标签 | 20% |
| 数据目录 | CRUD / 分类 / 标签 / 权限 | 智能分类 / 自动编目 | 20% |
| 数仓建模 | ODS/DWD/DWS/ADS / DDL / 分层 | 推荐模型 / 生成 DDL / 推荐维度 | 15% |
| 仪表盘 | 拖拽图表 / 仪表盘 / 大屏 | Agent 生成驾驶舱 / 智能洞察 | 50% |
| 数据质量 | 规则 / 调度 / 报告 | 异常原因分析 / 规则推荐 | 30% |
| 调度中心 | Quartz / 任务 / 监控 | 失败诊断 / 修复建议 | 10% |
| 日志中心 | ES 检索 / 日志查询 | 错误总结 / 异常解释 | 20% |
| **AI 配置中心** | 模型管理 / Prompt / MCP / Skills / Agent / Memory / Cache | 100% AI 相关 | 100% |
| **Agent 中心** | Agent CRUD / 会话监控 | Agent 运行 / 调试 | 100% |
| **知识库** | 文档 CRUD / 摄入 / 检索 | RAG 检索 / 问答 | 100% |
| 系统配置 | 中间件配置 / 模型配置 | - | 0% |
| **AI Monitor** | - | 调用链 / Token 统计 / 成本报表 / 质量评估 | 100% |

**整体 AI 覆盖率约 25%** —— 80% 的请求走普通后端，只有高价值场景才调用模型。

---

## 五、AI Strategy 调度层（核心创新）

```
                用户操作
                     │
          是否需要 AI？（前端 AI Mode 开关）
                     │
          ┌──────────┴──────────┐
          │                     │
      不需要                 需要
          │                     │
     Domain Service       AI Strategy
                                │
                 ┌──────────────┼──────────────┐
                 │              │              │
             命中缓存      规则/模板        模型调用
                 │              │              │
                 │           ┌──┴──┐      ┌────┴────┐
                 │         小模型  规则引擎  大模型   降级
                 │       (本地)  (正则/SQL) (DeepSeek) │
                 │              │              │      │
                 └──────────────┴──────────────┘      │
                                │                     │
                      ┌─────────┴─────────┐          │
                      │                   │          │
                  审计日志            成本计量        │
                  (谁/何时/           (token/费用     │
                   调用了什么)        按租户统计)     │
                                                      │
                                              （连续失败/超时）
                                                  │
                                            降级到规则
```

### 四级分流策略

| 级别 | 适用场景 | 响应时间 | 成本 |
|---|---|---|---|
| L1 缓存 | 相同 SQL 解释、字段说明（已生成过） | <10ms | 0 |
| L2 规则/模板 | 简单字段说明（有规则模板）、SQL 语法检查 | <50ms | 0 |
| L3 小模型 | 简单分类、意图识别（本地 Ollama / qwen-turbo） | 200-500ms | 低 |
| L4 大模型 | 复杂生成（SQL 生成、Pipeline 生成、洞察分析） | 1-5s | 中 |

### 降级策略
- 大模型连续失败 3 次 → 降级到小模型
- 小模型失败 → 降级到规则模板
- 全部失败 → 返回"AI 服务暂不可用，已切换普通模式"

### 成本计量
- 每次调用记录：租户 / 用户 / 模块 / Skill / 模型 / 输入 token / 输出 token / 费用 / 耗时
- 月度成本报表，租户可设预算告警

---

## 六、模块详细设计

### 6.1 Domain Service（backend 模块）

包结构：`com.dataphub.{module}`

| 子模块 | 关键表 | 关键 API |
|---|---|---|
| auth | sys_user / sys_role / sys_permission / sys_user_role | 登录 / RBAC / JWT |
| tenant | sys_tenant / sys_tenant_quota | 租户 CRUD / 配额 |
| datasource | datasource_config / datasource_field | CRUD / 连接测试 / 元数据扫描 |
| etl | etl_pipeline / etl_node / etl_edge / etl_task | 流程设计 / 执行 / 监控 |
| workflow | wf_definition / wf_instance / wf_node | DAG 设计 / 调度 |
| warehouse | wh_model / wh_table / wh_layer / wh_ddl | 模型管理 / DDL 生成 |
| metadata | meta_database / meta_table / meta_field / meta_lineage | 元数据 / 血缘 |
| catalog | catalog_category / catalog_asset / catalog_tag | 资产目录 |
| quality | quality_rule / quality_task / quality_report | 规则 / 执行 / 报告 |
| scheduler | scheduler_job / scheduler_log | Quartz 调度 |
| bi | bi_dashboard / bi_chart / bi_dataset | 仪表盘 |
| sqlstudio | sql_history / sql_snapshot | SQL 执行 / 历史 |
| log | log_record | ES 日志查询 |
| system | sys_config / sys_dict | 系统配置 |

### 6.2 AI Layer（backend/ai 模块）

包结构：`com.dataphub.ai.{layer}`（位于 backend 模块内，与 Domain 同进程）

#### 6.2.1 AI Strategy 层（`strategy`）
- `AiRouter` —— 入口，根据请求类型选路
- `CacheStrategy` —— Redis 缓存（key = sha256(input)+tenant_id）
- `RuleStrategy` —— 规则模板（DB 配置）
- `ModelStrategy` —— 模型调用（按任务路由大小模型）
- `FallbackManager` —— 降级管理
- `CostMeter` —— 成本计量

#### 6.2.2 Skills 仓库（`skills`）
每个 Skill 一个类，实现 `Skill` 接口：

| Skill | 输入 | 输出 | 推荐模型 |
|---|---|---|---|
| `SqlExplainSkill` | SQL 文本 | 解释文本 | qwen-turbo |
| `SqlOptimizeSkill` | SQL + schema | 优化后 SQL + 说明 | deepseek-v3 |
| `SqlGenerateSkill` | 自然语言 + schema | SQL | deepseek-v3 |
| `SqlReviewSkill` | SQL | Review 报告 | deepseek-v3 |
| `FieldDescribeSkill` | 字段名 + 样本数据 | 字段说明 | qwen-turbo |
| `EtlPipelineGenSkill` | 业务描述 + 数据源 | Pipeline JSON | deepseek-v3 |
| `DashboardGenSkill` | 业务需求 + 数据集 | Dashboard JSON | deepseek-v3 |
| `LogDiagnoseSkill` | 错误日志 | 诊断报告 | qwen-plus |
| `QualityAnalyzeSkill` | 质量报告 | 异常原因分析 | deepseek-v3 |
| `LineageParseSkill` | SQL/脚本 | 血缘关系 | qwen-plus |

#### 6.2.3 Agents（`agents`）
基于 AgentScope 2.0 的 HarnessAgent：

| Agent | 职责 | 子 Agent |
|---|---|---|
| `PlannerAgent` | 任务规划，拆解复杂任务 | - |
| `CopilotAgent` | 模块级 AI 助手（每个模块一个） | - |
| `WorkflowAgent` | 生成 ETL/调度 DAG | PlannerAgent |
| `KnowledgeAgent` | RAG 知识检索 + 问答 | - |

#### 6.2.4 Knowledge（`knowledge`）
三层知识库：
- `BusinessKnowledge` —— 业务知识（数据模型说明、指标定义、业务流程）
- `SchemaKnowledge` —— 数据结构知识（表结构、字段语义、关系）
- `OperationKnowledge` —— 运维知识（常见错误、SQL 模板、最佳实践）

#### 6.2.5 MCP（`mcp`）
- MCP Server 暴露 Domain Service 能力（查询元数据 / 执行 SQL / 查询任务）
- MCP Client 接入外部工具（数据库 / 文档系统）

#### 6.2.6 AI Monitor（`monitor`）
- 调用链追踪（OpenTelemetry）
- Token 统计（按租户/模块/用户）
- 成本报表
- 质量评估（用户反馈 / 输出评分）

### 6.3 Frontend（frontend 模块）

每个业务页面统一布局：

```
┌────────────────────────────────────────────────────┐
│  [模块标题]    [○ 普通模式] [● AI模式]    [AI助手]  │
├────────────────────────────────────────────────────┤
│                                                    │
│              模块主内容区                           │
│                                                    │
└────────────────────────────────────────────────────┘

AI Mode 开启时：
- 出现 AI 操作按钮（解释 / 优化 / 生成 / Review）
- 选中元素可触发 AI（如选中 SQL → 一键解释）
- 右侧 AI 助手抽屉（Copilot 对话）
```

通用组件：
- `AiModeSwitch` —— 模式切换开关
- `AiCopilot` —— 通用 AI 助手抽屉
- `AiActionButton` —— AI 操作按钮
- `AiResultPanel` —— AI 结果展示面板
- `ModelConfigDialog` —— 模型配置弹窗

---

## 七、多租户设计

### 数据隔离
- 所有业务表带 `tenant_id` 字段
- MyBatis Plus `TenantLineInnerInterceptor` 自动注入租户条件
- Sa-Token `StpUtil.getLoginIdAsString()` 解析租户上下文

### AI 层隔离
- AgentScope `RuntimeContext` 设置 `orgId = tenantId`
- Workspace 路径按租户隔离：`.agentscope/workspace/{tenantId}/`
- 向量库 Milvus 按租户分 collection
- 模型配置按租户隔离（`ai_model_config.tenant_id`）

### 资源配额
- 每租户：最大用户数 / 数据源数 / ETL 任务数 / 月度 AI Token 配额
- 超额拒绝并提示升级

---

## 八、大模型配置（界面可配置）

### 数据表 `ai_model_config`

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint | 主键 |
| tenant_id | bigint | 租户 |
| provider | varchar | openai / deepseek / qwen / ollama / anthropic / gemini |
| api_key | varchar | 加密存储（AES） |
| base_url | varchar | 自定义 endpoint |
| model_name | varchar | qwen-plus / deepseek-v3 / gpt-4o ... |
| model_type | varchar | chat / embedding |
| temperature | decimal | 温度 |
| max_tokens | int | 最大 token |
| is_default | tinyint | 是否默认 |
| status | tinyint | 启用/禁用 |
| created_at / updated_at | datetime | 时间 |

### 配置流程
1. 管理员进入「AI 配置中心 → 模型管理」
2. 新增模型配置：选 Provider / 填 API Key / Base URL / Model
3. 点击"测试连接" → 后端发送一个 hello 请求验证
4. 标记为默认 → AI 模块（backend/ai）读取默认配置调用
5. 支持配置多个模型，不同 Skill 可指定不同模型

### 解密
- API Key 使用 AES 加密存储，密钥从环境变量 `DATAHUB_AES_KEY` 读取
- backend 启动时加载到内存，定时刷新

---

## 九、项目结构

```
AI-Native_Data-Hub/
├── docs/                              # 文档
│   ├── PLAN.md                        # 本文档
│   ├── architecture.md                # 架构详解
│   ├── ai-strategy.md                 # AI Strategy 设计
│   └── module-design.md               # 模块设计
├── backend/                           # Backend Service (Spring Boot 3 + Java 21，含 Domain + AI)
│   ├── pom.xml
│   └── src/main/java/com/dataphub/
│       ├── DataHubApplication.java    # 唯一入口（Domain + AI 同进程）
│       ├── common/                    # 公共（异常/响应/工具/拦截器）
│       ├── auth/                      # 认证（Sa-Token + JWT）
│       ├── tenant/                    # 多租户
│       ├── datasource/                # 数据源管理
│       ├── etl/                       # ETL
│       ├── workflow/                  # 工作流
│       ├── warehouse/                 # 数仓
│       ├── metadata/                  # 元数据
│       ├── catalog/                   # 数据目录
│       ├── quality/                   # 数据质量
│       ├── scheduler/                 # 调度
│       ├── bi/                        # 仪表盘
│       ├── sqlstudio/                 # SQL 工作台
│       ├── log/                       # 日志中心
│       ├── system/                    # 系统配置
│       └── ai/                        # AI Layer（AgentScope 2.0）
│           ├── strategy/              # AI Strategy 调度层
│           ├── agent/                 # Agent 编排（AgentScope）
│           ├── skills/                # 原子 AI 能力
│           ├── mcp/                   # MCP 工具集成
│           ├── rag/                   # 知识库 / RAG
│           ├── models/                # LLM 模型管理
│           ├── monitor/               # AI 可观测性
│           ├── controller/            # AI / RAG / MCP / Monitor API 路由
│           ├── config/                # Agent / Skill 自动注册配置
│           └── tools/                 # Domain 能力 Tool（元数据 / SQL 执行）
├── frontend/                          # Vue3 + TS + Tailwind + Element Plus
│   ├── package.json
│   ├── vite.config.ts
│   ├── tailwind.config.js
│   └── src/
│       ├── main.ts
│       ├── App.vue
│       ├── views/                     # 页面
│       ├── components/                # 组件
│       │   └── ai/                    # AI 通用组件
│       ├── api/                       # 接口
│       ├── stores/                    # Pinia
│       └── router/                    # 路由
├── deploy/
│   ├── docker/
│   │   ├── docker-compose.yml         # 全栈一键启动
│   │   ├── backend/Dockerfile         # 后端镜像（含 AI 模块）
│   │   └── frontend/Dockerfile
│   └── k8s/                           # K8s 部署
│       ├── namespace.yaml
│       ├── configmap.yaml
│       ├── secret.yaml
│       ├── postgres-statefulset.yaml
│       ├── redis-statefulset.yaml
│       ├── backend-deployment.yaml
│       ├── frontend-deployment.yaml
│       └── ingress.yaml
├── scripts/
│   ├── init-db.sql                    # 初始化数据库
│   └── start.sh                       # 启动脚本
├── .gitignore
├── README.md
└── PLAN.md                            # 本文档
```

---

## 十、开发路线图

### Phase 1：基础骨架（当前）
- [x] 项目目录结构
- [x] 总计划文档
- [ ] Docker Compose（中间件）
- [ ] backend pom.xml + 入口 + 配置（含 AI 模块 `com.dataphub.ai`）
- [ ] frontend 脚手架（Vite + Vue3 + TW + EP）
- [ ] 数据库初始化脚本（多租户表 + 模型配置表）
- [ ] K8s 部署文件

### Phase 2：核心 Domain（MVP）
- [ ] 认证 + 多租户 + RBAC
- [ ] 数据源管理（CRUD + 连接测试）
- [ ] SQL Studio（编辑 + 执行 + 历史）
- [ ] 元数据管理（扫描 + 浏览 + 血缘）
- [ ] 系统配置

### Phase 3：AI 接入
- [ ] AI Strategy 调度层
- [ ] 模型配置中心（界面配置 API Key）
- [ ] Skills：SqlExplain / SqlGenerate / FieldDescribe
- [ ] Copilot Agent（SQL Studio 接入）
- [ ] AI Monitor（调用链 + Token 统计）

### Phase 4：数据开发
- [ ] ETL（拖拽 + 执行）
- [ ] Workflow（DAG + 调度）
- [ ] 数仓建模
- [ ] 数据质量

### Phase 5：BI 与洞察
- [ ] 仪表盘（拖拽 + 大屏）
- [ ] Dashboard 生成 Skill
- [ ] 智能洞察

### Phase 6：知识库与 Agent
- [ ] 知识库摄入 Pipeline
- [ ] RAG 检索
- [ ] Knowledge Agent
- [ ] MCP 工具集成

### Phase 7：生产化
- [ ] K8s 部署完善
- [ ] 监控告警（Prometheus + Grafana）
- [ ] 性能优化
- [ ] 安全加固

---

## 十一、关键决策记录

| 决策 | 选择 | 理由 |
|---|---|---|
| 语言 | 纯 Java 21（不要 Python） | 统一技术栈，虚拟线程高并发 |
| Agent 框架 | AgentScope Java 2.0 | 阿里达摩院，多租户原生 + 工程化 |
| AI vs Domain | 解耦，AI 通过 API 调 Domain | AI 故障不影响业务 |
| AI 调用策略 | 四级分流（缓存/规则/小/大模型） | 成本可控 |
| 模型配置 | 数据库存，界面可配 | 不写死，租户自助 |
| 权限 | Sa-Token（不是 Spring Security） | 轻量，多租户支持好 |
| 前端 | Vue3 + TW + EP | TW 做布局，EP 做复杂组件 |
| 部署 | Docker Compose + K8s | 开发用 compose，生产用 k8s |

---

## 十二、风险与对策

| 风险 | 对策 |
|---|---|
| AgentScope 2.0 是 RC 版本 | 关键路径有兜底（失败降级到规则） |
| 大模型成本不可控 | AI Strategy 四级分流 + 租户配额 |
| 多租户数据泄露 | MyBatis Plus 拦截器 + 单元测试覆盖 + AI 层 RuntimeContext 隔离 |
| K8s 部署复杂 | 先 Docker Compose 跑通，K8s 后期补充 |
| 前端工作量大 | 优先核心模块，BI/大屏后做 |

---

**下一步**：按 Phase 1 执行，搭建项目骨架。
