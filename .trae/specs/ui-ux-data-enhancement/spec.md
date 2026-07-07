# AI-Native Data Hub UI/UX 与数据增强 - Product Requirement Document

## Overview
- **Summary**: 对 AI-Native Data Hub 数据中台进行四大模块升级：工作台 ER 图表展示、AI 问答悬浮球化、登录/注册页视觉优化、全业务模块演示数据扩充。目标是提升产品的专业感、交互效率和演示丰富度。
- **Purpose**: 解决当前产品演示时数据单薄、交互方式单一、视觉冲击力不足的问题，让产品在演示场景下更具说服力和专业感。
- **Target Users**: 产品演示人员、潜在客户、内部培训人员

## Goals
- 工作台增加多种 ER 关系图可视化，直观展示数据资产脉络
- AI 问答从独立页面改造为右下角悬浮对话框，支持全页面随时调用
- 登录/注册页左侧用 SVG 动画替代冗余文字，提升视觉品质
- 所有业务模块演示数据达到数十条量级，分类/标签维度数据上百条

## Non-Goals (Out of Scope)
- 不引入真实的 AI 模型调用，悬浮球仅使用现有知识库问答接口
- 不重构后端整体架构，仅在现有表结构基础上扩充数据
- 不开发 ER 图的在线编辑功能，仅为展示只读图表
- 不做国际化/多语言支持
- brand-guidelines 仅作视觉参考，不强制套用 Anthropic 品牌色

## Background & Context
- 当前工作台仅有统计数字卡片和快速入口，缺乏数据资产可视化
- AI 问答藏在"AI中心→知识库问答"二级菜单下，用户切换页面时无法随时使用
- 登录页左侧品牌区文字过多（DH logo、标题、副标题、4个特性文字），视觉上较空且文字啰嗦，缺乏设计感
- 各业务表现有数据量不足（5-20条居多），部分表（catalog_tag、etl_task、sql_history、wf_definition、wh_model、wh_table）数据为0
- 项目技术栈：Vue 3 + Element Plus + Vite（前端）、Spring Boot + MyBatis-Plus + PostgreSQL（后端）

## Functional Requirements

### FR-1: 工作台 ER 图表展示
- 在工作台页面下方新增"数据资产全景"区域，展示 3-4 组 ER 图
- 图表类型包括：核心业务域关系图、数仓分层关系图、数据血缘流向图、主题域分类图
- 图表支持缩放查看、点击节点跳转到对应元数据详情
- 每个图表有独立卡片容器，带标题和简短说明

### FR-2: AI 问答悬浮对话框
- 在 MainLayout 右下角添加固定悬浮的 AI 对话小球
- 点击小球展开对话面板（可拖拽、可最小化）
- 对话功能复用现有知识库问答能力（askKnowledge 接口）
- 支持选择知识库、发送问题、展示回答与引用来源
- 对话历史在当前会话内保持，刷新清空
- AI 模式开关关闭时，悬浮球显示为灰色禁用状态，点击提示"请先开启 AI 模式"
- 在登录页等非主布局页面不显示悬浮球

### FR-3: 登录/注册页视觉优化
- 移除左侧冗余的标题文字（"AI-Native Data Hub"、"AI 原生数据中台"等长文本）
- 用 1-2 组 SVG 动画图形替代文字描述（数据流动、节点关联等抽象概念）
- 保留小型 logo + 短品牌名，大幅减少文字占比
- 特性展示从 4 个文字项改为 4 个小图标 + 极简标签的网格布局
- 注册页同步应用相同视觉风格

### FR-4: 全业务模块演示数据扩充
- 数据源（data_source）：8 → 30+，覆盖关系型、NoSQL、大数据、文件、API 五大分类
- 元数据（meta_database/table/column）：库5→15+，表18→80+，字段23→300+
- 数据质量（quality_rule/task/log/report）：规则8→40+，任务日志8→100+，报告5→20+
- ETL（etl_pipeline/task）：管线6→25+，任务0→50+
- 调度（scheduler_job/log）：Job 5→20+，日志10→100+
- 资产目录（catalog_category/asset/tag）：分类5→15+（含二级），资产10→80+，标签0→20+
- BI（bi_dashboard/chart）：仪表盘4→10+，图表8→30+
- 数仓建模（wh_model/table/layer）：全部0→模型15+，表40+，层6+
- 工作流（wf_definition/instance）：0→定义10+，实例30+
- SQL 历史（sql_history）：0→50+

