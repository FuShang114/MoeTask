<template>
  <div class="topology-page">
    <header class="topology-header">
      <div>
        <h2 class="title">目标任务拓扑</h2>
        <p class="subtitle">
          目标 ID: {{ goalId }}
          <span v-if="centerTaskId"> · 聚焦任务 ID: {{ centerTaskId }}</span>
        </p>
      </div>
      <div class="header-actions">
        <button class="icon-btn" @click="reloadTopology" title="刷新拓扑">
          ⟳
        </button>
        <button class="back-btn" @click="$router.back()">
          ← 返回
        </button>
      </div>
    </header>

      <div class="topology-layout">
      <!-- 左侧未绑定任务列表 -->
      <aside
        ref="sidePanel"
        class="side-panel"
        :class="{ open: sidePanelOpen }"
        @dragover.prevent
        @drop="onSideDrop"
      >
        <div class="side-header" @click="sidePanelOpen = !sidePanelOpen">
          <span>未绑定任务</span>
          <div class="side-header-actions">
            <button
              type="button"
              class="icon-btn-small"
              title="新增未绑定任务"
              @click.stop="toggleAddTaskForm"
            >
              ＋
            </button>
            <i class="fa" :class="sidePanelOpen ? 'fa-chevron-left' : 'fa-chevron-right'"></i>
          </div>
        </div>
        <div v-if="sidePanelOpen" class="side-content">
          <div
            v-for="task in unassignedTasks"
            :key="task.id"
            class="palette-task"
            draggable="true"
            @dragstart="onPaletteDragStart(task, $event)"
          >
            <div class="palette-title">{{ truncateTitle(task.title, 12) }}</div>
            <div class="palette-id">ID: {{ task.id }}</div>
          </div>
          <div v-if="unassignedTasks.length === 0" class="side-empty">
            当前没有未绑定的任务
          </div>
        </div>
      </aside>

      <!-- 右侧拓扑区域，占据屏幕大部分空间 -->
      <div class="graph-wrapper" ref="graphWrapper" tabindex="0"
           @dragover.prevent
           @drop="onCanvasDrop">
        <svg
          :width="graphWidth"
          :height="graphHeight"
          class="graph-canvas"
          @click="onCanvasClick"
               @mousedown="onMouseDown"
               @contextmenu.prevent="onCanvasContextMenu"
        >
          <g
            :transform="`translate(${panX}, ${panY}) scale(${scale})`"
            :class="{ 'with-transition': enableTransition }"
          >
          <!-- 连线 -->
          <line
            v-for="edge in edges"
            :key="`e-${edge.from.id}-${edge.to.id}`"
            :x1="edge.from.x"
            :y1="edge.from.y"
            :x2="edge.to.x"
            :y2="edge.to.y"
            :stroke="edge.color"
            stroke-width="3"
            stroke-linecap="round"
          />

               <!-- 正在创建的临时连线 -->
               <line
                 v-if="tempLink"
                 :x1="tempLink.fromX"
                 :y1="tempLink.fromY"
                 :x2="tempLink.toX"
                 :y2="tempLink.toY"
                 stroke="#6366f1"
                 stroke-width="3"
                 stroke-dasharray="5 4"
                 stroke-linecap="round"
               />

          <!-- 节点 -->
          <g
            v-for="node in nodes"
            :key="node.id"
            :transform="`translate(${node.x}, ${node.y})`"
            class="graph-node"
            :ref="el => setNodeRef(node.id, el)"
            @dragover.prevent
            @drop="onNodeDrop(node)"
            @mousedown.stop="onNodeMouseDown(node, $event)"
            @mouseenter="hoveredNodeId = node.id"
            @mouseleave="hoveredNodeId = null"
            @click.stop="onNodeClick(node)"
                 @contextmenu.prevent.stop="onNodeRightClick(node, $event)"
          >
            <circle
              :r="nodeRadiusFor(node)"
              :fill="nodeFill(node)"
              :stroke="nodeStroke(node)"
              stroke-width="3"
            />
            <text
              class="node-text"
              text-anchor="middle"
              :y="-(nodeRadius + 10)"
            >
              {{ truncateTitle(node.title) }}
            </text>
            <text
              class="node-id"
              text-anchor="middle"
              dy="4"
            >
              {{ node.id }}
            </text>
          </g>
          <!-- 选中节点详情面板：单独绘制在所有节点之后，保证在最上层 -->
          <foreignObject
            v-if="selectedTask && selectedTaskNode"
            :x="selectedTaskNode.x - detailBoxWidth / 2"
            :y="selectedTaskNode.y + nodeRadius + 24"
            :width="detailBoxWidth"
            :height="detailBoxHeight"
            @mousedown.stop
            @click.stop
          >
            <div xmlns="http://www.w3.org/1999/xhtml" class="node-detail">
              <h3 class="node-detail-title">{{ selectedTask.title }}</h3>
              <div class="node-detail-meta">
                <div><strong>任务 ID:</strong> {{ selectedTask.id }}</div>
                <div>
                  <strong>最晚完成时间:</strong>
                  {{ selectedTask.deadline ? formatDate(selectedTask.deadline) : '未设置' }}
                </div>
              </div>
              <div class="status-toggle">
                <span>完成状态:</span>
                <button
                  type="button"
                  class="ios-switch"
                  :class="{ 'ios-switch-on': selectedTask.status === 'COMPLETED' }"
                  @click.stop="toggleStatus"
                >
                  <span class="ios-switch-handle"></span>
                </button>
                <span class="status-label">
                  {{ selectedTask.status === 'COMPLETED' ? '已完成' : '未完成' }}
                </span>
              </div>
              <p class="node-detail-meta">
                <strong>描述:</strong>
                <span>{{ selectedTask.description || '暂无描述' }}</span>
              </p>
              <div class="node-detail-actions">
                <button
                  type="button"
                  class="btn-secondary"
                  @click.stop="openEditTaskForm"
                >
                  编辑任务信息
                </button>
                <button
                  type="button"
                  class="btn-danger"
                  @click.stop="onDeleteTask"
                >
                  删除任务
                </button>
              </div>
              <div>
                <strong>相关文章 (最多 2 条):</strong>
                <ul class="article-list">
                  <li
                    v-for="article in selectedArticles"
                    :key="article.id"
                    class="article-item"
                  >
                    {{ truncateTitle(article.title, 16) }}
                  </li>
                  <li v-if="!selectedArticles.length" class="article-item">
                    暂无相关文章
                  </li>
                </ul>
              </div>
            </div>
          </foreignObject>
          </g>
        </svg>
      </div>
    </div>
      <!-- 新增未绑定任务弹窗 -->
      <div
        v-if="showAddForm"
        class="add-task-backdrop"
        @click="cancelAddTask"
      >
        <div
          class="add-task-modal"
          @click.stop
        >
          <div class="add-task-header">
            <h3>新增未绑定任务</h3>
            <button
              type="button"
              class="add-task-close"
              @click="cancelAddTask"
            >
              ✕
            </button>
          </div>
          <div class="add-task-body">
            <div class="add-task-row">
              <label>任务名称<span class="required">*</span></label>
              <input
                v-model="newTask.title"
                type="text"
                placeholder="例如：整理需求文档"
              />
            </div>
            <div class="add-task-row">
              <label>任务描述</label>
              <textarea
                v-model="newTask.description"
                rows="3"
                placeholder="可选：简单说明任务背景或期望结果"
              />
            </div>
            <div class="add-task-row">
              <label>最晚完成时间</label>
              <input
                v-model="newTask.deadline"
                type="datetime-local"
              />
            </div>
          </div>
          <div class="add-task-footer">
            <button
              type="button"
              class="btn-secondary"
              @click="cancelAddTask"
            >
              取消
            </button>
            <button
              type="button"
              class="btn-primary"
              @click="submitNewTask"
            >
              保存
            </button>
          </div>
        </div>
      </div>
      <!-- 编辑任务信息弹窗 -->
      <div
        v-if="showEditForm"
        class="add-task-backdrop"
        @click="cancelEditTask"
      >
        <div
          class="add-task-modal"
          @click.stop
        >
          <div class="add-task-header">
            <h3>编辑任务信息</h3>
            <button
              type="button"
              class="add-task-close"
              @click="cancelEditTask"
            >
              ✕
            </button>
          </div>
          <div class="add-task-body">
            <div class="add-task-row">
              <label>任务名称<span class="required">*</span></label>
              <input
                v-model="editTask.title"
                type="text"
                placeholder="请输入任务名称"
              />
            </div>
            <div class="add-task-row">
              <label>任务描述</label>
              <textarea
                v-model="editTask.description"
                rows="3"
                placeholder="可选：简单说明任务背景或期望结果"
              />
            </div>
            <div class="add-task-row">
              <label>最晚完成时间</label>
              <input
                v-model="editTask.deadline"
                type="datetime-local"
              />
            </div>
          </div>
          <div class="add-task-footer">
            <button
              type="button"
              class="btn-secondary"
              @click="cancelEditTask"
            >
              取消
            </button>
            <button
              type="button"
              class="btn-primary"
              @click="submitEditTask"
            >
              保存
            </button>
          </div>
        </div>
      </div>
    </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'GoalTopology',
  data() {
    return {
      goalId: null,
      centerTaskId: null,
      loading: false,
      tasks: [],
      unassignedTasks: [],
      nodes: [],
      edges: [],
      nodeRadius: 28,
      graphWidth: 1200,
      graphHeight: 480,
      nodeRefs: {},
      sidePanelOpen: true,
      dragTask: null,
      hoveredNodeId: null,
       detailBoxWidth: 280,
       detailBoxHeight: 280,
      selectedTask: null,
      selectedArticles: [],
      // 拓扑图平移缩放状态
      scale: 1,
      minScale: 0.4,
      maxScale: 2,
      panX: 0,
      panY: 0,
      isPanning: false,
      lastMouseX: 0,
      lastMouseY: 0,
      // 是否启用平移缩放过渡动画（拖动时关闭，点击居中时开启）
      enableTransition: true,
      // 拖拽来源：'palette' | 'graph' | null
      dragSource: null,
      // 手动定位的节点坐标（不参与自动排布），键为任务ID
      manualPositions: {},
      // 节点拖动状态（自定义拖拽）
      isNodeDragging: false,
      dragNodeId: null,
      nodeDragMoved: false,
      // 未绑定任务新增表单
      showAddForm: false,
      newTask: {
        title: '',
        description: '',
        deadline: ''
       },
       // 右键连线状态
       linkingFromNodeId: null,
       tempLink: null,
       // 编辑任务信息弹窗
       showEditForm: false,
       editTask: {
         title: '',
         description: '',
         deadline: ''
       }
    }
  },
  computed: {
    // 当前选中任务对应的节点坐标，用于在拓扑图上方绘制详情面板
    selectedTaskNode() {
      if (!this.selectedTask) return null
      return this.nodes.find(n => n.id === this.selectedTask.id) || null
    }
  },
  mounted() {
    this.goalId = Number(this.$route.params.goalId)
    this.centerTaskId = this.$route.query.taskId ? Number(this.$route.query.taskId) : null
    // 首次进入时自动居中视角
    this.loadData(true)

    // 绑定滚轮缩放事件（仅在焦点在拓扑区域且按住 Ctrl 时生效）
    const wrapper = this.$refs.graphWrapper
    if (wrapper) {
      wrapper.addEventListener('wheel', this.onWheel, { passive: false })
    }
  },
  methods: {
    async loadData(autoCenter = false) {
      this.loading = true
      try {
        const userStr = localStorage.getItem('user')
        if (!userStr) {
          this.loading = false
          return
        }
        const user = JSON.parse(userStr)
        const [goalResp, unassignedResp] = await Promise.all([
          axios.get(`/api/tasks/user/${user.id}/goal/${this.goalId}`),
          axios.get(`/api/tasks/user/${user.id}/unassigned`)
        ])
        this.tasks = goalResp.data || []
        // 未绑定任务按创建时间倒序排列
        const unassigned = unassignedResp.data || []
        this.unassignedTasks = unassigned
          .slice()
          .sort((a, b) => {
            const ta = a.createdAt ? new Date(a.createdAt).getTime() : 0
            const tb = b.createdAt ? new Date(b.createdAt).getTime() : 0
            return tb - ta
          })
        this.buildGraph()
      } catch (e) {
        console.error('加载拓扑数据失败:', e)
      } finally {
        this.loading = false
        if (autoCenter) {
          this.$nextTick(() => {
            this.centerView()
          })
        }
      }
    },
    reloadTopology() {
      // 重置手动布局信息，仅根据当前任务和依赖关系重新构建拓扑图，不改变滚动和缩放
      this.manualPositions = {}
      this.buildGraph()
    },
    buildGraph() {
      if (!this.tasks.length) {
        this.nodes = []
        this.edges = []
        return
      }

      const tasksById = {}
      this.tasks.forEach(t => {
        tasksById[t.id] = t
      })

      // 解析多父任务依赖：parentTaskIds 为逗号分隔的父任务ID字符串
      const parentsMap = {}
      this.tasks.forEach(t => {
        const raw = t.parentTaskIds
        if (!raw || raw.trim() === '') {
          parentsMap[t.id] = []
        } else {
          const ids = raw
            .split(',')
            .map(s => s.trim())
            .filter(Boolean)
            .map(s => Number(s))
            .filter(n => !Number.isNaN(n) && !!tasksById[n])
          parentsMap[t.id] = ids
        }
      })

      // 计算每个任务的层级 depth（DAG 情况下：depth = 1 + max(parent.depth)）
      const depthMap = {}
      const visiting = new Set()

      const computeDepth = (id) => {
        if (depthMap[id] != null) return depthMap[id]
        if (visiting.has(id)) {
          // 检测到环路时回退为 0，避免死循环
          return 0
        }
        visiting.add(id)
        const parents = parentsMap[id] || []
        if (!parents.length) {
          depthMap[id] = 0
        } else {
          let maxParentDepth = 0
          parents.forEach(pid => {
            if (tasksById[pid]) {
              const pd = computeDepth(pid)
              if (pd > maxParentDepth) {
                maxParentDepth = pd
              }
            }
          })
          depthMap[id] = maxParentDepth + 1
        }
        visiting.delete(id)
        return depthMap[id]
      }

      this.tasks.forEach(t => {
        computeDepth(t.id)
      })

      // 按 depth 分层，横向按层级展示，纵向在同一层内分布多个分支
      const depthGroups = {}
      this.tasks.forEach(t => {
        const d = depthMap[t.id] || 0
        if (!depthGroups[d]) {
          depthGroups[d] = []
        }
        depthGroups[d].push(t)
      })

      const baseX = 160
      const gapX = 220
      const gapY = 90

      const depths = Object.keys(depthGroups)
        .map(d => Number(d))
        .sort((a, b) => a - b)

      // 构建 children 映射，后续用于车道分配
      const childrenMap = {}
      this.tasks.forEach(t => {
        childrenMap[t.id] = []
      })
      this.tasks.forEach(t => {
        const parents = parentsMap[t.id] || []
        parents.forEach(pid => {
          if (!childrenMap[pid]) {
            childrenMap[pid] = []
          }
          if (!childrenMap[pid].includes(t.id)) {
            childrenMap[pid].push(t.id)
          }
        })
      })

      // 全局“车道”分配：同一条主路径尽量在一条车道上，减少交叉和歪斜
      const laneMap = {}
      const roots = this.tasks
        .filter(t => !(parentsMap[t.id] || []).length)
        .sort((a, b) => a.id - b.id)

      let nextLane = 0
      roots.forEach(r => {
        if (laneMap[r.id] == null) {
          laneMap[r.id] = nextLane++
        }
      })

      const tasksSorted = this.tasks
        .slice()
        .sort((a, b) => {
          const da = depthMap[a.id] || 0
          const db = depthMap[b.id] || 0
          if (da !== db) return da - db
          return a.id - b.id
        })

      // 1）优先根据父节点的车道来确定
      tasksSorted.forEach(t => {
        const id = t.id
        if (laneMap[id] != null) return
        const parents = parentsMap[id] || []
        const parentLanes = parents
          .map(pid => laneMap[pid])
          .filter(v => v != null)
        if (parentLanes.length) {
          const avg =
            parentLanes.reduce((sum, v) => sum + v, 0) / parentLanes.length
          laneMap[id] = Math.round(avg)
        }
      })

      // 2）再根据子节点的车道进行一次反向补充
      tasksSorted
        .slice()
        .reverse()
        .forEach(t => {
          const id = t.id
          if (laneMap[id] != null) return
          const children = childrenMap[id] || []
          const childLanes = children
            .map(cid => laneMap[cid])
            .filter(v => v != null)
          if (childLanes.length) {
            const avg =
              childLanes.reduce((sum, v) => sum + v, 0) / childLanes.length
            laneMap[id] = Math.round(avg)
          }
        })

      // 3）剩余的节点顺序分配新车道
      tasksSorted.forEach(t => {
        if (laneMap[t.id] == null) {
          laneMap[t.id] = nextLane++
        }
      })

      // 4）同一 depth 内如果有车道冲突，则在本层内微调，保证每层不重叠
      depths.forEach(depth => {
        const group = depthGroups[depth]
        if (!group || !group.length) return
        group.sort((a, b) => {
          const la = laneMap[a.id]
          const lb = laneMap[b.id]
          if (la !== lb) return la - lb
          return a.id - b.id
        })
        const used = new Set()
        group.forEach(t => {
          let lane = laneMap[t.id]
          while (used.has(lane)) {
            lane += 1
          }
          used.add(lane)
          laneMap[t.id] = lane
        })
      })

      // 计算整体车道范围，用于垂直居中主根节点
      const laneValues = Object.values(laneMap)
      const minLane = laneValues.reduce((m, v) => Math.min(m, v), Infinity)
      const maxLane = laneValues.reduce((m, v) => Math.max(m, v), -Infinity)

      // 选一个“主根节点”，用它的车道作为整体居中的参考
      let focusRootId = null
      if (roots.length) {
        focusRootId = roots[0].id
      } else if (depths.length) {
        const firstDepth = depths[0]
        const group0 = depthGroups[firstDepth]
        if (group0 && group0.length) {
          focusRootId = group0[0].id
        }
      }
      const rootLane =
        focusRootId != null && laneMap[focusRootId] != null
          ? laneMap[focusRootId]
          : Math.round((minLane + maxLane) / 2)

      const topSpan = Math.max(0, rootLane - minLane)
      const bottomSpan = Math.max(0, maxLane - rootLane)
      const laneSpan = Math.max(topSpan, bottomSpan)

      const minHeight = 360
      const marginY = 60
      const requiredHeight = marginY * 2 + gapY * (laneSpan * 2 || 0)
      this.graphHeight = Math.max(minHeight, requiredHeight)
      const centerY = this.graphHeight / 2

      // 按 depth 做列，按车道做行，形成规整网格
      const nodes = []
      depths.forEach(depth => {
        const group = depthGroups[depth]
        if (!group || !group.length) return
        const columnX = baseX + depth * gapX

        group.forEach(t => {
          const manual = this.manualPositions[t.id]
          let x
          let y
          if (manual) {
            x = manual.x
            y = manual.y
          } else {
            const lane = laneMap[t.id] || 0
            const deltaLane = lane - rootLane
            x = columnX
            y = centerY + deltaLane * gapY
          }
          nodes.push({
            id: t.id,
            title: t.title,
            status: t.status,
            x,
            y
          })
        })
      })

      this.nodes = nodes

      const nodeMap = {}
      this.nodes.forEach(n => {
        nodeMap[n.id] = n
      })

      this.edges = []
      this.nodes.forEach(n => {
        const parentIds = parentsMap[n.id] || []
        parentIds.forEach(pid => {
          const from = nodeMap[pid]
          if (from) {
            const to = n
            const color = this.edgeColor(from, to)
            this.edges.push({ from, to, color })
          }
        })
      })

      // 局部力导向微调：在不改变整体层次和画布高度的前提下，轻微调整节点位置，减少与无关边的重叠
      this.adjustNodesForEdgeOverlap()

      const maxDepth = depths.length ? depths[depths.length - 1] : 0
      this.graphWidth = baseX * 2 + gapX * (maxDepth || 0)
    },
    edgeColor(from, to) {
      const fromDone = from.status === 'COMPLETED'
      const toDone = to.status === 'COMPLETED'
      if (fromDone && toDone) return '#16a34a' // 绿色
      if (!fromDone && !toDone) return '#9ca3af' // 灰色
      return '#facc15' // 黄色
    },
    // 基本布局之后，轻微调整部分节点位置，尽量避免“节点压在线段上”的误导视觉
    adjustNodesForEdgeOverlap() {
      if (!this.nodes.length || !this.edges.length) return

      const threshold = this.nodeRadius * 1.6 // 距离线段小于该值则认为“太靠近”
      const step = this.nodeRadius * 1.2 // 每次微调的位移
      const maxIterations = 3

      for (let iter = 0; iter < maxIterations; iter++) {
        let movedInThisRound = false

        this.nodes.forEach(node => {
          // 用户手动拖过位置的节点不动，完全尊重用户
          if (this.manualPositions && this.manualPositions[node.id]) {
            return
          }

          for (const edge of this.edges) {
            // 自己相关的线不需要避让
            if (edge.from.id === node.id || edge.to.id === node.id) continue

            const dist = this.pointToSegmentDistance(
              node.x,
              node.y,
              edge.from.x,
              edge.from.y,
              edge.to.x,
              edge.to.y
            )

            if (dist < threshold) {
              // 交替向上 / 向下微调，避免所有冲突节点堆到一边
              const dir = iter % 2 === 0 ? -1 : 1
              node.y += dir * step
              movedInThisRound = true
              break
            }
          }
        })

        if (!movedInThisRound) break
      }
    },
    // 计算点到线段的最短距离
    pointToSegmentDistance(px, py, x1, y1, x2, y2) {
      const dx = x2 - x1
      const dy = y2 - y1
      if (dx === 0 && dy === 0) {
        // 退化成点
        const dx0 = px - x1
        const dy0 = py - y1
        return Math.sqrt(dx0 * dx0 + dy0 * dy0)
      }
      // 投影参数 t 落在 [0,1] 上
      const t = Math.max(
        0,
        Math.min(1, ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy))
      )
      const projX = x1 + t * dx
      const projY = y1 + t * dy
      const ddx = px - projX
      const ddy = py - projY
      return Math.sqrt(ddx * ddx + ddy * ddy)
    },
    nodeFill(node) {
      return node.status === 'COMPLETED' ? '#22c55e' : '#f3f4f6'
    },
    nodeStroke(node) {
      return node.status === 'COMPLETED' ? '#16a34a' : '#9ca3af'
    },
    nodeRadiusFor(node) {
      return this.hoveredNodeId === node.id ? this.nodeRadius * 1.15 : this.nodeRadius
    },
    truncateTitle(title, maxLen = 10) {
      if (!title) return ''
      return title.length > maxLen ? `${title.slice(0, maxLen)}…` : title
    },
    formatDate(dateString) {
      if (!dateString) return ''
      const d = new Date(dateString)
      return d.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    onPaletteDragStart(task, event) {
      this.dragTask = task
      this.dragSource = 'palette'
      if (event && event.dataTransfer) {
        // 必须设置一些数据，某些浏览器才会真正触发 drop 事件
        event.dataTransfer.setData('text/plain', String(task.id))
        event.dataTransfer.effectAllowed = 'move'
      }
    },
    toggleAddTaskForm() {
      // 再次点击加号关闭弹窗
      if (this.showAddForm) {
        this.cancelAddTask()
        return
      }
      // 打开时重置表单，并主动 blur 当前焦点，避免出现编辑竖线
      this.showAddForm = true
      this.newTask = {
        title: '',
        description: '',
        deadline: ''
      }
      this.$nextTick(() => {
        if (document.activeElement) {
          document.activeElement.blur()
        }
      })
    },
    openEditTaskForm() {
      if (!this.selectedTask) return
      // 预填当前任务信息
      const t = this.selectedTask
      const deadlineStr = t.deadline
        ? new Date(t.deadline).toISOString().slice(0, 16)
        : ''
      this.editTask = {
        title: t.title || '',
        description: t.description || '',
        deadline: deadlineStr
      }
      this.showEditForm = true
      // 打开时不自动聚焦输入框，避免立即出现编辑竖线
      this.$nextTick(() => {
        if (document.activeElement) {
          document.activeElement.blur()
        }
      })
    },
    cancelEditTask() {
      this.showEditForm = false
      this.editTask = {
        title: '',
        description: '',
        deadline: ''
      }
    },
    cancelAddTask() {
      this.showAddForm = false
      this.newTask = {
        title: '',
        description: '',
        deadline: ''
      }
    },
    async submitNewTask() {
      try {
        const userStr = localStorage.getItem('user')
        if (!userStr) {
          window.alert('请先登录')
          return
        }
        if (!this.newTask.title || !this.newTask.title.trim()) {
          window.alert('任务名称不能为空')
          return
        }
        const user = JSON.parse(userStr)
        const payload = {
          title: this.newTask.title.trim(),
          description: this.newTask.description ? this.newTask.description.trim() : '',
          scheduledTime: null,
          deadline: this.newTask.deadline || null,
          status: 'PENDING',
          userId: user.id,
          goalId: null,
          parentTaskIds: null
        }
        await axios.post('/api/tasks', payload)
        this.cancelAddTask()
        // 创建后刷新未绑定任务和拓扑图布局，不改变视角
        await this.loadData(false)
      } catch (e) {
        console.error('新增未绑定任务失败:', e)
        window.alert('新增任务失败，请稍后重试')
      }
    },
    async submitEditTask() {
      if (!this.selectedTask) return
      try {
        const userStr = localStorage.getItem('user')
        if (!userStr) {
          window.alert('请先登录')
          return
        }
        if (!this.editTask.title || !this.editTask.title.trim()) {
          window.alert('任务名称不能为空')
          return
        }
        const payload = {
          ...this.selectedTask,
          title: this.editTask.title.trim(),
          description: this.editTask.description
            ? this.editTask.description.trim()
            : '',
          deadline: this.editTask.deadline || null,
          goalId: this.goalId
        }
        await axios.put(`/api/tasks/${this.selectedTask.id}`, payload)
        this.cancelEditTask()
        // 刷新数据但不改变视角
        await this.loadData(false)
        // 更新选中任务数据，保持详情面板显示最新内容
        const updated = this.tasks.find(t => t.id === this.selectedTask.id)
        this.selectedTask = updated ? { ...updated } : null
      } catch (e) {
        console.error('更新任务信息失败:', e)
        window.alert('更新任务信息失败，请稍后重试')
      }
    },
    async onCanvasDrop(event) {
      if (!this.dragTask) return
      try {
        if (this.dragSource === 'palette') {
          // 计算投放位置在图中的坐标（考虑 pan/scale）
          const wrapper = this.$refs.graphWrapper
          if (wrapper && event) {
            const rect = wrapper.getBoundingClientRect()
            const svgX = event.clientX - rect.left
            const svgY = event.clientY - rect.top
            const s = this.scale || 1
            const gx = (svgX - this.panX) / s
            const gy = (svgY - this.panY) / s
            // Vue3 不再提供 this.$set，直接通过新对象触发响应式
            this.manualPositions = {
              ...this.manualPositions,
              [this.dragTask.id]: { x: gx, y: gy }
            }
          }
          // 绑定到当前目标，无父任务（作为根节点）
          await axios.put(`/api/tasks/${this.dragTask.id}`, {
            ...this.dragTask,
            goalId: this.goalId,
            parentTaskIds: null
          })
        }
        this.dragTask = null
        this.dragSource = null
        this.loadData(false)
      } catch (e) {
        console.error('绑定任务到目标失败:', e)
      }
    },
    async onNodeDrop(targetNode) {
      if (!this.dragTask) return
      try {
        // 绑定到当前目标，并把拖拽任务的父任务列表中加入目标节点对应任务（支持多父任务）
        const raw = this.dragTask.parentTaskIds
        const existing = raw
          ? raw
              .split(',')
              .map(s => s.trim())
              .filter(Boolean)
          : []
        const targetIdStr = String(targetNode.id)
        if (!existing.includes(targetIdStr)) {
          existing.push(targetIdStr)
        }
        const parentTaskIds = existing.join(',')

        await axios.put(`/api/tasks/${this.dragTask.id}`, {
          ...this.dragTask,
          goalId: this.goalId,
          parentTaskIds
        })
        this.dragTask = null
        this.dragSource = null
        this.loadData(false)
      } catch (e) {
        console.error('绑定任务依赖失败:', e)
      }
    },
    onNodeMouseDown(node, event) {
      // 仅响应左键拖动节点，避免与右键连线冲突
      if (event.button !== 0) return
      // 开始节点拖动（自定义拖拽，与画布平移区分开）
      const task = this.tasks.find(t => t.id === node.id)
      if (!task) return
      this.dragTask = task
      this.dragSource = 'graph'
      this.isNodeDragging = true
      this.dragNodeId = node.id
      this.nodeDragMoved = false
      this.enableTransition = false
      this.lastMouseX = event.clientX
      this.lastMouseY = event.clientY
      window.addEventListener('mousemove', this.onNodeMouseMove)
      window.addEventListener('mouseup', this.onNodeMouseUp)
    },
    setNodeRef(id, el) {
      if (el) {
        this.nodeRefs[id] = el
      }
    },
    async onSideDrop() {
      if (!this.dragTask || this.dragSource !== 'graph') return
      try {
        const removedTask = this.dragTask
        const removedId = removedTask.id

        // 该任务的父任务集合
        const parentIds = (removedTask.parentTaskIds || '')
          .split(',')
          .map(s => s.trim())
          .filter(Boolean)
          .map(s => Number(s))
          .filter(n => !Number.isNaN(n))

        // 所有子任务：parentTaskIds 中包含 removedId 的任务
        const children = this.tasks.filter(t => {
          if (!t.parentTaskIds) return false
          return t.parentTaskIds
            .split(',')
            .map(s => s.trim())
            .filter(Boolean)
            .some(idStr => Number(idStr) === removedId)
        })

        // 重连：父任务 -> 子任务（把 removedId 从子任务的依赖中剔除，并加入 removedTask 的父任务）
        for (const child of children) {
          const raw = child.parentTaskIds || ''
          const ids = raw
            .split(',')
            .map(s => s.trim())
            .filter(Boolean)
            .map(s => Number(s))
            .filter(n => !Number.isNaN(n) && n !== removedId)

          parentIds.forEach(pid => {
            if (!ids.includes(pid)) {
              ids.push(pid)
            }
          })

          const newParentStr = ids.length ? ids.join(',') : null
          await axios.put(`/api/tasks/${child.id}`, {
            ...child,
            goalId: this.goalId,
            parentTaskIds: newParentStr
          })
        }

        // 将当前任务移出目标（变为未绑定），同时清空其依赖
        await axios.put(`/api/tasks/${removedId}`, {
          ...removedTask,
          goalId: null,
          parentTaskIds: null
        })

        // 清理前端状态（移除手动坐标，如有）
        if (this.manualPositions && this.manualPositions[removedId]) {
          const { [removedId]: _, ...rest } = this.manualPositions
          this.manualPositions = rest
        }
        this.dragTask = null
        this.dragSource = null
        await this.loadData(false)
      } catch (e) {
        console.error('拖回未绑定任务列表失败:', e)
      }
    },
    async onDeleteTask() {
      if (!this.selectedTask) return
      const ok = window.confirm('确定要删除该任务吗？此操作不可恢复。')
      if (!ok) return
      const taskId = this.selectedTask.id
      try {
        // 先更新当前目标下的子任务，去掉对该任务的依赖
        const children = this.tasks.filter(t => {
          if (!t.parentTaskIds) return false
          return t.parentTaskIds
            .split(',')
            .map(s => s.trim())
            .filter(Boolean)
            .some(idStr => Number(idStr) === taskId)
        })
        for (const child of children) {
          const raw = child.parentTaskIds || ''
          const ids = raw
            .split(',')
            .map(s => s.trim())
            .filter(Boolean)
            .map(s => Number(s))
            .filter(n => !Number.isNaN(n) && n !== taskId)
          const newParentStr = ids.length ? ids.join(',') : null
          await axios.put(`/api/tasks/${child.id}`, {
            ...child,
            goalId: child.goalId,
            parentTaskIds: newParentStr
          })
        }

        // 删除当前任务本身
        await axios.delete(`/api/tasks/${taskId}`)

        this.selectedTask = null
        this.selectedArticles = []
        await this.loadData(false)
      } catch (e) {
        console.error('删除任务失败:', e)
      }
    },
    async onNodeClick(node) {
      // 点击节点时自动把视角移动到“水平中点、垂直略偏上”的位置
      this.centerOnNode(node)
      const task = this.tasks.find(t => t.id === node.id)
      this.selectedTask = task ? { ...task } : null
      this.selectedArticles = []

      if (task) {
        try {
          const resp = await axios.get(`/api/articles/task/${task.id}`)
          this.selectedArticles = (resp.data || []).slice(0, 2)
        } catch (e) {
          console.error('加载任务相关文章失败:', e)
        }
      }
    },
    onNodeRightClick(node, event) {
      // 右键节点：开始或确认创建依赖连线
      event.preventDefault()
      // 如果还没有开始连线，则从当前节点开始
      if (this.linkingFromNodeId == null) {
        this.startLinkingFromNode(node)
      } else {
        // 已有起点，再右键其他节点则视为设置该节点为子节点
        this.confirmLink(node)
      }
    },
    startLinkingFromNode(node) {
      // 如果之前有未完成的连线，先取消
      this.cancelLinking()
      this.linkingFromNodeId = node.id
      this.tempLink = {
        fromX: node.x,
        fromY: node.y,
        toX: node.x,
        toY: node.y
      }
      window.addEventListener('mousemove', this.onLinkMouseMove)
    },
    onLinkMouseMove(e) {
      if (!this.tempLink || this.linkingFromNodeId == null) return
      const wrapper = this.$refs.graphWrapper
      if (!wrapper) return
      const rect = wrapper.getBoundingClientRect()
      const svgX = e.clientX - rect.left
      const svgY = e.clientY - rect.top
      const s = this.scale || 1
      const gx = (svgX - this.panX) / s
      const gy = (svgY - this.panY) / s
      // 限制在拓扑图范围内，超出部分不显示
      const clampedX = Math.max(0, Math.min(this.graphWidth, gx))
      const clampedY = Math.max(0, Math.min(this.graphHeight, gy))
      this.tempLink = {
        ...this.tempLink,
        toX: clampedX,
        toY: clampedY
      }
    },
    cancelLinking() {
      this.linkingFromNodeId = null
      this.tempLink = null
      window.removeEventListener('mousemove', this.onLinkMouseMove)
    },
    async confirmLink(targetNode) {
      try {
        const fromId = this.linkingFromNodeId
        const toId = targetNode.id
        // 自己连自己或无起点，直接取消
        if (fromId == null || fromId === toId) {
          this.cancelLinking()
          return
        }

        const parentTask = this.tasks.find(t => t.id === fromId)
        const childTask = this.tasks.find(t => t.id === toId)
        if (!parentTask || !childTask) {
          this.cancelLinking()
          return
        }

        // 子任务现有父任务集合
        const raw = childTask.parentTaskIds
        const existing = raw
          ? raw
              .split(',')
              .map(s => s.trim())
              .filter(Boolean)
          : []
        const parentIdStr = String(fromId)

        // 1. 已经存在 parent -> child 关系：不重复建线
        if (existing.includes(parentIdStr)) {
          this.cancelLinking()
          return
        }

        // 2. 防止出现 child -> parent 反向关系（两个节点之间只能有一条线）
        const rawParent = parentTask.parentTaskIds
        const parentExisting = rawParent
          ? rawParent
              .split(',')
              .map(s => s.trim())
              .filter(Boolean)
          : []
        const childIdStr = String(toId)
        if (parentExisting.includes(childIdStr)) {
          window.alert('这两个任务之间已经存在父子关系，不能再反向连接。')
          this.cancelLinking()
          return
        }

        existing.push(parentIdStr)
        const parentTaskIds = existing.join(',')

        // 更新子任务的父任务列表，起点节点视为父任务，当前节点视为子任务
        await axios.put(`/api/tasks/${childTask.id}`, {
          ...childTask,
          goalId: this.goalId,
          parentTaskIds
        })

        // 更新拓扑，但保持当前视角
        await this.loadData(false)
      } catch (e) {
        console.error('创建任务依赖关系失败:', e)
      } finally {
        this.cancelLinking()
      }
    },
    async onStatusChange() {
      if (!this.selectedTask) return
      try {
        // 保证仍绑定在当前目标下
        const payload = {
          ...this.selectedTask,
          goalId: this.goalId
        }
        await axios.put(`/api/tasks/${this.selectedTask.id}`, payload)
        // 状态改变后刷新拓扑图和节点样式
        await this.loadData(false)
        // 重新选中当前任务，保持详情面板
        const updated = this.tasks.find(t => t.id === this.selectedTask.id)
        this.selectedTask = updated ? { ...updated } : null
      } catch (e) {
        console.error('更新任务状态失败:', e)
      }
    },
    toggleStatus() {
      if (!this.selectedTask) return
      this.selectedTask.status =
        this.selectedTask.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED'
      this.onStatusChange()
    },
    onCanvasClick() {
      // 点击拓扑图空白处关闭详情
      this.selectedTask = null
      this.selectedArticles = []
      // 同时取消当前正在创建的连线
      this.cancelLinking()
    },
    onCanvasContextMenu() {
      // 在空白区域右键只阻止浏览器菜单；如果正在连线，则顺便取消
      if (this.linkingFromNodeId != null) {
        this.cancelLinking()
      }
    },
    onMouseDown(e) {
      // 仅响应左键拖动画布，避免与右键连线冲突
      if (e.button !== 0) return
      // 仅在点击背景或连线时开启拖动画布，避免与节点点击/详情交互冲突
      const tag = e.target.tagName.toLowerCase()
      if (tag !== 'svg' && tag !== 'line') return
      // 拖动时关闭过渡动画，避免视觉卡顿
      this.enableTransition = false
      this.isPanning = true
      this.lastMouseX = e.clientX
      this.lastMouseY = e.clientY
      window.addEventListener('mousemove', this.onMouseMove)
      window.addEventListener('mouseup', this.onMouseUp)
      // 确保 wrapper 获取焦点，用于 Ctrl+滚轮缩放
      if (this.$refs.graphWrapper) {
        this.$refs.graphWrapper.focus()
      }
      e.preventDefault()
    },
    onMouseMove(e) {
      if (!this.isPanning) return
      const dx = e.clientX - this.lastMouseX
      const dy = e.clientY - this.lastMouseY
      this.panX += dx
      this.panY += dy
      this.lastMouseX = e.clientX
      this.lastMouseY = e.clientY
    },
    onMouseUp() {
      if (!this.isPanning) return
      this.isPanning = false
      window.removeEventListener('mousemove', this.onMouseMove)
      window.removeEventListener('mouseup', this.onMouseUp)
      // 拖动结束后恢复过渡动画，供点击居中/自动定位使用
      this.enableTransition = true
    },
    onNodeMouseMove(e) {
      if (!this.isNodeDragging || !this.dragNodeId) return
      const dx = (e.clientX - this.lastMouseX) / (this.scale || 1)
      const dy = (e.clientY - this.lastMouseY) / (this.scale || 1)
      this.lastMouseX = e.clientX
      this.lastMouseY = e.clientY

      const current =
        this.manualPositions[this.dragNodeId] ||
        this.nodes.find(n => n.id === this.dragNodeId)
      if (!current) return

      if (!this.nodeDragMoved && (Math.abs(dx) > 2 || Math.abs(dy) > 2)) {
        this.nodeDragMoved = true
      }

      const newPos = {
        x: current.x + dx,
        y: current.y + dy
      }
      this.manualPositions = {
        ...this.manualPositions,
        [this.dragNodeId]: newPos
      }
      // 重新构建节点位置，详情面板通过 selectedTaskNode 会自动对齐
      this.buildGraph()
    },
    async onNodeMouseUp(e) {
      if (!this.isNodeDragging) return
      this.isNodeDragging = false
      this.enableTransition = true
      window.removeEventListener('mousemove', this.onNodeMouseMove)
      window.removeEventListener('mouseup', this.onNodeMouseUp)

      // 判断鼠标是否在左侧未绑定任务区域内，如果是则视为“拖回未绑定列表”
      const side = this.$refs.sidePanel
      if (side) {
        const rect = side.getBoundingClientRect()
        if (
          e.clientX >= rect.left &&
          e.clientX <= rect.right &&
          e.clientY >= rect.top &&
          e.clientY <= rect.bottom
        ) {
          await this.onSideDrop()
          this.dragTask = null
          this.dragSource = null
          this.dragNodeId = null
          this.nodeDragMoved = false
          return
        }
      }

      // 如果几乎没有移动，视为点击节点，打开详情并居中
      if (!this.nodeDragMoved && this.dragNodeId != null) {
        const node = this.nodes.find(n => n.id === this.dragNodeId)
        if (node) {
          this.onNodeClick(node)
        }
      }

      // 否则只是更新节点位置，清理拖拽状态
      this.dragTask = null
      this.dragSource = null
      this.dragNodeId = null
      this.nodeDragMoved = false
    },
    onWheel(e) {
      const wrapper = this.$refs.graphWrapper
      if (!wrapper) return
      // 仅在焦点在拓扑区域且按住 Ctrl 时触发缩放
      if (!e.ctrlKey || document.activeElement !== wrapper) return
      e.preventDefault()

      const rect = wrapper.getBoundingClientRect()
      const svgX = e.clientX - rect.left
      const svgY = e.clientY - rect.top

      const prevScale = this.scale
      let newScale = prevScale * (e.deltaY < 0 ? 1.1 : 0.9)
      newScale = Math.min(this.maxScale, Math.max(this.minScale, newScale))
      if (newScale === prevScale) return

      // 以鼠标位置为中心缩放：保持该点在屏幕上的位置不变
      const x = (svgX - this.panX) / prevScale
      const y = (svgY - this.panY) / prevScale

      this.scale = newScale
      this.panX = svgX - x * newScale
      this.panY = svgY - y * newScale
    },
    centerView() {
      const wrapper = this.$refs.graphWrapper
      if (!wrapper || !this.nodes.length) return

      let targetX = null
      let targetY = null

      if (this.centerTaskId) {
        const targetNode = this.nodes.find(n => n.id === this.centerTaskId)
        if (targetNode) {
          targetX = targetNode.x
          targetY = targetNode.y
        }
      }

      if (targetX == null) {
        const edge = this.edges.find(
          e => e.from.status === 'COMPLETED' && e.to.status === 'PENDING'
        )
        if (edge) {
          targetX = (edge.from.x + edge.to.x) / 2
          targetY = (edge.from.y + edge.to.y) / 2
        } else if (this.nodes.length) {
          targetX = this.nodes[0].x
          targetY = this.nodes[0].y
        }
      }

      if (targetX != null && targetY != null) {
        const rect = wrapper.getBoundingClientRect()
        const s = this.scale || 1
        const centerX = rect.width / 2
        // 更靠上的位置，给详情面板留出更多空间
        const upperCenterY = rect.height * 0.25
        // 自动居中时启用过渡动画
        this.enableTransition = true
        this.panX = centerX - targetX * s
        this.panY = upperCenterY - targetY * s
      }
    },
    centerOnNode(node) {
      const wrapper = this.$refs.graphWrapper
      if (!wrapper || !node) return
      const rect = wrapper.getBoundingClientRect()
      const s = this.scale || 1
      const centerX = rect.width / 2
      // 更靠上的位置，给详情面板留出更多空间
      const upperCenterY = rect.height * 0.25
       // 点击节点时启用过渡动画
      this.enableTransition = true
      this.panX = centerX - node.x * s
      this.panY = upperCenterY - node.y * s
    }
  }
}
</script>

