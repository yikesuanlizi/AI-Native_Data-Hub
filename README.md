# AI-Native Data Hub

> AI First, Not AI Everywhere —— AI 原生数据中台

## 项目简介

**AI-Native Data Hub** 是一个以 AI 为增强（而非替代）的数据中台。
Domain Service 永远可以脱离 AI 独立运行；AI 通过 "AI Mode" 开关按需触发，并通过 AI Strategy 调度层（缓存 / 规则 / 小模型 / 大模型 四级分流）控制成本与稳定性。

详细设计见 [PLAN.md](./PLAN.md)。

## 核心特性

- **AI First，Not AI Everywhere**：80% 的功能是纯业务实现，AI 仅在高价值场景按需触发
- **Domain 与 AI 解耦**：AI 层通过内部 API 调用 Domain Service，AI 故障不影响主业务
- **AI Strategy 四级分流**：CACHE → RULE → SMALL_MODEL → MODEL，逐级降级 + 成本计量
- **多租户原生隔离**：MyBatis Plus 拦截器 + AgentScope RuntimeContext 双层隔离
- **大模型自助配置**：租户在界面上自助配置 Provider / API Key / Base URL / Model
- **Java 21 虚拟线程**：高并发 IO 场景吞吐量大幅提升
- **MCP 协议互通**：内置 MCP Server + Client，工具能力可插拔扩展

## 技术栈

| 层级 | 选型 |
|---|---|
| 前端 | Vue 3 + TypeScript + Element Plus + TailwindCSS + Vite |
| 后端 | Java 21 + Spring Boot 3.3 + MyBatis Plus 3.5 + Sa-Token 1.38 |
| AI 层 | AgentScope 1.0 + RAG 向量检索 + Multi-Agent 编排 + MCP |
| 存储 | PostgreSQL / Redis / Elasticsearch / Milvus / MinIO / Kafka / ClickHouse |
| 部署 | Docker Compose / Kubernetes / Prometheus + Grafana |

## 功能模块

前端共 22 个页面，分 6 个导航分组：

| 分组 | 模块 | 说明 | AI 占比 |
|---|---|---|---|
| 工作台 | 工作台 | 数据概览 / 快速入口 / AI Copilot | 30% |
| **数据开发** | 数据源管理 | CRUD / 连接测试 / 元数据扫描 | 10% |
| | SQL Studio | SQL 编辑 / 执行 / 历史 / AI 优化 | 60% |
| | 元数据管理 | 表 / 字段 / 血缘 / 影响分析 | 20% |
| | ETL 工程 | Pipeline 编排 / 节点配置 / 任务执行 | 40% |
| | 工作流编排 | DAG 设计 / 调度 / 实例监控 | 30% |
| | 数仓建模 | ODS / DWD / DWS / ADS 分层建模 | 15% |
| | 数据目录 | 资产检索 / 分类 / 标签 / 打标 | 20% |
| **数据治理** | 数据质量 | 规则配置 / 任务调度 / 质量报告 | 30% |
| | 调度中心 | Quartz 任务 / 执行日志 / 暂停恢复 | 10% |
| | 日志中心 | ES 全文检索 / Excel 导出 / 审计查询 | 10% |
| **数据应用** | 仪表盘 | 拖拽式 BI / 图表配置 / 大屏 | 50% |
| | 智能洞察 | 自然语言问数 / AI 分析报告 | 100% |
| **AI 中心** | AI 配置中心 | 模型 / Prompt / Skills / MCP | 100% |
| | AI 监控 | 调用链 / Token 统计 / 成本分析 | 100% |
| | 知识库问答 | RAG 检索增强 / 对话式问答 | 100% |
| | 多 Agent 编排 | Planner / Copilot / Workflow / Knowledge | 100% |
| **系统管理** | 租户管理 | 多租户生命周期 | 0% |
| | 用户管理 | 用户 / 状态 / 重置密码 | 0% |
| | 角色权限 | 角色 / 权限树 / 分配 | 0% |

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.9+
- Node.js 20+
- Docker + Docker Compose

### 启动步骤

```bash
# 1. 启动中间件
cd deploy/docker
docker compose up -d postgres redis kafka elasticsearch milvus minio clickhouse

# 2. 初始化数据库（PostgreSQL）
psql -h <PG_HOST> -U <PG_USER> -d <PG_DB> -f ../sql/init.sql

# 3. 编译后端
cd ../..
mvn clean package -DskipTests

# 4. 启动应用（app 模块聚合了 backend + ai-service）
java -jar app/target/data-hub-app.jar

# 5. 启动前端
cd frontend
npm install
npm run dev
```

访问前端：http://localhost:5173  
访问后端 Swagger：http://localhost:8080/swagger-ui.html

