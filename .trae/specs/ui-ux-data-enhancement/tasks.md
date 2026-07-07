# AI-Native Data Hub UI/UX 与数据增强 - The Implementation Plan

## 优先级说明
- P0: 数据扩充（演示基础，最高优先级）
- P1: AI 悬浮球（核心交互升级）
- P1: 登录页视觉优化（第一印象）
- P2: 工作台 ER 图（锦上添花）

---

## [x] 任务 0: 项目结构与现状确认
- **Priority**: high
- **Depends On**: None
- **Description**:
  - 确认前后端服务状态、数据库表结构、现有数据量
  - 确认 MainLayout、登录页、工作台、知识库问答页的现有代码结构
  - 输出：现状分析报告（已完成探索阶段）
- **Acceptance Criteria Addressed**: (前置任务)
- **Test Requirements**:
  - `programmatic` TR-0.1: 数据库 51 张表均可正常查询
  - `programmatic` TR-0.2: 前端路由 20+ 页面均可正常访问
- **Notes**: 已完成

---

## [x] 任务 1: 全业务模块演示数据扩充（SQL 脚本）
- **Priority**: high (P0)
- **Depends On**: Task 0
- **Description**:
  - 编写统一的演示数据初始化 SQL 脚本，按模块分组
  - 数据源：30+ 条，覆盖关系型(MySQL/PostgreSQL/Oracle/SQLServer)、NoSQL(MongoDB/Redis/Elasticsearch)、大数据(Hive/HBase/Kafka)、文件(CSV/JSON/Excel)、API(REST/GraphQL) 五大分类
  - 元数据：15+ 库、80+ 表、300+ 字段，分业务域（用户/商品/订单/支付/日志/运营）
  - 数据质量：40+ 规则（完整性/唯一性/准确性/一致性/及时性/有效性各维度），100+ 任务日志，20+ 质量报告
  - ETL：25+ 管线（ODS→DWD→DWS→ADS 分层流），50+ 执行任务
  - 调度：20+ Job，100+ 执行日志，覆盖不同状态（成功/失败/运行中/超时）
  - 资产目录：15+ 分类（二级树形），80+ 资产，20+ 标签，每个分类都有资产
  - BI：10+ 仪表盘，30+ 图表（折线/柱状/饼图/指标卡/表格）
  - 数仓建模：6+ 数仓分层，15+ 模型，40+ 表定义
  - 工作流：10+ 流程定义，30+ 流程实例
  - SQL 历史：50+ 执行记录
  - 所有数据 tenant_id = 1，create_time 在最近 30 天内均匀分布
- **Acceptance Criteria Addressed**: AC-6, AC-7, AC-8, AC-9, AC-10
- **Test Requirements**:
  - `programmatic` TR-1.1: data_source ≥ 30 条，至少 5 种 sourceType
  - `programmatic` TR-1.2: meta_database ≥ 15，meta_table ≥ 80，meta_column ≥ 300
  - `programmatic` TR-1.3: quality_rule ≥ 40，quality_task_log ≥ 100
  - `programmatic` TR-1.4: etl_pipeline ≥ 25，etl_task ≥ 50
  - `programmatic` TR-1.5: scheduler_job ≥ 20，scheduler_log ≥ 100
  - `programmatic` TR-1.6: catalog_category ≥ 15（含二级），catalog_asset ≥ 80，catalog_tag ≥ 20
  - `programmatic` TR-1.7: bi_dashboard ≥ 10，bi_chart ≥ 30
  - `programmatic` TR-1.8: wh_model ≥ 15，wh_table ≥ 40
  - `programmatic` TR-1.9: wf_definition ≥ 10，sql_history ≥ 50
  - `human-judgement` TR-1.10: 数据命名有业务语义，不是无意义的 test1/test2
- **Notes**: 使用 INSERT INTO ... SELECT 批量生成，保证数据间的关联一致性；执行前先备份现有数据

---

## [x] 任务 2: AI 问答悬浮对话框组件
- **Priority**: high (P1)
- **Depends On**: Task 0
- **Description**:
  - 创建 FloatingChat.vue 全局组件
  - 组件功能：悬浮小球（右下角固定定位）、点击展开对话面板、可最小化、可拖拽
  - 对话面板内容：头部（标题 + 知识库选择 + 最小化按钮）、消息列表区、输入框 + 发送按钮
  - 复用现有 askKnowledge API，消息格式与 Knowledge.vue 保持一致
  - AI 模式关闭时小球置灰，点击提示"请先开启 AI 模式"
  - 使用 Pinia store 管理对话状态，保证路由切换时对话历史不丢失
  - 在 MainLayout 中引入该组件（仅登录后显示）
