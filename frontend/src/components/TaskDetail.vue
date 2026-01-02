<template>
  <div class="task-detail-container">
    <div class="detail-header">
      <h2>{{ formatDate(displayDate) }} 的所有任务</h2>
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
    </div>
    <div class="task-list">
      <div v-for="task in tasks" :key="task.id" class="task-item">
        <div class="task-content">
          <h3 class="task-title">{{ task.title }}</h3>
          <p class="task-description">{{ task.description }}</p>
          <div class="task-meta">
            <span class="task-time">{{ formatTime(task.scheduledTime) }}</span>
            <span class="task-status" :class="{'completed': task.status === 'COMPLETED'}">
              {{ task.status === 'COMPLETED' ? '已完成' : '未完成' }}
            </span>
          </div>
          <div v-if="task.goal" class="task-goal">
            <span class="goal-label">目标:</span>
            <span class="goal-name">{{ task.goal.title }}</span>
          </div>
        </div>
        <div class="task-actions">
          <button class="action-btn" @click="toggleComplete(task)" :title="task.status === 'COMPLETED' ? '标记为未完成' : '标记为完成'">
            {{ task.status === 'COMPLETED' ? '✓' : '□' }}
          </button>
          <button class="action-btn" @click="editTask(task)" title="编辑任务">
            ✏️
          </button>
          <button class="action-btn delete" @click="deleteTask(task)" title="删除任务">
            🗑️
          </button>
          <button v-if="!task.goal" class="action-btn" @click="addToGoal(task)" title="添加到目标">
            🎯
          </button>
        </div>
      </div>
      <div v-if="tasks.length === 0" class="no-tasks">
        <p>该日期没有任务</p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';

export default {
  name: 'TaskDetail',
  setup() {
    const route = useRoute();
    const router = useRouter();
    const tasks = ref([]);
    const displayDate = ref('');
    const user = ref(null);

    const goBack = () => {
      router.go(-1);
    };

    const formatDate = (dateString) => {
      if (!dateString) return '';
      const date = new Date(dateString);
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        weekday: 'long'
      });
    };

    const formatTime = (dateString) => {
      if (!dateString) return '';
      const date = new Date(dateString);
      return date.toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit'
      });
    };

    const loadUser = () => {
      const userStr = localStorage.getItem('user');
      if (userStr) {
        user.value = JSON.parse(userStr);
      } else {
        router.push('/login');
      }
    };

    const loadTasks = async () => {
      const date = route.params.date;
      displayDate.value = date;
      
      try {
        if (!user.value) {
          loadUser();
          if (!user.value) return;
        }

        const response = await fetch(`/api/tasks/user/${user.value.id}/date/${date}`);

        if (response.ok) {
          const data = await response.json();
          tasks.value = data;
        } else {
          console.error('Failed to load tasks:', response.status);
        }
      } catch (error) {
        console.error('Error loading tasks:', error);
      }
    };

    const toggleComplete = async (task) => {
      try {
        const newStatus = task.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED';
        const taskData = { ...task, status: newStatus };
        const response = await fetch(`/api/tasks/${task.id}`, {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(taskData)
        });

        if (response.ok) {
          task.status = newStatus;
        } else {
          console.error('Failed to toggle task completion:', response.status);
        }
      } catch (error) {
        console.error('Error toggling task completion:', error);
      }
    };

    const editTask = (task) => {
      console.log('Edit task:', task);
    };

    const deleteTask = async (task) => {
      if (!confirm('确定要删除这个任务吗？')) return;
      
      try {
        const response = await fetch(`/api/tasks/${task.id}`, {
          method: 'DELETE'
        });

        if (response.ok) {
          tasks.value = tasks.value.filter(t => t.id !== task.id);
        } else {
          console.error('Failed to delete task:', response.status);
        }
      } catch (error) {
        console.error('Error deleting task:', error);
      }
    };

    const addToGoal = (task) => {
      console.log('Add to goal:', task);
    };

    onMounted(() => {
      loadTasks();
    });

    return {
      tasks,
      displayDate,
      formatDate,
      formatTime,
      goBack,
      toggleComplete,
      editTask,
      deleteTask,
      addToGoal
    };
  }
};
</script>

<style scoped>
.task-detail-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 2px solid #e0e0e0;
}

.detail-header h2 {
  margin: 0;
  color: #333;
  font-size: 1.8rem;
}

.back-btn {
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.back-btn:hover {
  background-color: #45a049;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.task-item {
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  transition: all 0.3s ease;
}

.task-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.15);
}

.task-content {
  flex: 1;
  margin-right: 20px;
}

.task-title {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 1.3rem;
}

.task-description {
  margin: 0 0 15px 0;
  color: #666;
  line-height: 1.5;
}

.task-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
  font-size: 0.9rem;
  color: #888;
}

.task-status {
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: bold;
}

.task-status.completed {
  background-color: #d4edda;
  color: #155724;
}

.task-goal {
  margin-top: 10px;
  font-size: 0.9rem;
}

.goal-label {
  color: #666;
  margin-right: 5px;
}

.goal-name {
  color: #2196F3;
  font-weight: bold;
}

.task-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.action-btn {
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  font-size: 1.2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  background-color: #f0f0f0;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.action-btn.delete:hover {
  background-color: #ffcccc;
  color: #d32f2f;
}

.no-tasks {
  text-align: center;
  padding: 60px 20px;
  color: #666;
  font-size: 1.1rem;
}
</style>