> 默认账号/密码：admin / admin123（请在生产环境修改）

## 项目结构

```
AI-Native_Data-Hub/
├── backend/          # Domain Service 层（业务能力 + 数据持久化）
│   ├── src/main/java/com/dataphub/
│   │   ├── common/   # 通用组件（异常/拦截器/工具/配置）
│   │   ├── system/   # 系统管理（租户/用户/角色/权限/模型配置）
│   │   ├── datasource/  # 数据源管理
│   │   ├── metadata/    # 元数据管理
│   │   ├── sqlstudio/   # SQL Studio
│   │   ├── etl/         # ETL 工程
│   │   ├── workflow/    # 工作流编排
│   │   ├── warehouse/   # 数仓建模
│   │   ├── catalog/     # 数据目录
│   │   ├── quality/     # 数据质量
│   │   ├── scheduler/   # 调度中心
│   │   ├── log/         # 日志中心
│   │   ├── bi/          # BI 仪表盘
│   │   └── ai/          # AI 配置接入层
│   └── pom.xml
├── ai-service/       # AI 能力层（AgentScope + RAG + Multi-Agent + MCP）
│   └── src/main/java/com/dataphub/ai/
│       ├── agent/      # Agent 定义与编排
│       ├── rag/        # RAG 检索与向量存储
│       ├── mcp/        # MCP Server / Client
│       ├── skill/      # Skills 技能实现
│       ├── strategy/   # AI Strategy 调度层
│       ├── controller/ # AI 相关 Controller
│       └── config/     # AI 配置
├── app/              # 启动模块（聚合 backend + ai-service，单体部署）
│   ├── src/main/resources/application.yml
│   └── pom.xml
├── frontend/         # Vue 3 前端（22 个页面 / 6 个分组导航）
│   ├── src/
│   │   ├── views/     # 页面组件
│   │   ├── layouts/   # 布局
│   │   ├── router/    # 路由
│   │   ├── stores/    # Pinia 状态
│   │   └── api/       # API 封装
│   └── package.json
├── deploy/
│   ├── docker/        # Docker Compose 编排
│   ├── k8s/           # Kubernetes 部署清单
│   └── sql/           # 数据库初始化脚本
├── docs/             # 文档（待补充）
├── PLAN.md           # 项目总计划
└── README.md         # 本文档
```

## AI Strategy 四级分流

```
用户请求
    │
    ▼
┌─────────────┐  命中？  ┌─────────────┐
│  L1 CACHE   │────────▶│ 直接返回     │
│ (Redis 缓存) │  未命中  └─────────────┘
└─────────────┘
    │
    ▼
┌─────────────┐  命中？  ┌─────────────┐
│  L2 RULE    │────────▶│ 模板拼接返回 │
│ (规则模板)   │  未命中  └─────────────┘
└─────────────┘
    │
    ▼
┌─────────────┐  命中？  ┌─────────────┐
│L3 SMALL_MODEL│───────▶│ 小模型返回   │
│ (轻量模型)   │  未命中  └─────────────┘
└─────────────┘
    │
    ▼
┌─────────────┐         ┌─────────────┐
│  L4 MODEL   │────────▶│ 大模型返回   │
│ (主力大模型) │         └─────────────┘
└─────────────┘
    │
    ▼
┌─────────────┐
│ RULE FALLBACK│  大模型不可用时降级
└─────────────┘
```

- **L1 CACHE**：相同 query 缓存结果，TTL 可配置
- **L2 RULE**：基于正则 / 关键词匹配的规则模板，零成本
- **L3 SMALL_MODEL**：轻量小模型处理简单任务（分类、提取、纠错）
- **L4 MODEL**：主力大模型处理复杂任务
- **RULE_FALLBACK**：大模型不可用时降级到规则模板，保证可用性

## 部署

### Docker Compose（开发环境）
```bash
cd deploy/docker
docker compose up -d
```

### Kubernetes（生产环境）
```bash
cd deploy/k8s
kubectl apply -f namespace.yaml
kubectl apply -f configmap.yaml
kubectl apply -f secret.yaml       # 先修改为你自己的密码/密钥
kubectl apply -f postgres-statefulset.yaml
kubectl apply -f redis-statefulset.yaml
kubectl apply -f backend-deployment.yaml
kubectl apply -f ai-service-deployment.yaml
kubectl apply -f frontend-deployment.yaml
kubectl apply -f monitoring.yaml
kubectl apply -f ingress.yaml
```

详见 [deploy/k8s/README.md](./deploy/k8s/README.md)。

## 文档

- [总计划文档](./PLAN.md)
- 架构详解（待补充）
- AI Strategy 设计（待补充）
- 模块设计（待补充）

## License

MIT