- **Acceptance Criteria Addressed**: AC-2, AC-3, AC-4
- **Test Requirements**:
  - `programmatic` TR-2.1: 登录后所有主布局页面右下角均可见悬浮球
  - `programmatic` TR-2.2: 点击小球展开面板，再次点击收起按钮或外部区域可收起
  - `programmatic` TR-2.3: 选择知识库后发送问题，能收到回答响应
  - `programmatic` TR-2.4: 切换路由页面后，对话历史保留
  - `programmatic` TR-2.5: AI 模式开关关闭时，悬浮球为灰色禁用态
  - `human-judgement` TR-2.6: 悬浮球和面板视觉风格与整体 UI 协调
- **Notes**: 对话面板尺寸建议 380×560px，小球 56×56px

---

## [x] 任务 3: 登录/注册页视觉优化（SVG 动画）
- **Priority**: high (P1)
- **Depends On**: Task 0
- **Description**:
  - 重写 Login.vue 左侧品牌区布局
  - 移除 "AI-Native Data Hub"、"AI 原生数据中台 · AI First, Not AI Everywhere" 等长文本
  - 保留小型 DH logo + "Data Hub" 短品牌名（顶部）
  - 主体区域用 1 组主 SVG 动画 + 4 个小特性图标替代文字
  - 主 SVG 动画：抽象的数据节点网络图，节点呼吸发光、连线流动效果（纯 CSS/SVG 动画，不引库）
  - 4 个特性图标：AI 策略路由、多数据源管理、元数据治理、多租户隔离，每个配 1 个图标 + 4字标签，2×2 网格
  - 注册页 Register.vue 同步应用相同视觉风格
  - 保持响应式，移动端仍可用
- **Acceptance Criteria Addressed**: AC-5
- **Test Requirements**:
  - `programmatic` TR-3.1: 登录页左侧文字减少 80% 以上（仅保留品牌名 + 4 个短标签）
  - `programmatic` TR-3.2: SVG 动画使用纯 CSS animation，无 JS 动画库依赖
  - `human-judgement` TR-3.3: 整体视觉有科技感，动画流畅不卡顿
  - `human-judgement` TR-3.4: 注册页与登录页视觉风格一致
  - `programmatic` TR-3.5: 登录/注册表单功能不受影响，仍可正常提交
- **Notes**: 主色调用现有深蓝主题 #0f172a / #172554，动画强调色用 #0284c7

---

## [x] 任务 4: 工作台 ER 图表展示
- **Priority**: medium (P2)
- **Depends On**: Task 0, Task 1（数据支撑）
- **Description**:
  - 在 Dashboard.vue 现有内容下方新增"数据资产全景"区域（el-row 布局）
  - 图表 1：核心业务域 ER 图（用户/商品/订单/支付 四大实体关系，6-8 个表节点）
  - 图表 2：数仓分层流向图（ODS → DWD → DWS → ADS 四层，每层 3-4 个代表表）
  - 图表 3：数据血缘关系图（3 个源表 → 2 个中间表 → 1 个结果表的流向链路）
  - 每个图表为独立 card，带标题 + 简短说明 + SVG 图形
  - SVG 节点 hover 高亮，点击可跳转到对应元数据页（可选优化）
  - 使用纯 SVG + CSS 实现，不引重型图库
- **Acceptance Criteria Addressed**: AC-1
- **Test Requirements**:
  - `programmatic` TR-4.1: 工作台页面包含至少 3 个 ER 图卡片
  - `programmatic` TR-4.2: 每个卡片有标题、图形、说明三部分
  - `human-judgement` TR-4.3: ER 图节点布局清晰，连线关系明确
  - `human-judgement` TR-4.4: 整体视觉与工作台现有统计卡片风格统一
- **Notes**: 优先保证视觉效果，交互点击跳转可作为可选项

---

## [x] 任务 5: 集成测试与联调
- **Priority**: high
- **Depends On**: Task 1, Task 2, Task 3, Task 4
- **Description**:
  - 完整走通各页面，验证数据展示正常
  - 验证悬浮球在各页面均可正常使用、对话不丢失
  - 验证登录/注册流程正常
  - 验证工作台所有卡片渲染正常
  - 性能检查：首屏加载、动画流畅度
- **Acceptance Criteria Addressed**: 全部 AC
- **Test Requirements**:
  - `programmatic` TR-5.1: 所有主要页面无控制台报错
  - `programmatic` TR-5.2: 数据库各表数据量达标
  - `human-judgement` TR-5.3: 整体体验流畅，无明显卡顿或视觉 bug
- **Notes**: 最后一轮端到端验证
