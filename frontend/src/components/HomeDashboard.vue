<template>
  <div class="dashboard">
    <!-- 欢迎区域 -->
    <section class="section mb-large">
      <div class="section-header">
        <div>
          <h2 class="headline">
            {{ greeting }}，<span class="headline-accent">{{ userName }}</span> 👋
          </h2>
          <p class="subtitle">
            今天是
            <span class="subtitle-accent">{{ currentDate }}</span>，你有
            <span class="subtitle-accent">{{ pendingTasksCount }}</span> 个待完成任务
          </p>
        </div>
        <button class="primary-btn" @click="$router.push('/tasks')">
          <i class="fa fa-plus mr-8"></i> 添加新任务
        </button>
      </div>

      <!-- 统计卡片 -->
      <div class="card-grid mb-medium">
        <div class="stat-card card-hover">
          <div class="stat-header">
            <h3>待完成任务</h3>
            <span class="pill pill-primary">进行中</span>
          </div>
          <p class="stat-number">{{ pendingTasksCount }}</p>
        </div>

        <div class="stat-card card-hover">
          <div class="stat-header">
            <h3>已完成任务</h3>
            <span class="pill pill-success">已完成</span>
          </div>
          <p class="stat-number">{{ completedTasksCount }}</p>
        </div>

        <div class="stat-card card-hover">
          <div class="stat-header">
            <h3>完成率</h3>
            <span class="pill pill-secondary">统计</span>
          </div>
          <p class="stat-number">{{ completionRate }}%</p>
        </div>
      </div>
    </section>

    <!-- 今日任务 -->
    <section class="section mb-large">
      <div class="section-header">
        <h3 class="section-title">
          <i class="fa fa-calendar-check-o mr-8 text-primary"></i>
          今日任务
        </h3>
        <div class="section-actions">
          <button class="ghost-btn">
            <i class="fa fa-filter mr-4"></i> 筛选
          </button>
          <button class="ghost-btn">
            <i class="fa fa-sort mr-4"></i> 排序
          </button>
        </div>
      </div>

      <div class="card task-list-card">
        <div class="task-list-scroll">
          <div
            v-for="task in todayTasks"
            :key="task.id"
            class="task-item"
            :class="{ completed: task.status === 'COMPLETED' }"
          >
            <div class="task-main">
              <input
                type="checkbox"
                class="task-checkbox"
                :checked="task.status === 'COMPLETED'"
                @change="toggleTaskComplete(task)"
              />
              <div>
                <p class="task-title-text">
                  {{ task.title }}
                </p>
                <p class="task-meta">
                  <span v-if="task.deadline">截止时间: {{ formatDate(task.deadline) }}</span>
                  <span v-else>暂无截止时间</span>
                </p>
              </div>
            </div>
            <div class="task-actions">
              <button class="icon-btn" @click="$router.push('/tasks')">
                <i class="fa fa-pencil"></i>
              </button>
              <button class="icon-btn danger" @click="deleteTask(task.id)">
                <i class="fa fa-trash"></i>
              </button>
            </div>
          </div>

          <div v-if="todayTasks.length === 0" class="empty-state">
            <i class="fa fa-calendar-o empty-icon"></i>
            <p>今天还没有任务，去任务页添加一个吧～</p>
          </div>
        </div>

        <button
          v-if="todayTasks.length > 5"
          class="view-more-btn"
          @click="$router.push('/tasks')"
        >
          查看全部任务
          <i class="fa fa-chevron-right ml-4"></i>
        </button>
      </div>
    </section>

    <!-- 图表区域（使用静态数据，主要展示风格） -->
    <section class="section mb-large">
      <h3 class="section-title">
        <i class="fa fa-line-chart mr-8 text-primary"></i>
        任务完成统计
      </h3>
      <div class="chart-grid">
        <div class="card card-hover">
          <h4 class="chart-title">本周任务完成情况</h4>
          <canvas id="weekly-chart" height="220"></canvas>
        </div>
        <div class="card card-hover">
          <h4 class="chart-title">任务类型分布</h4>
          <canvas id="category-chart" height="220"></canvas>
        </div>
      </div>
    </section>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-inner">
        <div class="footer-col">
          <h4 class="footer-title">
            <i class="fa fa-tasks mr-8"></i> 智能任务助手
          </h4>
          <p class="footer-text">让任务管理更简单，让工作效率更高。</p>
        </div>
        <div class="footer-col">
          <h4 class="footer-title">快速链接</h4>
          <ul class="footer-list">
            <li><router-link to="/" class="footer-link">首页</router-link></li>
            <li><router-link to="/tasks" class="footer-link">任务管理</router-link></li>
            <li><router-link to="/goals" class="footer-link">目标管理</router-link></li>
            <li><router-link to="/upload" class="footer-link">文件上传</router-link></li>
          </ul>
        </div>
        <div class="footer-col">
          <h4 class="footer-title">联系我们</h4>
          <ul class="footer-list">
            <li class="footer-text"><i class="fa fa-envelope mr-8"></i> support@loopmemo.com</li>
            <li class="footer-text"><i class="fa fa-map-marker mr-8"></i> 北京 · 朝阳区</li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        © 2025 智能任务助手 版权所有
      </div>
    </footer>
  </div>