<style scoped>
.topology-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.topology-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.title {
  font-size: 1.4rem;
  font-weight: 700;
  margin: 0;
  user-select: none;
}

.subtitle {
  margin: 0.25rem 0 0;
  font-size: 0.9rem;
  color: #6b7280;
  user-select: none;
}

.back-btn {
  border: 1px solid #e5e7eb;
  border-radius: 999px;
  padding: 0.35rem 0.9rem;
  background: #fff;
  cursor: pointer;
  font-size: 0.9rem;
  color: #4b5563;
}

.back-btn:hover {
  background: #f9fafb;
}

.icon-btn {
  border-radius: 999px;
  padding: 0.35rem 0.7rem;
  background: #111827;
  cursor: pointer;
  font-size: 0.9rem;
  color: #e5e7eb;
  border: none;
}

.icon-btn:hover {
  background: #020617;
}

.icon-btn-small {
  border-radius: 999px;
  padding: 0.2rem 0.5rem;
  background: #111827;
  cursor: pointer;
  font-size: 0.8rem;
  color: #e5e7eb;
  border: none;
}

.icon-btn-small:hover {
  background: #020617;
}

.loading,
.empty {
  padding: 2rem;
  text-align: center;
  color: #6b7280;
}

.graph-wrapper {
  background: #ffffff;
  border-radius: 1rem;
  box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.15);
  padding: 1rem 1.5rem;
  /* 使用拖拽和缩放导航拓扑图，隐藏原生滚动条 */
  overflow: hidden;
  min-height: 40vh; /* 控制整体高度，避免页面出现明显纵向滚动 */
}