## Non-Functional Requirements
- **NFR-1**: 悬浮球对话面板首次加载时间 < 300ms，不阻塞页面主内容渲染
- **NFR-2**: ER 图使用纯 SVG/Vue 组件实现，不引入额外重型图表库（如 G6/D3 可按需轻量引入）
- **NFR-3**: 登录页 SVG 动画使用 CSS 动画，帧率 ≥ 30fps
- **NFR-4**: 所有新增数据均为演示数据，使用清晰的命名规则和合理的业务语义
- **NFR-5**: 数据扩充通过 SQL 脚本执行，不修改现有业务代码逻辑

## Constraints
- **Technical**: Vue 3 + Element Plus 前端框架、Spring Boot + MyBatis-Plus + PostgreSQL 后端、不新增数据库表
- **Business**: 保持现有功能逻辑不变，仅做视觉和数据层面增强；AI 问答继续使用现有接口
- **Dependencies**: 现有知识库问答 API（/api/agent/knowledge/ask）

## Assumptions
- 现有知识库问答接口（askKnowledge）可以正常返回模拟/真实回答
- ER 图使用纯前端 SVG 绘制即可满足演示需求，无需后端动态计算
- 演示数据均为租户 1 下的测试数据
- 用户已在浏览器登录，悬浮球继承登录态

## Acceptance Criteria

### AC-1: 工作台 ER 图展示
- **Given**: 用户登录后进入工作台
- **When**: 向下滚动页面
- **Then**: 能看到至少 3 组 ER 关系图卡片，每组有标题、图形、说明文字
- **Verification**: `human-judgment`
- **Notes**: 图表需有清晰的节点、连线，布局美观

### AC-2: AI 悬浮球可见性
- **Given**: 用户已登录且处于主布局内任一页面
- **When**: 查看页面右下角
- **Then**: 可见 AI 对话悬浮小球，AI 模式开启时彩色，关闭时灰色
- **Verification**: `human-judgment`

### AC-3: 悬浮球展开对话
- **Given**: AI 模式已开启
- **When**: 用户点击悬浮小球
- **Then**: 弹出对话面板，包含知识库选择、消息列表、输入框，功能与知识库问答页一致
- **Verification**: `human-judgment`

### AC-4: 悬浮球最小化与切换页面
- **Given**: 对话面板已展开并发送过消息
- **When**: 用户点击最小化按钮，然后切换到其他页面
- **Then**: 面板收起为小球；切换页面后小球仍在，展开后对话历史保留
- **Verification**: `programmatic`

### AC-5: 登录页视觉优化
- **Given**: 用户访问登录页
- **When**: 查看左侧品牌区
- **Then**: 以 SVG 动画图形为主，文字极少（仅有短品牌名），无啰嗦描述
- **Verification**: `human-judgment`
- **Notes**: 注册页同步优化

### AC-6: 数据源数据量达标
- **Given**: 数据库初始化完成
- **When**: 查询 data_source 表记录数
- **Then**: 记录数 ≥ 30，且覆盖 5 个以上分类（关系型、NoSQL、大数据、文件、API）
- **Verification**: `programmatic`

### AC-7: 元数据数据量达标
- **Given**: 数据库初始化完成
- **When**: 查询 meta_table 和 meta_column 表记录数
- **Then**: meta_table ≥ 80，meta_column ≥ 300，每个表至少有 3 个字段
- **Verification**: `programmatic`

### AC-8: 数据质量数据量达标
- **Given**: 数据库初始化完成
- **When**: 查询 quality_rule 和 quality_task_log 表记录数
- **Then**: quality_rule ≥ 40，quality_task_log ≥ 100，覆盖所有规则类型
- **Verification**: `programmatic`

### AC-9: 资产目录数据量达标
- **Given**: 数据库初始化完成
- **When**: 查询 catalog_asset 和 catalog_category 表记录数
- **Then**: catalog_asset ≥ 80，catalog_category ≥ 15（含二级分类），每个分类下都有资产
- **Verification**: `programmatic`

### AC-10: 其他模块数据量达标
- **Given**: 数据库初始化完成
- **When**: 查询 etl_pipeline、scheduler_job、bi_dashboard、wh_model、wf_definition、sql_history 表
- **Then**: 各表记录数分别 ≥ 25、20、10、15、10、50
- **Verification**: `programmatic`

## Open Questions
- [ ] ER 图是否需要支持点击节点跳转到对应元数据详情页？（建议支持，提升交互感）
- [ ] 悬浮球对话面板是否需要支持发送当前页上下文给 AI？（演示期可先不加）
- [ ] SVG 动画复杂度：简约粒子风格 vs 写实数据流动风格？（建议简约科技风）
