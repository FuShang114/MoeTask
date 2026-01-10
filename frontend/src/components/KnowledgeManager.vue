<template>
  <div class="kb-page">
    <header class="kb-header">
      <div>
        <h2 class="kb-title">知识库管理</h2>
        <p class="kb-subtitle">按「目标 → 任务」组织文章，右侧使用 Markdown 风格编辑内容</p>
      </div>
      <button
        type="button"
        class="kb-setting-btn"
        title="知识库配置"
        @click="openKbConfig"
      >
        ⚙
      </button>
    </header>

    <div class="kb-layout" :class="{ 'has-chunk': showChunkSidebar }">
      <!-- 左侧：目标-任务目录树 -->
      <aside class="kb-sidebar">
        <div class="kb-sidebar-header">
          <span>目录（目标 → 任务）</span>
        </div>
        <div class="kb-sidebar-body">
          <div
            v-for="goal in goals"
            :key="goal.id"
            class="kb-goal-block"
          >
            <div
              class="kb-goal-row"
              @click="toggleGoal(goal.id)"
            >
              <span class="kb-goal-title">
                {{ goal.title }}
              </span>
              <span class="kb-goal-chevron">
                {{ expandedGoalIds.has(goal.id) ? '▾' : '▸' }}
              </span>
            </div>
            <div
              v-if="expandedGoalIds.has(goal.id)"
              class="kb-task-list"
            >
              <div
                v-for="task in tasksByGoal[goal.id] || []"
                :key="task.id"
                class="kb-task-block"
              >
                <div
                  class="kb-task-row"
                  :class="{ active: task.id === selectedTaskId }"
                  @click.stop="onToggleTask(task)"
                >
                  <div class="kb-task-main">
                    <span class="kb-task-title">
                      {{ truncate(task.title, 26) }}
                    </span>
                  </div>
                  <div class="kb-task-actions">
                    <button
                      type="button"
                      class="kb-task-add"
                      title="为该任务创建一篇新文章"
                      @click.stop="createEmptyArticleForTask(task)"
                    >
                      ＋
                    </button>
                    <button
                      type="button"
                      class="kb-task-upload"
                      title="从文件创建文章（仅文本类文件）"
                      @click.stop="openFileUploadForTask(task)"
                    >
                      ⬆
                    </button>
                  </div>
                </div>
                <!-- 当前选中任务下的文章列表 -->
                <div
                  v-if="selectedTaskId === task.id"
                  class="kb-article-sidebar"
                >
                  <div class="kb-article-list">
                    <div
                      v-for="article in articles"
                      :key="article.id"
                      class="kb-article-row"
                      :class="{ active: selectedArticle && selectedArticle.id === article.id }"
                      @click.stop="openArticle(article)"
                    >
                      <div class="kb-article-title">
                        {{ truncate(article.title, 24) }}
                      </div>
                      <div class="kb-article-meta">
                        {{ formatDate(article.createdAt) }}
                      </div>
                    </div>
                    <div v-if="!articles.length" class="kb-empty-hint">
                      该任务下还没有文章，点击任务右侧的「＋」开始撰写
                    </div>
                  </div>
                </div>
              </div>
              <div
                v-if="!(tasksByGoal[goal.id] && tasksByGoal[goal.id].length)"
                class="kb-empty-hint"
              >
                此目标下暂时没有任务
              </div>
            </div>
          </div>
          <div v-if="!goals.length" class="kb-empty-root">
            当前账号下暂时没有目标
          </div>
        </div>
      </aside>

      <!-- 中间：文章编辑器 -->
      <section class="kb-editor-section">
        <div class="kb-editor-header">
          <div class="kb-editor-meta">
            <div class="kb-editor-task" v-if="selectedTask">
              <span class="kb-pill">任务</span>
              <span class="kb-editor-task-title">{{ selectedTask.title }}</span>
            </div>
            <div v-else class="kb-editor-task kb-editor-task-empty">
              请选择左侧某个任务以管理文章
            </div>
          </div>
        </div>

        <div class="kb-editor-body" v-if="selectedTask">
          <div class="kb-editor-column">
            <div class="kb-editor-toolbar">
              <input
                v-model="editorTitle"
                type="text"
                class="kb-editor-title-input"
                placeholder="请输入文章标题..."
                @input="onTitleInput"
              />
              <span
                v-if="selectedArticle"
                class="kb-status-pill"
                :class="articleStatusClass"
              >
                {{ articleStatusLabel }}
              </span>
              <button
                v-if="selectedArticle"
                type="button"
                class="btn-secondary"
                @click="resegmentCurrentArticle"
              >
                重新分块并向量化
              </button>
            </div>

            <textarea
              v-model="editorContent"
              class="kb-editor-textarea"
              placeholder="在这里使用 Markdown 风格编辑文章内容..."
              @input="onEditorInput"
            />
          </div>
        </div>

        <div v-else class="kb-editor-empty">
          从左侧选择一个任务以开始为它撰写知识库文章。
        </div>
      </section>

      <!-- 右侧：chunk 侧边栏 -->
      <transition name="kb-chunk-fade">
        <aside
          v-if="showChunkSidebar"
          class="kb-chunk-sidebar"
        >
          <div class="kb-chunk-header">
            <div class="kb-chunk-header-main">
              <span>文章分块（Chunks）</span>
              <span v-if="selectedArticle && chunkProgress.total > 0" class="kb-chunk-progress">
                {{ chunkProgress.vectorized }}/{{ chunkProgress.total }}
              </span>
            </div>
            <div class="kb-chunk-header-actions" v-if="selectedArticle">
              <button
                type="button"
                class="kb-task-add"
                title="新增一个 Chunk"
                @click="openChunkEditorForCreate"
              >
                ＋
              </button>
              <button
                type="button"
                class="kb-task-upload"
                title="重新向量化当前文章"
                @click="resegmentCurrentArticle"
              >
                ⟳
              </button>
              <button
                type="button"
                class="kb-task-upload"
                title="调整当前文章的分块策略并重新分块"
                @click="openArticleConfig"
              >
                ⚙
              </button>
            </div>
          </div>
          <div class="kb-chunk-body">
            <div v-if="!selectedArticle" class="kb-chunk-empty">
              请选择一篇文章以查看 chunk 信息
            </div>
            <template v-else>
              <div
                v-for="chunk in chunks"
                :key="chunk.id"
                class="kb-chunk-card"
                draggable="true"
                @dragstart="onChunkDragStart(chunk)"
                @dragover.prevent="onChunkDragOver(chunk)"
                @drop.prevent="onChunkDrop(chunk)"
                @click="openChunkEditor(chunk)"
              >
                <div class="kb-chunk-title">
                  Chunk #{{ chunk.chunkIndex + 1 }} / {{ chunk.totalChunks }}
                  <span
                    class="kb-chunk-status-pill"
                    :class="getChunkStatusClass(chunk)"
                  >
                    {{ getChunkStatusLabel(chunk) }}
                  </span>
                </div>
                <div class="kb-chunk-content">
                  {{ chunk.content }}
                </div>
                <button
                  type="button"
                  class="kb-chunk-delete"
                  title="删除该 Chunk"
                  @click.stop="deleteChunk(chunk)"
                >
                  ✕
                </button>
              </div>
              <div v-if="!chunks.length" class="kb-empty-hint">
                当前文章还没有可用的 chunk 数据
              </div>
            </template>
          </div>
          <!-- 展开状态下，附着在侧栏左侧的关闭浮标 -->
          <button
            type="button"
            class="kb-chunk-fab-inner"
            @click="toggleChunkSidebar"
            title="收起 chunk 面板"
          >
            <span class="kb-chunk-icon"></span>
          </button>
        </aside>
      </transition>
    </div>

    <!-- 新建文章弹窗：先录入标题和描述 -->
    <div
      v-if="showNewArticleForm"
      class="add-task-backdrop"
      @click="cancelNewArticle"
    >
      <div
        class="add-task-modal"
        @click.stop
      >
        <div class="add-task-header">
          <h3>新建文章</h3>
          <button
            type="button"
            class="add-task-close"
            @click="cancelNewArticle"
          >
            ✕
          </button>
        </div>
        <div class="add-task-body">
          <div class="add-task-row">
            <label>文章标题<span class="required">*</span></label>
            <input
              v-model="newArticleTitle"
              type="text"
              placeholder="请输入文章标题"
            />
          </div>
          <div class="add-task-row">
            <label>文章描述</label>
            <textarea
              v-model="newArticleDescription"
              rows="3"
              placeholder="可选：简要说明这篇文章的用途或摘要"
            />
          </div>
        </div>
        <div class="add-task-footer">
          <button
            type="button"
            class="btn-secondary"
            @click="cancelNewArticle"
          >
            取消
          </button>
          <button
            type="button"
            class="btn-primary"
            @click="createArticle"
          >
            创建并开始编辑
          </button>
        </div>
      </div>
    </div>
    <button
      v-if="!showChunkSidebar"
      type="button"
      class="kb-chunk-fab"
      @click="toggleChunkSidebar"
      title="显示 / 隐藏右侧 chunk 面板"
    >
      <span class="kb-chunk-icon"></span>
    </button>
  </div>

  <!-- 知识库配置弹窗 -->
  <div
    v-if="showKbConfig"
    class="add-task-backdrop"
    @click="closeKbConfig"
  >
    <div
      class="add-task-modal"
      @click.stop
    >
      <div class="add-task-header">
        <h3>知识库配置</h3>
        <button
          type="button"
          class="add-task-close"
          @click="closeKbConfig"
        >
          ✕
        </button>
      </div>
      <div class="add-task-body">
        <div class="add-task-row">
          <label>分块策略</label>
          <select v-model="kbConfig.segmentStrategy">
            <option value="FIXED_TOKENS">固定 Token 大小分割</option>
            <option value="PARAGRAPH">按段落分割</option>
            <option value="SENTENCE">按句子分割</option>
            <option value="SEMANTIC">语义分割（HuggingFace 模型）</option>
          </select>
        </div>
        <div
          v-if="kbConfig.segmentStrategy === 'FIXED_TOKENS'"
          class="add-task-row"
        >
          <label>每块 Token 大小</label>
          <input
            type="number"
            min="64"
            max="4096"
            v-model.number="kbConfig.fixedTokenSize"
          >
        </div>
        <div
          v-if="kbConfig.segmentStrategy === 'SEMANTIC'"
          class="add-task-row"
        >
          <label>语义分割模型（HuggingFace）</label>
          <select v-model="kbConfig.semanticModel">
            <option value="all-MiniLM-L6-v2">all-MiniLM-L6-v2（默认）</option>
            <option value="all-mpnet-base-v2">all-mpnet-base-v2</option>
            <option value="multi-qa-MiniLM-L6-cos-v1">multi-qa-MiniLM-L6-cos-v1</option>
            <option value="custom">自定义模型...</option>
          </select>
        </div>
        <div
          v-if="kbConfig.segmentStrategy === 'SEMANTIC' && kbConfig.semanticModel === 'custom'"
          class="add-task-row"
        >
          <label>自定义模型标识</label>
          <input
            v-model="kbConfig.customModelId"
            type="text"
            placeholder="如：本地模型路径或仓库名"
          >
        </div>
        <div class="add-task-row">
          <label>Milvus 集合名称</label>
          <input
            v-model="kbConfig.milvusCollection"
            type="text"
            placeholder="如：kb_chunks"
          >
        </div>
      </div>
      <div class="add-task-footer">
        <button
          type="button"
          class="btn-secondary"
          @click="closeKbConfig"
        >
          取消
        </button>
        <button
          type="button"
          class="btn-primary"
          @click="saveKbConfig"
        >
          保存
        </button>
      </div>
    </div>
  </div>

      <!-- 文章级分块/模型配置弹窗 -->
  <div
    v-if="showArticleConfig && selectedArticle"
    class="add-task-backdrop"
    @click="closeArticleConfig"
  >
    <div
      class="add-task-modal"
      @click.stop
    >
      <div class="add-task-header">
        <h3>文章分块策略 - {{ selectedArticle.title }}</h3>
        <button
          type="button"
          class="add-task-close"
          @click="closeArticleConfig"
        >
          ✕
        </button>
      </div>
      <div class="add-task-body article-config-grid">
        <div class="article-config-column">
          <div class="add-task-row">
            <label>分块策略</label>
            <select v-model="articleConfig.segmentStrategy">
              <option value="FIXED_TOKENS">固定 Token 大小分割</option>
              <option value="PARAGRAPH">按段落分割</option>
              <option value="SENTENCE">按句子分割</option>
              <option value="SEMANTIC">语义分割</option>
            </select>
          </div>
          <div
            v-if="articleConfig.segmentStrategy === 'FIXED_TOKENS'"
            class="add-task-row"
          >
            <label>每块 Token 大小</label>
            <input
              type="number"
              min="64"
              max="4096"
              v-model.number="articleConfig.fixedTokenSize"
            >
          </div>
        </div>
        <div class="article-config-column">
          <div class="add-task-row">
            <label>语义分割模型</label>
            <select v-model="articleConfig.semanticModelId">
              <option :value="null">跟随系统默认</option>
              <option
                v-for="m in availableSemanticModels"
                :key="m.id"
                :value="m.id"
              >
                {{ m.name }}（{{ m.modelName }}）
              </option>
            </select>
          </div>
          <div class="add-task-row">
            <label>嵌入模型（向量化）</label>
            <select v-model="articleConfig.embeddingModelId">
              <option :value="null">跟随系统默认</option>
              <option
                v-for="m in availableEmbeddingModels"
                :key="m.id"
                :value="m.id"
              >
                {{ m.name }}（{{ m.modelName }}）
              </option>
            </select>
          </div>
        </div>
      </div>
      <div class="add-task-footer">
        <button
          type="button"
          class="btn-secondary"
          @click="closeArticleConfig"
        >
          取消
        </button>
        <button
          type="button"
          class="btn-primary"
          @click="saveArticleConfigAndResegment"
        >
          保存并重新分块
        </button>
      </div>
    </div>
  </div>
  <!-- 文件上传弹窗（绑定到任务下，从文件创建文章） -->
  <div
    v-if="showUploadModal && uploadForTask"
    class="add-task-backdrop"
    @click="closeUploadModal"
  >
    <div
      class="add-task-modal"
      @click.stop
    >
      <div class="add-task-header">
        <h3>从文件创建文章</h3>
        <button
          type="button"
          class="add-task-close"
          @click="closeUploadModal"
        >
          ✕
        </button>
      </div>
      <div class="add-task-body">
        <p class="kb-upload-hint">
          仅支持上传文本类文件（.txt / .md / .markdown / .csv / .json / .pdf），上传完成后系统会自动为任务
          <strong>{{ uploadForTask.title }}</strong> 创建文章并触发向量化。
        </p>
        <FileUploader :task-id="uploadForTask.id" />
      </div>
      <div class="add-task-footer">
        <button
          type="button"
          class="btn-secondary"
          @click="closeUploadModal"
        >
          关闭
        </button>
      </div>
    </div>
  </div>

  <!-- Chunk 编辑弹窗 -->
  <div
    v-if="showChunkEditor"
    class="add-task-backdrop"
    @click="closeChunkEditor"
  >
    <div
      class="add-task-modal"
      @click.stop
    >
      <div class="add-task-header">
        <h3>{{ editingChunk && editingChunk.id ? '编辑 Chunk' : '新增 Chunk' }}</h3>
        <button
          type="button"
          class="add-task-close"
          @click="closeChunkEditor"
        >
          ✕
        </button>
      </div>
      <div class="add-task-body">
        <textarea
          v-model="chunkEditorContent"
          rows="10"
          class="chunk-editor-textarea"
          placeholder="请输入该 Chunk 的内容"
        />
      </div>
      <div class="add-task-footer">
        <button
          type="button"
          class="btn-secondary"
          @click="closeChunkEditor"
        >
          取消
        </button>
        <button
          type="button"
          class="btn-primary"
          @click="saveChunkEditor"
        >
          保存
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import FileUploader from './FileUploader.vue'

