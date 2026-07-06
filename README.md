# AI-Native Data Hub

> AI First（而非 AI Only）的数据中台 · Java 21 + AgentScope 2.0 + Vue3

## 项目简介

**AI-Native Data Hub** 是一个以 AI 为增强（而非替代）的数据中台。Domain Service 永远可以脱离 AI 运行；AI 通过"AI Mode"开关按需触发，并通过 AI Strategy 调度层（缓存 / 规则 / 小模型 / 大模型 四级分流）控制成本。

详细设计见 [PLAN.md](./PLAN.md)。

## 核心特性

- **AI First 而非 AI Only**：80% 的页面是普通 CRUD + 业务逻辑，AI 仅在高价值场景按需触发
- **Domain 与 AI 解耦**：AI 层只通过 API 调用 Domain Service，AI 故障不影响业务
- **AI Strategy 调度层**：缓存 / 规则模板 / 小模型 / 大模型 四级分流 + 降级 + 成本计量
- **大模型 API 界面可配置**：租户在设置界面自助配置 Provider / API Key / Base URL / Model
- **多租户原生隔离**：MyBatis Plus 拦截器 + AgentScope RuntimeContext 双层隔离
- **Java 21 虚拟线程**：高并发 IO 场景吞吐量大幅提升
- **AgentScope 2.0**：阿里达摩院 Multi-Agent 框架，原生多租户 + 工程化

## 技术栈

| 层 | 选型 |
|---|---|
| 后端 | Java 21 + Spring Boot 3.3 + MyBatis Plus + Sa-Token |
| AI | Java + AgentScope 2.0 + Spring Boot 3.3 |
| 前端 | Vue 3 + TypeScript + TailwindCSS + Element Plus + Vite |
| 存储 | PostgreSQL / ClickHouse / Redis / Milvus / MinIO / Elasticsearch / Kafka |

## 模块

| 模块 | 说明 | AI 比例 |
|---|---|---|
| 数据源管理 | CRUD / 连接测试 / 元数据扫描 | 10% |
| ETL | 拖拽 / Extract-Transform-Load | 40% |
| Workflow | DAG / 调度 | 30% |
| SQL Studio | 编辑 / 执行 / 历史 | 60% |
| 元数据 | 浏览 / 血缘 / 影响分析 | 20% |
| 数仓建模 | ODS/DWD/DWS/ADS | 15% |
| 仪表盘 | 拖拽 / 大屏 | 50% |
| 数据质量 | 规则 / 报告 | 30% |
| AI 配置中心 | 模型 / Prompt / MCP / Skills | 100% |
| Agent 中心 | Agent CRUD / 会话监控 | 100% |
| 知识库 | RAG / 问答 | 100% |
| AI Monitor | 调用链 / Token / 成本 | 100% |

## 快速开始

### 环境要求
- JDK 21
- Node.js 20+
- Maven 3.9+
- Docker + Docker Compose

### 一键启动（开发环境）

```bash
# 1. 启动所有中间件
cd deploy/docker
docker compose up -d postgres redis kafka elasticsearch milvus minio clickhouse

# 2. 初始化数据库
psql -h <POSTGRES_HOST> -U <POSTGRES_USER> -d <POSTGRES_DB> -f deploy/sql/init.sql

# 3. 启动后端
cd backend
mvn spring-boot:run

# 4. 启动 AI 服务
cd ai-service
mvn spring-boot:run

# 5. 启动前端
cd frontend
npm install
npm run dev
```

访问前端地址（默认 http://localhost:5173）

## 项目结构

```
AI-Native_Data-Hub/
├── backend/       # Domain Service (Spring Boot 3 + Java 21)
├── ai-service/    # AI Layer (Spring Boot 3 + AgentScope)
├── app/           # 主应用（聚合 backend + ai-service 启动）
├── frontend/      # Vue3 + TS + Tailwind + Element Plus
├── deploy/        # Docker Compose + K8s + SQL 初始化脚本
│   ├── docker/    # Docker Compose 中间件编排
│   ├── k8s/       # Kubernetes 部署清单
│   └── sql/       # 数据库初始化脚本
├── docs/          # 文档
├── PLAN.md        # 总计划文档
└── README.md      # 本文档
```

## 文档

- [总计划文档](./PLAN.md)
- 架构详解（待补充）
- AI Strategy 设计（待补充）
- 模块设计（待补充）

## License

MIT
