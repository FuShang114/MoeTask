<template>
  <div class="task-list">
    <div class="task-header">
      <h2>任务管理</h2>
      <button @click="showAddModal = true" class="add-btn">添加新任务</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="tasks.length === 0" class="no-tasks">还没有任务，添加你的第一个任务吧！</div>

    <div v-else class="task-items">
      <div
        v-for="task in tasks"
        :key="task.id"
        class="task-item"
        :class="{ completed: task.status === 'COMPLETED' }"
      >
              <div class="task-content">
          <div class="task-title-row">
            <h3
              :class="{ completed: task.status === 'COMPLETED' }"
              class="task-title"
              @click="openTaskTopology(task)"
              :title="task.goalId ? '查看该任务所属目标的拓扑图' : ''"
                  >
              {{ task.title }}
            </h3>
                  <div class="task-actions">
              <button @click="toggleComplete(task)" class="complete-btn" :title="task.status === 'COMPLETED' ? '标记为未完成' : '标记为完成'">
                {{ task.status === 'COMPLETED' ? '✅' : '⭕' }}
              </button>
              <button @click="editTask(task)" class="edit-btn" title="编辑任务">✏️</button>
              <button @click="deleteTask(task.id)" class="delete-btn" title="删除任务">🗑️</button>
            </div>
          </div>
          <p v-if="task.description" class="task-description">{{ task.description }}</p>
          <div class="task-meta">
            <span v-if="task.scheduledTime" class="task-time">计划时间: {{ formatDate(task.scheduledTime) }}</span>
            <span v-if="task.deadline" class="task-deadline">截止时间: {{ formatDate(task.deadline) }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 添加任务模态框 -->
    <div v-if="showAddModal" class="modal" @click.self="showAddModal = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ editingTask ? '编辑任务' : '添加新任务' }}</h3>
          <button @click="showAddModal = false" class="close-btn">×</button>
        </div>
        <form @submit.prevent="saveTask">
          <div class="form-group">
            <label>任务标题</label>
            <input v-model="taskForm.title" type="text" required placeholder="请输入任务标题">
          </div>
          <div class="form-group">
            <label>任务描述</label>
            <textarea v-model="taskForm.description" placeholder="请输入任务描述"></textarea>
          </div>
          <div class="form-row">
          <div class="form-group">
              <label>计划时间</label>
              <input v-model="taskForm.scheduledTime" type="datetime-local">
          </div>
          <div class="form-group">
              <label>截止时间</label>
              <input v-model="taskForm.deadline" type="datetime-local">
        </div>
          </div>
          <div class="form-actions">
            <button type="button" @click="showAddModal = false" class="cancel-btn">取消</button>
            <button type="submit" class="submit-btn">{{ editingTask ? '更新' : '添加' }}</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'TaskList',
  data() {
    return {
      tasks: [],
      loading: false,
      showAddModal: false,
      editingTask: null,
      taskForm: {
        title: '',
        description: '',
        scheduledTime: '',
        deadline: ''
      }
    }
  },
  mounted() {
    this.loadTasks()
  },
  methods: {
    async loadTasks() {
      this.loading = true
      try {
        const user = JSON.parse(localStorage.getItem('user'))
        if (!user) return

        const response = await axios.get(`/api/tasks/user/${user.id}`)
        this.tasks = response.data
      } catch (error) {
        console.error('Failed to load tasks:', error)
      } finally {
        this.loading = false
      }
    },

    async toggleComplete(task) {
      try {
        const newStatus = task.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED'
        await axios.put(`/api/tasks/${task.id}`, {
          ...task,
          status: newStatus
        })
        task.status = newStatus
      } catch (error) {
        console.error('Failed to update task:', error)
      }
    },

    editTask(task) {
      this.editingTask = task
      this.taskForm = {
        title: task.title,
        description: task.description || '',
        scheduledTime: task.scheduledTime ? task.scheduledTime.slice(0, 16) : '',
        deadline: task.deadline ? task.deadline.slice(0, 16) : ''
      }
      this.showAddModal = true
    },

    async deleteTask(taskId) {
      if (confirm('确定要删除这个任务吗？')) {
        try {
          await axios.delete(`/api/tasks/${taskId}`)
          this.tasks = this.tasks.filter(task => task.id !== taskId)
        } catch (error) {
          console.error('Failed to delete task:', error)
        }
      }
    },

    async saveTask() {
      try {
        const user = JSON.parse(localStorage.getItem('user'))
        if (!user) return

        const taskData = {
          ...this.taskForm,
          userId: user.id
        }

        if (this.editingTask) {
          await axios.put(`/api/tasks/${this.editingTask.id}`, {
            ...this.editingTask,
            ...taskData
          })
        } else {
          await axios.post('/api/tasks', taskData)
        }

        this.showAddModal = false
        this.resetForm()
          this.loadTasks()
      } catch (error) {
        console.error('Failed to save task:', error)
      }
    },

    resetForm() {
      this.taskForm = {
        title: '',
        description: '',
        scheduledTime: '',
        deadline: ''
      }
      this.editingTask = null
    },

    openTaskTopology(task) {
      if (!task.goalId) {
        return
      }
      this.$router.push({
        path: `/goals/${task.goalId}/topology`,
        query: { taskId: task.id }
      })
    },

    formatDate(dateString) {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN', {
          year: 'numeric', 
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit', 
        minute: '2-digit'
      })
    }
  }
}
</script>

<style scoped>
.task-list {
  max-width: 800px;
  margin: 0 auto;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.task-header h2 {
  font-size: 1.5rem;
  font-weight: bold;
  color: #333;
}

.add-btn {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 5px;
  cursor: pointer;
  font-weight: 500;
}

.add-btn:hover {
  opacity: 0.9;
}

.loading, .no-tasks {
  text-align: center;
  padding: 2rem;
  color: #666;
}

.task-items {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.task-item {
  background: white;
  border-radius: 8px;
  padding: 1rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  border-left: 4px solid #667eea;
}

.task-item.completed {
  opacity: 0.7;
  border-left-color: #2ecc71;
}

.task-title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0.5rem;
}

.task-title {
  font-size: 1.1rem;
  font-weight: 600;
  margin: 0;
  flex: 1;
}

.task-title.completed {
  text-decoration: line-through;
  color: #999;
}

.task-actions {
  display: flex;
  gap: 0.5rem;
  margin-left: 1rem;
}

.complete-btn, .edit-btn, .delete-btn {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 1.2rem;
  padding: 0.25rem;
  border-radius: 3px;
}

.complete-btn:hover {
  background: rgba(46, 204, 113, 0.1);
}

.edit-btn:hover {
  background: rgba(52, 152, 219, 0.1);
}

.delete-btn:hover {
  background: rgba(231, 76, 60, 0.1);
}

.task-description {
  color: #666;
  margin-bottom: 0.5rem;
  line-height: 1.4;
}

.task-meta {
  display: flex;
  gap: 1rem;
  font-size: 0.9rem;
  color: #888;
}

.task-time, .task-deadline {
  background: rgba(102, 126, 234, 0.1);
  padding: 0.25rem 0.5rem;
  border-radius: 3px;
}

/* 模态框样式 */
.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  padding: 0;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #666;
}

.close-btn:hover {
  color: #333;
}

form {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #333;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.form-group textarea {
  resize: vertical;
  min-height: 80px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  margin-top: 1.5rem;
}

.cancel-btn {
  background: #f8f9fa;
  color: #666;
  border: 1px solid #ddd;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
}

.cancel-btn:hover {
  background: #e9ecef;
}

.submit-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
}

.submit-btn:hover {
  opacity: 0.9;
}
</style>