.graph-canvas {
  display: block;
  background-color: #f9fafb;
  background-image:
    linear-gradient(#e5e7eb 1px, transparent 1px),
    linear-gradient(90deg, #e5e7eb 1px, transparent 1px);
  background-size: 32px 32px;
}

/* 平移缩放时增加轻微过渡，让视图移动更顺滑（仅在带 with-transition 类时生效） */
.graph-canvas g.with-transition {
  transition: transform 0.2s ease-out;
}

.node-text {
  font-size: 0.8rem;
  fill: #374151;
  user-select: none;
}

.node-id {
  font-size: 0.75rem;
  fill: #4b5563;
  user-select: none;
}

/* 节点 hover 放大效果 */
/* 节点 hover 时放大由半径控制，这里只保留平滑阴影变化 */
.graph-node circle {
  transition: filter 0.15s ease;
}

.topology-layout {
  display: flex;
  gap: 1rem;
  min-height: 360px;
}

.side-panel {
  width: 260px;
  border-radius: 1rem;
  background: #ffffff;
  box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.15);
  overflow: hidden;
  flex-shrink: 0;
}

.side-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.6rem 0.9rem;
  font-size: 0.9rem;
  font-weight: 600;
  background: #111827;
  color: #e5e7eb;
  cursor: pointer;
}