</template>

<script>
import axios from 'axios'
import Chart from 'chart.js/auto'

export default {
  name: 'HomeDashboard',
  data() {
    return {
      userName: '用户',
      currentDate: '',
      tasks: [],
      todayTasks: [],
      pendingTasksCount: 0,
      completedTasksCount: 0,
      completionRate: 0,
      weeklyChart: null,
      categoryChart: null
    }
  },
  computed: {
    greeting() {
      const hour = new Date().getHours()
      if (hour < 6) return '凌晨好'
      if (hour < 12) return '早上好'
      if (hour < 14) return '中午好'
      if (hour < 18) return '下午好'
      return '晚上好'
    }
  },
  mounted() {
    this.initUser()
    this.initDate()
    this.loadTasks()
    this.initCharts()
  },
  methods: {
    initUser() {
      try {
        const stored = localStorage.getItem('user')
        if (stored) {
          const user = JSON.parse(stored)
          this.userName = user.username || '用户'
        }
      } catch (e) {
        console.error('Failed to parse user info', e)
      }
    },
    initDate() {
      const now = new Date()
      const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
      this.currentDate = now.toLocaleDateString('zh-CN', options)
    },
    async loadTasks() {
      try {
        const stored = localStorage.getItem('user')
        if (!stored) return
        const user = JSON.parse(stored)
        const userId = user.id
        if (!userId) return

        const resp = await axios.get(`/api/tasks/user/${userId}`)
        this.tasks = resp.data || []

        const today = new Date()
        today.setHours(0, 0, 0, 0)
        const tomorrow = new Date(today)
        tomorrow.setDate(tomorrow.getDate() + 1)

        this.todayTasks = this.tasks.filter(task => {
          if (!task.scheduledTime) return false
          const t = new Date(task.scheduledTime)
          return t >= today && t < tomorrow
        })

        this.pendingTasksCount = this.tasks.filter(t => t.status === 'PENDING').length
        this.completedTasksCount = this.tasks.filter(t => t.status === 'COMPLETED').length
        const total = this.pendingTasksCount + this.completedTasksCount
        this.completionRate = total > 0 ? Math.round((this.completedTasksCount / total) * 100) : 0
      } catch (e) {
        console.error('加载任务失败:', e)
      }
    },
    async toggleTaskComplete(task) {
      try {
        const newStatus = task.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED'
        await axios.put(`/api/tasks/${task.id}`, { ...task, status: newStatus })
        task.status = newStatus
        this.loadTasks()
      } catch (e) {
        console.error('更新任务状态失败:', e)
      }
    },
    async deleteTask(id) {
      if (!confirm('确定要删除这个任务吗？')) return
      try {
        await axios.delete(`/api/tasks/${id}`)
        this.loadTasks()
      } catch (e) {
        console.error('删除任务失败:', e)
      }
    },
    formatDate(dateString) {
      if (!dateString) return ''
      const d = new Date(dateString)
      return d.toLocaleString('zh-CN', {
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    initCharts() {
      this.$nextTick(() => {
        const weeklyCanvas = document.getElementById('weekly-chart')
        if (weeklyCanvas) {
          this.weeklyChart = new Chart(weeklyCanvas.getContext('2d'), {
            type: 'line',
            data: {
              labels: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
              datasets: [
                {
                  label: '完成任务数',
                  data: [3, 5, 4, 6, 8, 7, 12],
                  borderColor: '#6366F1',
                  backgroundColor: 'rgba(99, 102, 241, 0.1)',
                  fill: true,
                  tension: 0.4
                }
              ]
            },
            options: {
              responsive: true,
              plugins: {
                legend: { position: 'top' }
              },
              scales: {
                y: {
                  beginAtZero: true,
                  grid: { color: 'rgba(0,0,0,0.05)' }
                },
                x: {
                  grid: { display: false }
                }
              }
            }
          })
        }

        const categoryCanvas = document.getElementById('category-chart')
        if (categoryCanvas) {
          this.categoryChart = new Chart(categoryCanvas.getContext('2d'), {
            type: 'doughnut',
            data: {
              labels: ['开发', '文档', '会议', '沟通', '测试'],
              datasets: [
                {
                  data: [35, 20, 15, 25, 5],
                  backgroundColor: ['#6366F1', '#8B5CF6', '#EC4899', '#10B981', '#F59E0B'],
                  borderWidth: 0
                }
              ]
            },
            options: {
              responsive: true,
              plugins: {
                legend: { position: 'right' }
              },
              cutout: '60%'
            }
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.dashboard {
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  color: #1f2933;
}

.section {
  margin-bottom: 2.5rem;
}

.mb-large {
  margin-bottom: 3rem;
}

.mb-medium {
  margin-bottom: 2rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.headline {
  font-size: clamp(1.5rem, 3vw, 2.5rem);
  font-weight: 700;
  color: #111827;
  margin-bottom: 0.5rem;
}

.headline-accent {
  color: #2563eb;
}

.subtitle {
  font-size: 1.05rem;
  color: #4b5563;
}

.subtitle-accent {
  color: #2563eb;
  font-weight: 600;
}

.primary-btn {
  display: inline-flex;
  align-items: center;
  padding: 0.6rem 1.2rem;
  border-radius: 0.6rem;
  border: none;
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  color: #fff;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 10px 25px -5px rgba(37, 99, 235, 0.3);
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.primary-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 16px 30px -6px rgba(99, 102, 241, 0.4);
}

.mr-4 {
  margin-right: 0.25rem;
}

.mr-8 {
  margin-right: 0.5rem;
}

.ml-4 {
  margin-left: 0.25rem;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.25rem;
}

.stat-card {
  background: #ffffff;
  border-radius: 1rem;
  padding: 1.5rem;
  box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.12),
    0 8px 10px -6px rgba(15, 23, 42, 0.06);
}

.card-hover {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.card-hover:hover {
  transform: translateY(-5px);
  box-shadow: 0 18px 30px -8px rgba(99, 102, 241, 0.25);
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.stat-header h3 {
  margin: 0;
  font-size: 0.95rem;
  color: #4b5563;
}

.pill {
  padding: 0.25rem 0.75rem;
  border-radius: 999px;
  font-size: 0.75rem;
}

.pill-primary {
  background: rgba(37, 99, 235, 0.08);
  color: #2563eb;
}

.pill-success {
  background: rgba(16, 185, 129, 0.08);
  color: #10b981;
}

.pill-secondary {
  background: rgba(30, 64, 175, 0.08);
  color: #1d4ed8;
}

.stat-number {
  font-size: 2.2rem;
  font-weight: 700;
  color: #111827;
  margin: 0.25rem 0 0;
}

.section-title {
  font-size: 1.3rem;
  font-weight: 700;
  margin-bottom: 1rem;
  display: flex;
  align-items: center;
}

.section-actions {
  display: flex;
  gap: 0.5rem;
}

.ghost-btn {
  border-radius: 0.5rem;
  border: 1px solid #e5e7eb;
  padding: 0.4rem 0.8rem;
  font-size: 0.85rem;
  background: #fff;
  color: #4b5563;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
}

.ghost-btn:hover {
  background: #f9fafb;
}

.card {
  background: #fff;
  border-radius: 1rem;
  box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.15);
}

.task-list-card {
  padding: 1rem 1.5rem 1.25rem;
}

.task-list-scroll {
  max-height: 360px;
  overflow-y: auto;
}

.task-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.9rem 0.25rem;
  border-bottom: 1px solid #e5e7eb;
  transition: background-color 0.15s ease;
}

.task-item:last-child {
  border-bottom: none;
}

.task-item:hover {
  background-color: rgba(37, 99, 235, 0.03);
}

.task-item.completed {
  opacity: 0.75;
}

.task-main {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.task-checkbox {
  width: 18px;
  height: 18px;
}

.task-title-text {
  margin: 0;
  font-weight: 500;
  color: #111827;
}

.task-meta {
  margin: 0.25rem 0 0;
  font-size: 0.85rem;
  color: #6b7280;
}

.task-actions {
  display: flex;
  gap: 0.25rem;
}

.icon-btn {
  border: none;
  background: transparent;
  cursor: pointer;
  color: #9ca3af;
  padding: 0.25rem;
  border-radius: 0.35rem;
}

.icon-btn:hover {
  color: #2563eb;
  background: rgba(37, 99, 235, 0.06);
}

.icon-btn.danger:hover {
  color: #ef4444;
  background: rgba(239, 68, 68, 0.06);
}

.empty-state {
  text-align: center;
  padding: 2rem 0;
  color: #6b7280;
}

.empty-icon {
  font-size: 2.5rem;
  color: #d1d5db;
  margin-bottom: 0.5rem;
}

.view-more-btn {
  width: 100%;
  margin-top: 1rem;
  border: none;
  background: transparent;
  color: #2563eb;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  justify-content: center;
  align-items: center;
}

.text-primary {
  color: #2563eb;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 1.5rem;
}

.chart-title {
  margin: 0 0 1rem;
  font-size: 1rem;
  color: #374151;
}

.footer {
  background: #111827;
  color: #e5e7eb;
  padding: 2.5rem 1.5rem 1.75rem;
  margin-top: 1rem;
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.5rem;
}

.footer-title {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 0.75rem;
  display: flex;
  align-items: center;
}

.footer-text {
  font-size: 0.9rem;
  color: #9ca3af;
  margin: 0.2rem 0;
}

.footer-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-link {
  display: inline-block;
  font-size: 0.9rem;
  color: #9ca3af;
  text-decoration: none;
  padding: 0.15rem 0;
}

.footer-link:hover {
  color: #e5e7eb;
}

.footer-bottom {
  margin-top: 1.5rem;
  text-align: center;
  font-size: 0.8rem;
  color: #6b7280;
}

@media (max-width: 768px) {
  .section-header {
    align-items: flex-start;
  }
}
</style>