export default {
  name: 'KnowledgeManager',
  components: {
    FileUploader
  },
  data() {
    return {
      goals: [],
      tasksByGoal: {},
      expandedGoalIds: new Set(),
      selectedTaskId: null,
      selectedTask: null,
      articles: [],
      selectedArticle: null,
      editorTitle: '',
      editorContent: '',
      draftArticle: null,
      showChunkSidebar: false,
      chunks: [],
      // 新建文章表单（保留任务右侧 + 入口，不在编辑区域显示按钮）
      showNewArticleForm: false,
      newArticleTitle: '',
      newArticleDescription: '',
      // 自动保存定时器
      autoSaveTimer: null,
      // 文件上传弹窗
      showUploadModal: false,
      uploadForTask: null,
      // 文章级配置
      showArticleConfig: false,
      articleConfig: {
        segmentStrategy: 'SEMANTIC',
        fixedTokenSize: 512,
        semanticModelId: null,
        embeddingModelId: null
      },
      availableSemanticModels: [],
      availableEmbeddingModels: [],
      chunkProgress: {
        total: 0,
        vectorized: 0
      },
      statusPollTimer: null,
      // Chunk 编辑与拖拽
      showChunkEditor: false,
      editingChunk: null,
      chunkEditorContent: '',
      draggingChunkId: null
    }
  },
  mounted() {
    this.loadGoalsAndTasks()
  },
  computed: {
    articleStatusLabel() {
      const status = (this.selectedArticle && this.selectedArticle.vectorizationStatus) || ''
      const s = status.toLowerCase()
      if (!s) return '未向量化'
      if (s === 'chunking') return '分块中'
      if (s === 'vectorizing') return '向量化中'
      if (s === 'success') return '向量化完成'
      if (s.includes('chunk_failed')) return '分块失败'
      if (s.includes('vector_failed')) return '向量化失败'
      if (s === 'deleting') return '删除中'
      return status
    },
    articleStatusClass() {
      const status = (this.selectedArticle && this.selectedArticle.vectorizationStatus) || ''
      const s = status.toLowerCase()
      if (s === 'chunking' || s === 'vectorizing') return 'kb-status-pill--processing'
      if (s === 'success') return 'kb-status-pill--success'
      if (s.includes('failed')) return 'kb-status-pill--error'
      if (s === 'deleting') return 'kb-status-pill--warning'
      return 'kb-status-pill--idle'
    }
  },
  methods: {
    truncate(text, maxLen = 24) {
      if (!text) return ''
      return text.length > maxLen ? `${text.slice(0, maxLen)}…` : text
    },
    formatDate(dateTimeStr) {
      if (!dateTimeStr) return ''
      const d = new Date(dateTimeStr)
      return d.toLocaleString('zh-CN', {
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    async loadGoalsAndTasks() {
      try {
        const userStr = localStorage.getItem('user')
        if (!userStr) {
          this.$router.push('/login')
          return
        }
        const user = JSON.parse(userStr)
        const [goalsResp, tasksResp] = await Promise.all([
          axios.get(`/api/goals/user/${user.id}`),
          axios.get(`/api/tasks/user/${user.id}`)
        ])
        this.goals = goalsResp.data || []
        const tasks = tasksResp.data || []
        const map = {}
        tasks.forEach(t => {
          if (!t.goalId) return
          if (!map[t.goalId]) {
            map[t.goalId] = []
          }
          map[t.goalId].push(t)
        })
        this.tasksByGoal = map

        // 默认展开第一个目标
        if (this.goals.length) {
          this.expandedGoalIds.add(this.goals[0].id)
        }
      } catch (e) {
        console.error('加载目标/任务失败:', e)
      }
    },
    toggleGoal(goalId) {
      if (this.expandedGoalIds.has(goalId)) {
        this.expandedGoalIds.delete(goalId)
      } else {
        this.expandedGoalIds.add(goalId)
      }
      // 触发视图更新
      this.expandedGoalIds = new Set(this.expandedGoalIds)
    },
    async onToggleTask(task) {
      // 离开当前任务前尝试静默保存一次
      await this.performSave(true)
      this.stopAutoSave()

      if (this.selectedTaskId === task.id) {
        // 再次点击同一任务 -> 折叠并清空编辑区
        this.selectedTaskId = null
        this.selectedTask = null
        this.selectedArticle = null
        this.editorTitle = ''
        this.editorContent = ''
        this.draftArticle = null
        this.chunks = []
        return
      }

      // 切换到新任务
      this.selectedTaskId = task.id
      this.selectedTask = task
      this.selectedArticle = null
      this.editorTitle = ''
      this.editorContent = ''
      this.draftArticle = null
      this.chunks = []
      await this.loadArticles(task.id)
    },
    async loadArticles(taskId) {
      try {
        const resp = await axios.get(`/api/articles/task/${taskId}`)
        this.articles = resp.data || []
      } catch (e) {
        console.error('加载任务文章失败:', e)
        this.articles = []
      }
    },
    async openArticle(article) {
      // 离开当前文章前静默保存
      await this.performSave(true)
      this.stopAutoSave()
      this.stopStatusPolling()

      this.selectedArticle = { ...article }
      this.draftArticle = null
      this.editorTitle = article.title || ''
      this.editorContent = article.content || ''
      if (this.showChunkSidebar) {
        this.loadChunksForArticle(article.id)
        this.startStatusPolling()
      }
    },
    async loadChunksForArticle(articleId) {
      if (!articleId) {
        this.chunks = []
        this.chunkProgress = { total: 0, vectorized: 0 }
        return
      }
      try {
        const resp = await axios.get(`/api/chunks/article/${articleId}`)
        this.chunks = resp.data || []
        const total = this.chunks.length
        const vectorized = this.chunks.filter(c => c.vectorStatus === 'COMPLETED').length
        this.chunkProgress = { total, vectorized }
        // 如果还有未完成的向量化，可以开启轮询
        const hasProcessing = this.chunks.some(c => ['PENDING', 'VECTORING', 'REVECTORING', 'PROCESSING'].includes((c.vectorStatus || '').toUpperCase()))
        if (hasProcessing) {
          this.startStatusPolling()
        }
      } catch (e) {
        console.error('加载文章 chunk 失败:', e)
        this.chunks = []
        this.chunkProgress = { total: 0, vectorized: 0 }
      }
    },
    toggleChunkSidebar() {
      this.showChunkSidebar = !this.showChunkSidebar
      if (this.showChunkSidebar && this.selectedArticle) {
        this.loadChunksForArticle(this.selectedArticle.id)
        this.startStatusPolling()
      } else if (!this.showChunkSidebar) {
        this.stopStatusPolling()
      }
    },
    openNewArticleForm() {
      if (!this.selectedTask) {
        window.alert('请先在左侧选择一个任务')
        return
      }
      this.showNewArticleForm = true
      this.newArticleTitle = ''
      this.newArticleDescription = ''
      // 避免自动聚焦导致出现编辑竖线
      this.$nextTick(() => {
        if (document.activeElement) {
          document.activeElement.blur()
        }
      })
    },
    cancelNewArticle() {
      this.showNewArticleForm = false
      this.newArticleTitle = ''
      this.newArticleDescription = ''
    },
    openFileUploadForTask(task) {
      this.uploadForTask = task
      this.showUploadModal = true
    },
    closeUploadModal() {
      this.showUploadModal = false
      this.uploadForTask = null
    },
    openArticleConfig() {
      if (!this.selectedArticle) return
      const articleId = this.selectedArticle.id
      // 并行加载文章模型配置 + 语义模型/嵌入模型下拉列表
      Promise.all([
        axios.get(`/api/article-model-config/article/${articleId}`),
        axios.get('/api/semantic-models?type=semantic'),
        axios.get('/api/semantic-models?type=embedding')
      ]).then(([cfgRes, semanticRes, embeddingRes]) => {
        const cfg = cfgRes.data || {}
        this.articleConfig = {
          segmentStrategy: cfg.segmentStrategy || 'SEMANTIC',
          fixedTokenSize: cfg.fixedTokenSize || 512,
          semanticModelId: cfg.semanticModelId || null,
          embeddingModelId: cfg.embeddingModelId || null
        }
        this.availableSemanticModels = semanticRes.data || []
        this.availableEmbeddingModels = embeddingRes.data || []
        this.showArticleConfig = true
      }).catch(e => {
        console.error('加载文章模型配置失败:', e)
        this.showArticleConfig = true
      })
    },
    closeArticleConfig() {
      this.showArticleConfig = false
    },
    async saveArticleConfigAndResegment() {
      if (!this.selectedArticle) return
      const articleId = this.selectedArticle.id
      try {
        await axios.put(`/api/article-model-config/article/${articleId}`, {
          segmentStrategy: this.articleConfig.segmentStrategy,
          fixedTokenSize: this.articleConfig.fixedTokenSize,
          semanticModelId: this.articleConfig.semanticModelId,
          embeddingModelId: this.articleConfig.embeddingModelId
        })
        // 触发重新分块（发送 MQ，让 Agent 使用新配置重新处理）
        await axios.post(`/api/chunks/article/${articleId}/resegment`)
        this.showArticleConfig = false
        window.alert('已保存文章分块策略并触发重新分块，稍后可在右侧查看最新分块结果')
      } catch (e) {
        console.error('保存文章分块策略失败:', e)
        window.alert('保存文章分块策略失败，请稍后重试')
      }
    },
    async createArticle() {
      if (!this.selectedTask) {
        window.alert('请先在左侧选择一个任务')
        return
      }
      if (!this.newArticleTitle || !this.newArticleTitle.trim()) {
        window.alert('文章标题不能为空')
        return
      }
      try {
        const userStr = localStorage.getItem('user')
        if (!userStr) {
          window.alert('请先登录')
          return
        }
        const user = JSON.parse(userStr)
        // 将描述作为内容的开头，后续用户可以在编辑器中继续修改
        let content = ''
        if (this.newArticleDescription && this.newArticleDescription.trim()) {
          content = this.newArticleDescription.trim() + '\n\n'
        }
        const payload = {
          title: this.newArticleTitle.trim(),
          content,
          taskId: this.selectedTask.id,
          userId: user.id
        }
        const resp = await axios.post('/api/articles', payload)
        const created = resp.data
        this.showNewArticleForm = false
        this.newArticleTitle = ''
        this.newArticleDescription = ''
        // 刷新文章列表并选中新建文章
        await this.loadArticles(this.selectedTask.id)
        const found = this.articles.find(a => a.id === created.id) || created
        this.openArticle(found)
      } catch (e) {
        console.error('创建文章失败:', e)
        window.alert('创建文章失败，请稍后重试')
      }
    },
    createEmptyArticleForTask(task) {
      // 左侧每个任务右侧的加号：直接进入该任务下的新文章编辑态（标题为空）
      if (!task) return
      this.selectedTaskId = task.id
      this.selectedTask = task
      this.selectedArticle = null
      this.draftArticle = {}
      this.editorTitle = ''
      this.editorContent = ''
      this.chunks = []
      // 若还未加载该任务文章列表，顺便加载一下
      this.loadArticles(task.id)
      // 提示用户需要填写标题再保存
      window.alert('已为该任务创建一篇新文章，请先填写标题再点击保存')
    },
    async saveArticle() {
      // 保留接口供需要时手动调用，但当前页面不再显示按钮
      await this.performSave(false)
    },
    async performSave(silent) {
      if (!this.selectedTask) {
        if (!silent) window.alert('请先在左侧选择一个任务')
        return
      }
      const userStr = localStorage.getItem('user')
      if (!userStr) {
        if (!silent) window.alert('请先登录')
        return
      }
      const user = JSON.parse(userStr)
      if (!this.editorTitle || !this.editorTitle.trim()) {
        if (!silent) window.alert('保存前请先填写文章标题')
        return
      }
      try {
        if (this.selectedArticle && this.selectedArticle.id) {
          const payload = {
            ...this.selectedArticle,
            title: this.editorTitle.trim(),
            content: this.editorContent,
            taskId: this.selectedTask.id,
            userId: user.id
          }
          await axios.put(`/api/articles/${this.selectedArticle.id}`, payload)
        } else if (this.draftArticle && this.draftArticle.id) {
          const payload = {
            ...this.draftArticle,
            title: this.editorTitle.trim(),
            content: this.editorContent,
            taskId: this.selectedTask.id,
            userId: user.id
          }
          await axios.put(`/api/articles/${this.draftArticle.id}`, payload)
        } else {
          // 没有已有文章时，视为先创建一篇
          const payload = {
            title: this.editorTitle.trim(),
            content: this.editorContent,
            taskId: this.selectedTask.id,
            userId: user.id
          }
          const resp = await axios.post('/api/articles', payload)
          this.selectedArticle = resp.data
          this.draftArticle = null
        }
        await this.loadArticles(this.selectedTask.id)
        if (this.selectedArticle && this.selectedArticle.id) {
          const latest = this.articles.find(a => a.id === this.selectedArticle.id)
          if (latest) {
            this.selectedArticle = { ...latest }
          }
        }
        if (!silent) window.alert('文章已保存')
      } catch (e) {
        console.error('保存文章失败:', e)
        if (!silent) window.alert('保存文章失败，请稍后重试')
      }
    },
    async autoSaveArticle() {
      await this.performSave(true)
    },
    startAutoSave() {
      // 触发编辑时立即尝试一次静默保存，并启动 5 秒一次的自动保存
      this.autoSaveArticle()
      if (this.autoSaveTimer) return
      this.autoSaveTimer = setInterval(this.autoSaveArticle, 5000)
    },
    stopAutoSave() {
      if (this.autoSaveTimer) {
        clearInterval(this.autoSaveTimer)
        this.autoSaveTimer = null
      }
    },
    startStatusPolling() {
      if (!this.selectedArticle) return
      if (this.statusPollTimer) {
        clearInterval(this.statusPollTimer)
        this.statusPollTimer = null
      }
      this.statusPollTimer = setInterval(() => {
        this.refreshArticleAndChunksStatus()
      }, 4000)
    },
    stopStatusPolling() {
      if (this.statusPollTimer) {
        clearInterval(this.statusPollTimer)
        this.statusPollTimer = null
      }
    },
    async refreshArticleAndChunksStatus() {
      if (!this.selectedArticle) {
        this.stopStatusPolling()
        return
      }
      const articleId = this.selectedArticle.id
      try {
        const [articleResp, chunksResp] = await Promise.all([
          axios.get(`/api/articles/${articleId}`),
          axios.get(`/api/chunks/article/${articleId}`)
        ])
        if (articleResp.data) {
          this.selectedArticle = { ...this.selectedArticle, ...articleResp.data }
        }
        this.chunks = chunksResp.data || []
        const total = this.chunks.length
        const vectorized = this.chunks.filter(c => c.vectorStatus === 'COMPLETED').length
        this.chunkProgress = { total, vectorized }

        const status = (this.selectedArticle.vectorizationStatus || '').toLowerCase()
        const isArticleDone = !status || ['success', 'chunk_failed', 'vector_failed', 'idle'].includes(status)
        const hasProcessingChunk = this.chunks.some(c =>
          ['PENDING', 'VECTORING', 'REVECTORING', 'PROCESSING'].includes((c.vectorStatus || '').toUpperCase())
        )
        if (isArticleDone && !hasProcessingChunk) {
          this.stopStatusPolling()
        }
      } catch (e) {
        console.error('刷新文章/Chunk 状态失败:', e)
      }
    },
    onEditorInput() {
      this.startAutoSave()
    },
    onTitleInput() {
      this.startAutoSave()
    },
    getChunkStatusLabel(chunk) {
      const status = (chunk.vectorStatus || '').toUpperCase()
      if (!status || status === 'PENDING') return '待向量化'
      if (status === 'VECTORING' || status === 'REVECTORING' || status === 'PROCESSING') return '向量化中'
      if (status === 'COMPLETED') return '已完成'
      if (status === 'FAILED') return '失败'
      return chunk.vectorStatus || ''
    },
    getChunkStatusClass(chunk) {
      const status = (chunk.vectorStatus || '').toUpperCase()
      if (status === 'VECTORING' || status === 'REVECTORING' || status === 'PROCESSING') return 'kb-chunk-status-pill--processing'
      if (status === 'COMPLETED') return 'kb-chunk-status-pill--success'
      if (status === 'FAILED') return 'kb-chunk-status-pill--error'
      return 'kb-chunk-status-pill--idle'
    },
    async resegmentCurrentArticle() {
      if (!this.selectedArticle) return
      const articleId = this.selectedArticle.id
      try {
        await axios.post(`/api/chunks/article/${articleId}/resegment`)
        window.alert('已触发重新分块与向量化，请稍后在右侧查看最新分块状态')
        if (this.showChunkSidebar) {
          this.loadChunksForArticle(articleId)
        }
        this.startStatusPolling()
      } catch (e) {
        console.error('触发重新分块失败:', e)
        window.alert('触发重新分块失败，请稍后重试')
      }
    },
    openChunkEditor(chunk) {
      this.editingChunk = chunk ? { ...chunk } : null
      this.chunkEditorContent = chunk && chunk.content ? chunk.content : ''
      this.showChunkEditor = true
    },
    openChunkEditorForCreate() {
      if (!this.selectedArticle) {
        window.alert('请先选择一篇文章')
        return
      }
      this.editingChunk = null
      this.chunkEditorContent = ''
      this.showChunkEditor = true
    },
    closeChunkEditor() {
      this.showChunkEditor = false
      this.editingChunk = null
      this.chunkEditorContent = ''
    },
    async saveChunkEditor() {
      if (!this.selectedArticle) {
        window.alert('请先选择一篇文章')
        return
      }
      const content = (this.chunkEditorContent || '').trim()
      if (!content) {
        window.alert('Chunk 内容不能为空')
        return
      }
      const articleId = this.selectedArticle.id
      try {
        if (this.editingChunk && this.editingChunk.id) {
          const payload = { ...this.editingChunk, content }
          await axios.put(`/api/chunks/${this.editingChunk.id}`, payload)
        } else {
          const payload = {
            content,
            chunkIndex: this.chunks.length,
            totalChunks: this.chunks.length + 1,
            segmentStatus: 'COMPLETED',
            vectorStatus: 'PENDING'
          }
          await axios.post(`/api/chunks/article/${articleId}`, payload)
        }
        await this.loadChunksForArticle(articleId)
        this.closeChunkEditor()
        this.startStatusPolling()
      } catch (e) {
        console.error('保存 Chunk 失败:', e)
        window.alert('保存 Chunk 失败，请稍后重试')
      }
    },
    async deleteChunk(chunk) {
      if (!chunk || !chunk.id) return
      if (!window.confirm('确定要删除该 Chunk 吗？')) return
      try {
        await axios.delete(`/api/chunks/${chunk.id}`)
        if (this.selectedArticle) {
          await this.loadChunksForArticle(this.selectedArticle.id)
        }
        this.startStatusPolling()
      } catch (e) {
        console.error('删除 Chunk 失败:', e)
        window.alert('删除 Chunk 失败，请稍后重试')
      }
    },
    onChunkDragStart(chunk) {
      if (!chunk) return
      this.draggingChunkId = chunk.id
    },
    onChunkDragOver(chunk) {
      // 可根据需要添加 hover 效果，这里留空
    },
    async onChunkDrop(targetChunk) {
      if (!this.draggingChunkId || !targetChunk || this.draggingChunkId === targetChunk.id) {
        this.draggingChunkId = null
        return
      }
      const fromIndex = this.chunks.findIndex(c => c.id === this.draggingChunkId)
      const toIndex = this.chunks.findIndex(c => c.id === targetChunk.id)
      if (fromIndex === -1 || toIndex === -1) {
        this.draggingChunkId = null
        return
      }
      const moved = this.chunks.splice(fromIndex, 1)[0]
      this.chunks.splice(toIndex, 0, moved)
      this.draggingChunkId = null

      if (this.selectedArticle) {
        try {
          const orderedIds = this.chunks.map(c => c.id)
          await axios.put(`/api/chunks/article/${this.selectedArticle.id}/reorder`, orderedIds)
          await this.loadChunksForArticle(this.selectedArticle.id)
            this.startStatusPolling()
        } catch (e) {
          console.error('保存 Chunk 顺序失败:', e)
          window.alert('保存 Chunk 顺序失败，请稍后重试')
        }
      }
    }
  }
}
</script>

<style scoped>
.kb-page {
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

.kb-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.kb-title {
  font-size: 1.4rem;
  font-weight: 700;
  margin: 0;
}

.kb-subtitle {
  margin-top: 0.3rem;
  font-size: 0.85rem;
  color: #6b7280;
}

.kb-setting-btn {
  border: none;
  background: #111827;
  color: #e5e7eb;
  width: 32px;
  height: 32px;
  border-radius: 999px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  box-shadow: 0 4px 10px rgba(15, 23, 42, 0.3);
}

.kb-setting-btn:hover {
  background: #1f2937;
}

.kb-layout {
  display: grid;
  grid-template-columns: 260px minmax(0, 1fr);
  gap: 1rem;
  transition: grid-template-columns 0.22s ease;
}

.kb-layout.has-chunk {
  /* 右侧列稍加宽，并通过负边距让侧栏贴近页面右侧 */
  grid-template-columns: 260px minmax(0, 1fr) 360px;
}

.kb-sidebar {
  background: transparent;
  border-radius: 1rem;
  box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.kb-sidebar-header {
  padding: 0.7rem 0.9rem;
  background: #111827;
  color: #e5e7eb;
  font-size: 0.9rem;
  font-weight: 600;
}

.kb-sidebar-body {
  padding: 0.6rem 0.6rem 0.9rem;
  max-height: 540px;
  overflow-y: auto;
}

.kb-goal-block + .kb-goal-block {
  margin-top: 0.25rem;
}

.kb-goal-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.45rem 0.55rem;
  border-radius: 0.6rem;
  background: transparent;
  cursor: pointer;
}

.kb-goal-title {
  font-size: 0.9rem;
  font-weight: 600;
  color: #111827;
}

.kb-goal-chevron {
  font-size: 0.75rem;
  color: #6b7280;
}

.kb-task-list {
  margin-top: 0.15rem;
  padding-left: 1.1rem; /* 任务整体向右缩进，拉开与目标的层次 */
}

.kb-task-row {
  padding: 0.35rem 0.45rem;
  border-radius: 0.55rem;
  display: flex;
  align-items: center;
  cursor: pointer;
  background: transparent;
  margin-bottom: 0.2rem;
}

.kb-task-main {
  flex: 1;
}

.kb-task-actions {
  display: flex;
  align-items: center;
  gap: 0.1rem;
}

.kb-task-add {
  border: none;
  background: transparent;
  color: #9ca3af;
  font-size: 0.9rem;
  cursor: pointer;
  padding: 0 0.15rem;
}

.kb-task-add:hover {
  color: #4f46e5;
}

.kb-task-upload {
  border: none;
  background: transparent;
  color: #9ca3af;
  font-size: 0.9rem;
  cursor: pointer;
  padding: 0 0.15rem;
}

.kb-task-upload:hover {
  color: #10b981;
}

.kb-task-row.active {
  background: #e0f2fe; /* 轻微的蓝色高亮 */
}

.kb-task-title {
  font-size: 0.85rem;
  color: #111827;
}

.kb-empty-root,
.kb-empty-hint {
  margin-top: 0.5rem;
  font-size: 0.8rem;
  color: #6b7280;
}

.kb-article-sidebar {
  margin-top: 0.2rem;
  padding-left: 0.9rem;
  border-left: none;
}

.kb-article-list {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  margin-top: 0.25rem;
}

.kb-article-row {
  padding: 0.3rem 0.45rem;
  border-radius: 0.55rem;
  cursor: pointer;
  background: transparent;
}

.kb-article-row.active {
  background: #eef2ff;
}

.kb-article-title {
  font-size: 0.82rem;
  color: #111827;
}

.kb-article-meta {
  font-size: 0.7rem;
  color: #9ca3af;
  margin-top: 0.05rem;
}

.kb-editor-section {
  background: #ffffff;
  border-radius: 1rem;
  box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.15);
  padding: 0.9rem 1rem 1rem;
  display: flex;
  flex-direction: column;
}

.kb-editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.6rem;
}

.kb-editor-task {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.kb-editor-task-empty {
  font-size: 0.9rem;
  color: #9ca3af;
}

.kb-pill {
  padding: 0.1rem 0.55rem;
  border-radius: 999px;
  background: #eef2ff;
  color: #4f46e5;
  font-size: 0.75rem;
}

.kb-editor-task-title {
  font-size: 0.95rem;
  font-weight: 600;
}

.kb-editor-actions {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.icon-toggle {
  font-size: 0.8rem;
}

.icon-toggle.active {
  background: #1d4ed8;
  color: #ffffff;
}

.kb-editor-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 420px;
}

.kb-editor-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.95rem;
  color: #6b7280;
}

.kb-editor-column {
  display: flex;
  flex-direction: column;
  max-width: 100%;
  margin: 0;
}

.kb-editor-toolbar {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  margin-bottom: 0.6rem;
}

.kb-editor-title-input {
  flex: 1;
  border-radius: 0;
  border: none;
  border-bottom: none;
  padding: 0.2rem 0;
  font-size: 1.6rem;
  font-weight: 700;
  outline: none;
  background: transparent;
}

.kb-editor-textarea {
  flex: 1;
  border-radius: 0;
  border: none !important;
  border-top: 1px solid #111827;
  padding: 1.1rem 0;
  font-size: 0.95rem;
  line-height: 1.7;
  resize: none;
  min-height: 480px;
  font-family: ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  width: 100%;
  box-sizing: border-box;
  outline: none;
  background: transparent;
}

.kb-chunk-sidebar {
  background: #ffffff;
  border-radius: 1rem;
  box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.15);
  display: flex;
  flex-direction: column;
  max-height: 560px;
  position: relative;
  margin-right: -20px; /* 抵消 main-content 的 padding，使右边界紧贴页面内容区 */
}

.kb-chunk-header {
  padding: 0.7rem 0.9rem;
  background: #111827;
  color: #e5e7eb;
  font-size: 0.9rem;
  font-weight: 600;
}

.kb-chunk-body {
  padding: 0.6rem 0.7rem 0.9rem;
  overflow-y: auto;
}

.kb-chunk-empty {
  font-size: 0.85rem;
  color: #6b7280;
  padding: 1rem 0.5rem;
  text-align: center;
}

.kb-chunk-fab {
  position: fixed;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 72px;
  border-radius: 999px 0 0 999px;
  border: none;
  background: #111827;
  color: #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.4);
  z-index: 40;
}

.kb-chunk-icon {
  width: 16px;
  height: 16px;
  border-radius: 3px;
  border: 2px solid currentColor;
  box-sizing: border-box;
  position: relative;
}

.kb-chunk-icon::after {
  content: '';
  position: absolute;
  top: 0;
  right: -3px;
  width: 4px;
  height: 100%;
  background: currentColor;
}

.kb-chunk-fab-inner {
  position: absolute;
  /* 浮标刚好“贴”在侧栏左边，而不是压进白色区域 */
  left: -40px;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 72px;
  border-radius: 999px 0 0 999px;
  border: none;
  background: #1d4ed8;
  color: #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.4);
}

/* Chunk 侧栏展开 / 收起动画（仅淡入淡出，配合列宽动画更顺滑） */
.kb-chunk-fade-enter-active,
.kb-chunk-fade-leave-active {
  transition: opacity 0.18s ease;
}
.kb-chunk-fade-enter-from,
.kb-chunk-fade-leave-to {
  opacity: 0;
}
.kb-chunk-fade-enter-to,
.kb-chunk-fade-leave-from {
  opacity: 1;
}

.kb-chunk-card {
  border-radius: 0.75rem;
  border: 1px solid #e5e7eb;
  padding: 0.45rem 0.55rem;
  font-size: 0.8rem;
  margin-bottom: 0.45rem;
  position: relative;
  cursor: pointer;
}

.kb-chunk-title {
  font-weight: 600;
  color: #111827;
  margin-bottom: 0.2rem;
}

.kb-chunk-content {
  color: #4b5563;
  line-height: 1.4;
  max-height: 4.2em; /* 约 3 行内容，多余部分省略 */
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.kb-status-pill {
  display: inline-flex;
  align-items: center;
  padding: 0.1rem 0.55rem;
  margin-left: 0.4rem;
  border-radius: 999px;
  font-size: 0.7rem;
  border: 1px solid transparent;
}

.kb-status-pill--idle {
  background-color: #f3f4f6;
  color: #6b7280;
  border-color: #e5e7eb;
}

.kb-status-pill--processing {
  background-color: #eff6ff;
  color: #1d4ed8;
  border-color: #bfdbfe;
}

.kb-status-pill--success {
  background-color: #ecfdf3;
  color: #15803d;
  border-color: #bbf7d0;
}

.kb-status-pill--warning {
  background-color: #fffbeb;
  color: #b45309;
  border-color: #fed7aa;
}

.kb-status-pill--error {
  background-color: #fef2f2;
  color: #b91c1c;
  border-color: #fecaca;
}

.kb-chunk-status-pill {
  margin-left: 0.35rem;
  padding: 0.05rem 0.45rem;
  border-radius: 999px;
  font-size: 0.65rem;
  border: 1px solid transparent;
}

.kb-chunk-status-pill--idle {
  background-color: #f3f4f6;
  color: #6b7280;
  border-color: #e5e7eb;
}

.kb-chunk-status-pill--processing {
  background-color: #eff6ff;
  color: #1d4ed8;
  border-color: #bfdbfe;
}

.kb-chunk-status-pill--success {
  background-color: #ecfdf3;
  color: #15803d;
  border-color: #bbf7d0;
}

.kb-chunk-status-pill--error {
  background-color: #fef2f2;
  color: #b91c1c;
  border-color: #fecaca;
}

.kb-chunk-header-actions {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.kb-chunk-delete {
  position: absolute;
  top: 4px;
  right: 6px;
  border: none;
  background: transparent;
  color: #9ca3af;
  cursor: pointer;
  font-size: 0.8rem;
}

.chunk-editor-textarea {
  width: 100%;
  min-height: 260px;
  border-radius: 0.75rem;
  border: 1px solid #e5e7eb;
  padding: 0.75rem 0.85rem;
  resize: vertical;
  font-size: 0.9rem;
  line-height: 1.6;
  box-sizing: border-box;
}

.btn-primary,
.btn-secondary {
  border-radius: 999px;
  padding: 0.35rem 0.9rem;
  font-size: 0.85rem;
  font-weight: 500;
  border: none;
  cursor: pointer;
}

.btn-primary {
  background: #2563eb;
  color: #fff;
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: #e5e7eb;
  color: #374151;
}

.btn-secondary:hover {
  background: #d1d5db;
}

.kb-upload-hint {
  font-size: 0.85rem;
  color: #4b5563;
  margin-bottom: 1rem;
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
  width: 520px;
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
  padding: 1rem;
  max-height: 70vh;
  overflow-y: auto;
}

.add-task-footer {
  padding: 0.75rem 1rem;
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  border-top: 1px solid #e5e7eb;
}

@media (max-width: 1100px) {
  .kb-layout {
    grid-template-columns: 220px minmax(0, 1fr);
  }

  .kb-chunk-sidebar {
    display: none;
  }
}
</style>