.side-header-actions {
  display: flex;
  align-items: center;
  gap: 0.35rem;
}

.side-content {
  max-height: 400px;
  overflow-y: auto;
  padding: 0.75rem 0.75rem 0.9rem;
}

.add-task-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 40;
}

.add-task-modal {
  width: 420px;
  max-width: 92vw;
  border-radius: 1rem;
  background: #ffffff;
  box-shadow: 0 20px 45px -10px rgba(15, 23, 42, 0.35);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.add-task-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.8rem 1rem;
  background: #111827;
  color: #e5e7eb;
}

.add-task-header h3 {
  margin: 0;
  font-size: 0.95rem;
  font-weight: 600;
}

.add-task-close {
  border: none;
  background: transparent;
  color: #9ca3af;
  cursor: pointer;
  font-size: 0.9rem;
  padding: 0.1rem 0.25rem;
}

.add-task-close:hover {
  color: #e5e7eb;
}

.add-task-body {
  padding: 0.85rem 1rem 0.25rem;
}

.add-task-row {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
  margin-bottom: 0.6rem;
}

.add-task-row label {
  font-size: 0.8rem;
  color: #4b5563;
}

.add-task-row .required {
  color: #ef4444;
  margin-left: 2px;
}

.add-task-row input,
.add-task-row textarea {
  border-radius: 0.5rem;
  border: 1px solid #d1d5db;
  padding: 0.375rem 0.55rem;
  font-size: 0.85rem;
  color: #111827;
  background: #f9fafb;
}

