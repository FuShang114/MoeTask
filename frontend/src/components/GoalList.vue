<template>
  <div class="goal-list">
    <div class="goal-header">
      <h2>Your Goals</h2>
      <button @click="showAddModal = true" class="add-btn">Add New Goal</button>
    </div>

    <div v-if="goals.length === 0" class="no-goals">No goals yet. Set your first goal!</div>

    <div v-else>
      <div v-for="goal in goals" :key="goal.id" class="goal-item">
        <div class="goal-content">
          <div class="goal-header">
            <h3 class="goal-title" @click="openTopology(goal)">{{ goal.title }}</h3>
            <div class="goal-actions">
              <button @click="openTopology(goal)" class="topology-btn">Topology</button>
              <button @click="editGoal(goal)" class="edit-btn">Edit</button>
              <button @click="deleteGoal(goal.id)" class="delete-btn">Delete</button>
            </div>
          </div>
          <p v-if="goal.description" class="goal-description">{{ goal.description }}</p>
          <div class="goal-meta">
            <div class="goal-timeframe">
              <span>Start: {{ formatDate(goal.startDate) }}</span>
              <span>End: {{ formatDate(goal.endDate) }}</span>
            </div>
            <div class="goal-task-count">{{ getGoalTaskCount(goal.id) }} tasks</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Add/Edit Goal Modal -->
    <div v-if="showAddModal || showEditModal" class="modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ showEditModal ? 'Edit Goal' : 'Add New Goal' }}</h3>
          <button @click="closeModal" class="close-btn">&times;</button>
        </div>
        <form @submit.prevent="saveGoal">
          <div class="form-group">
            <label for="title">Title</label>
            <input type="text" id="title" v-model="currentGoal.title" required>
          </div>
          <div class="form-group">
            <label for="description">Description (optional)</label>
            <textarea id="description" v-model="currentGoal.description" rows="3"></textarea>
          </div>
          <div class="form-group">
            <label for="startDate">Start Date</label>
            <input type="datetime-local" id="startDate" v-model="currentGoal.startDate" required>
          </div>
          <div class="form-group">
            <label for="endDate">End Date (optional)</label>
            <input type="datetime-local" id="endDate" v-model="currentGoal.endDate">
          </div>
          <button type="submit" class="submit-btn">{{ showEditModal ? 'Update Goal' : 'Add Goal' }}</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'GoalList',
  data() {
    return {
      goals: [],
      tasks: [],
      user: null,
      showAddModal: false,
      showEditModal: false,
      currentGoal: {
        id: null,
        title: '',
        description: '',
        startDate: '',
        endDate: '',
        userId: null
      }
    }
  },
  mounted() {
    this.loadUser()
    if (this.user) {
      this.loadGoals()
      this.loadTasks()
    }
  },
  methods: {
    loadUser() {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        this.user = JSON.parse(userStr)
      }
    },
    async loadGoals() {
      try {
        const response = await fetch(`http://localhost:8080/api/goals/user/${this.user.id}`)
        if (response.ok) {
          this.goals = await response.json()
        }
      } catch (err) {
        console.error('Error loading goals:', err)
      }
    },
    async loadTasks() {
      try {
        const response = await fetch(`http://localhost:8080/api/tasks/user/${this.user.id}`)
        if (response.ok) {
          this.tasks = await response.json()
        }
      } catch (err) {
        console.error('Error loading tasks:', err)
      }
    },
    editGoal(goal) {
      this.currentGoal = { ...goal }
      // Convert LocalDateTime to ISO string for datetime-local input
      if (goal.startDate) {
        this.currentGoal.startDate = goal.startDate.replace('T', ' ')
      }
      if (goal.endDate) {
        this.currentGoal.endDate = goal.endDate.replace('T', ' ')
      }
      this.showEditModal = true
    },
    closeModal() {
      this.showAddModal = false
      this.showEditModal = false
      this.resetCurrentGoal()
    },
    resetCurrentGoal() {
      this.currentGoal = {
        id: null,
        title: '',
        description: '',
        startDate: '',
        endDate: '',
        userId: this.user.id
      }
    },
    async saveGoal() {
      try {
        const goalData = { ...this.currentGoal }
        goalData.userId = this.user.id

        let response
        if (this.showEditModal) {
          response = await fetch(`http://localhost:8080/api/goals/${goalData.id}`, {
            method: 'PUT',
            headers: {
              'Content-Type': 'application/json'
            },
            body: JSON.stringify(goalData)
          })
        } else {
          response = await fetch('http://localhost:8080/api/goals', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json'
            },
            body: JSON.stringify(goalData)
          })
        }

        if (response.ok) {
          this.closeModal()
          this.loadGoals()
        }
      } catch (err) {
        console.error('Error saving goal:', err)
      }
    },
    async deleteGoal(goalId) {
      if (confirm('Are you sure you want to delete this goal?')) {
        try {
          const response = await fetch(`http://localhost:8080/api/goals/${goalId}`, {
            method: 'DELETE'
          })
          if (response.ok) {
            this.loadGoals()
            this.loadTasks()
          }
        } catch (err) {
          console.error('Error deleting goal:', err)
        }
      }
    },
    openTopology(goal) {
      this.$router.push(`/goals/${goal.id}/topology`)
    },
    getGoalTaskCount(goalId) {
      // 后端返回的任务对象以 goalId 字段关联目标
      return this.tasks.filter(task => task.goalId === goalId).length
    },
    formatDate(dateString) {
      if (!dateString) return 'Not set'
      const date = new Date(dateString)
      return date.toLocaleDateString()
    }
  }
}
</script>

<style scoped>
.goal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.no-goals {
  text-align: center;
  padding: 2rem;
  color: #999;
  font-size: 1.2rem;
}

.goal-item {
  margin-bottom: 1rem;
  border-radius: 8px;
  padding: 1rem;
  background: #f9f9f9;
}

.goal-description {
  color: #666;
  margin: 0.5rem 0;
}

.goal-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 1rem;
  font-size: 0.9rem;
  color: #777;
}

.goal-timeframe {
  display: flex;
  gap: 1rem;
}

.goal-task-count {
  background: #3498db;
  color: #fff;
  padding: 0.25rem 0.5rem;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: bold;
}

.topology-btn {
  padding: 0.25rem 0.6rem;
  border-radius: 12px;
  border: 1px solid #2563eb;
  background: #fff;
  color: #2563eb;
  font-size: 0.8rem;
  cursor: pointer;
  margin-right: 0.5rem;
}

.topology-btn:hover {
  background: #eff6ff;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: #fff;
  padding: 2rem;
  border-radius: 10px;
  width: 90%;
  max-width: 500px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #999;
}

.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 1rem;
  resize: vertical;
  min-height: 80px;
}
</style>
