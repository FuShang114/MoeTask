# MoeTask

_A Live2D‑powered personal agent for task orchestration and task‑centric knowledge management._

> 中文名：**MoeTask 萌系任务管家**  
> 特点：Live2D 虚拟人 · Agent 智能编排 · 围绕任务的知识管理

---

## 1. What is MoeTask?

MoeTask is a personal productivity and knowledge OS built around **tasks**, not just chat.  
It combines a **Live2D virtual character**, **agent‑based task orchestration**, and **task‑centric knowledge management** into a single, cohesive experience.

You plan your goals and tasks as a graph, attach articles and knowledge chunks to them, and let the MoeTask agent help you adjust plans, recall what you’ve learned, and gently nudge you forward.

---

## 2. 核心定位 · Core Positioning

- **Live2D 虚拟人（Moe Assistant）**
  - 作为前台人格化入口，不是简单的“聊天窗口”。
  - 承接任务对话、进度提醒和轻量鼓励。

- **Agent‑Driven Task Orchestration · Agent 驱动的任务编排**
  - 以 _Goal → Task → Subtask_ 的拓扑图作为骨架。
  - 支持多父任务依赖关系、可视化拖拽、缩放与居中。
  - 未来由 Agent 根据你的习惯和历史自动调整编排策略。

- **Task‑Centric Knowledge · 围绕任务的知识管理**
  - 知识库目录严格按照 **目标 → 任务 → 文章** 的树形结构。
  - 每篇文章与任务关联，并被切分为 chunks，用于精准检索和问答。
  - 任务视图中可以看到相关知识，知识视图中也能反查任务。

- **Memory & Coaching · 记忆与陪伴式鼓励**
  - 记住你的任务历程、阅读轨迹和常见阻塞点。
  - 在合适的时机提示复盘、回顾相关文章，或给出鼓励话语。

---

## 3. Current Features（当前已实现）

### 3.1 Goal & Task Topology

- 可视化的任务拓扑：节点为任务，边为依赖关系（支持多父任务）。
- 平移 / 缩放 / 拖拽节点，局部刷新布局不会打断当前视角。
- 节点颜色与连线颜色区分完成状态：
  - 已完成路径为绿色，未完成为灰色，跨状态为黄色。
- 点击节点展开详情面板：
  - 标题、描述、截止时间、完成状态切换。
  - 关联文章列表（按时间排序，前端最多展示若干条）。

### 3.2 Knowledge Manager

- 左侧为 **目标 → 任务 → 文章** 的树状目录，支持任务折叠 / 展开及每个任务下的文章列表。
- 中间为文章编辑区域：
  - 标题采用 H1 风格，正文为 Markdown 风格的长文本编辑。
  - 自动保存：开始编辑时和之后每 5 秒触发一次，只要标题不为空即静默保存。
  - 切换任务 / 文章前会进行一次静默保存。
- 右侧为 Chunk 面板：
  - 通过右侧吸附的浮标展开 / 收起，不覆盖正文，而是“挤出”一列空间。
  - 展示某篇文章的 chunk 列表；未选中文章时显示提示文案。

### 3.3 Live2D & UX

- Live2D 模型固定在页面一侧，不遮挡输入框和主要交互区域。
- 对话与界面操作解耦，既可做任务管理，又能与虚拟人进行轻量互动。

---

## 4. Roadmap（规划中）

- **Agent 编排任务流**
  - 从自然语言目标自动生成任务拓扑。
  - 根据历史完成情况调整优先级与依赖关系。

- **知识问答 & Java 扩展接口**
  - 基于文章 chunk + 任务上下文做语义检索和问答。
  - 通过 Java 接口自定义编排策略、排序规则、领域知识等。

- **长期记忆与个性化**
  - 记录常见的目标类型、失败重试、学习时间段等模式。
  - 根据个人偏好调整 Agent 拆解粒度与虚拟人语气（更鸡血 / 更温和 / 更克制）。

---

## 5. Tech Stack（技术栈概览）

- **Frontend**
  - Vue 3 + Vue Router
  - SVG‑based DAG for goal & task topology
  - Live2D 集成（独立组件）

- **Backend**
  - Spring Boot + MyBatis / MyBatis‑Plus
  - RESTful APIs for tasks, goals, articles, chunks, uploads

---

## 6. Getting Started（占位）

> 当前仓库仍在快速迭代中，启动与部署脚本可能随时调整。  
> 建议参考 `frontend/` 与 `backend/` 目录下的说明，后续会在此处补充统一的启动文档。

```bash
# Frontend (Vue)
cd frontend
npm install
npm run dev

# Backend (Spring Boot)
cd backend
mvn -q -DskipTests spring-boot:run
```

---

> 如果你正在阅读这份 README，欢迎为 MoeTask 提出关于 Live2D 交互、任务编排体验或知识管理结构的建议 ——  
> 这是一个以“个人助手”为目标的长期项目，越真实的使用场景，越能帮助它成长。 