.add-task-row input:focus,
.add-task-row textarea:focus {
  outline: none;
  border-color: #6366f1;
  box-shadow: 0 0 0 1px rgba(99, 102, 241, 0.2);
  background: #ffffff;
}

.add-task-footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  padding: 0.7rem 1rem 0.85rem;
  background: #f9fafb;
}

.palette-task {
  border-radius: 0.75rem;
  border: 1px dashed #d1d5db;
  padding: 0.5rem 0.6rem;
  margin-bottom: 0.5rem;
  background: #f9fafb;
  cursor: grab;
}

.palette-task:hover {
  background: #eef2ff;
  border-style: solid;
}

.palette-title {
  font-size: 0.85rem;
  font-weight: 500;
  color: #111827;
}

.palette-id {
  font-size: 0.75rem;
  color: #6b7280;
}

.side-empty {
  font-size: 0.85rem;
  color: #6b7280;
  text-align: center;
  padding: 1rem 0.5rem;
}

/* 节点详情面板（右上角浮层） */
.node-detail {
  width: 100%;
  height: 100%;
  background: #ffffff;
  border-radius: 1rem;
  box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.18);
  padding: 0.75rem 0.85rem;
  overflow-y: auto;
  box-sizing: border-box;
}

.node-detail-title {
  font-size: 1rem;
  font-weight: 600;
  margin: 0 0 0.5rem;
}

.node-detail-meta {
  font-size: 0.85rem;
  color: #6b7280;
  margin-bottom: 0.75rem;
}

.node-detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.btn-secondary,
.btn-danger {
  border-radius: 999px;
  padding: 0.25rem 0.7rem;
  font-size: 0.8rem;
  border: none;
  cursor: pointer;
}

.btn-secondary {
  background: #e5e7eb;
  color: #374151;
}

.btn-secondary:hover {
  background: #d1d5db;
}

.btn-danger {
  background: #ef4444;
  color: #f9fafb;
}

.btn-danger:hover {
  background: #b91c1c;
}

.status-toggle {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.ios-switch {
  position: relative;
  width: 40px;
  height: 22px;
  border-radius: 999px;
  border: none;
  background: #e5e7eb;
  cursor: pointer;
  padding: 0;
  transition: background-color 0.2s ease;
}

.ios-switch-handle {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: #ffffff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.25);
  transition: transform 0.2s ease;
}

.ios-switch-on {
  background: #22c55e;
}

.ios-switch-on .ios-switch-handle {
  transform: translateX(18px);
}

.status-label {
  font-size: 0.85rem;
  color: #4b5563;
}

.article-list {
  list-style: none;
  padding: 0;
  margin: 0.25rem 0 0;
}

.article-item {
  font-size: 0.85rem;
  color: #374151;
  padding: 0.25rem 0;
  border-bottom: 1px solid #f3f4f6;
}

.article-item:last-child {
  border-bottom: none;
}

@media (max-width: 900px) {
  .topology-layout {
    flex-direction: column;
  }

  .side-panel {
    width: 100%;
  }
}
</style>


