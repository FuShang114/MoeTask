<template>
  <div id="app">
    <!-- 导航栏 -->
    <nav v-if="isAuthenticated" class="navbar">
      <div class="nav-container">
        <h1 class="logo">LoopMemo</h1>
        <div class="nav-links">
          <router-link to="/" class="nav-link">Tasks</router-link>
          <router-link to="/goals" class="nav-link">Goals</router-link>
          <router-link to="/knowledge" class="nav-link">知识库</router-link>
          <router-link to="/semantic-models" class="nav-link">语义模型</router-link>
          <router-link to="/upload" class="nav-link">Upload</router-link>
          <button @click="logout" class="logout-btn">Logout</button>
        </div>
      </div>
    </nav>

    <!-- 主内容区域 -->
    <main class="main-content">
      <!-- 登录/注册页面 -->
      <router-view v-if="!isAuthenticated" />

      <!-- 已登录用户页面 -->
      <div v-else>
        <router-view />
      </div>
    </main>

    <!-- 智能助手 -->
    <SmartAssistant v-if="isAuthenticated" />
  </div>
</template>

<script>
import SmartAssistant from './components/SmartAssistant.vue'

export default {
  name: 'App',
  components: {
    SmartAssistant
  },
  data() {
    return {
      isAuthenticated: false,
      isHomePage: false
    }
  },
  mounted() {
    this.checkAuth()
  },
  methods: {
    checkAuth() {
      this.isAuthenticated = !!localStorage.getItem('user')
    },

    logout() {
      localStorage.removeItem('user')
      this.isAuthenticated = false
       // 移除已经挂在 body 上的 live2d-widget 容器，防止出现在登录页
      const widget = document.getElementById('live2d-widget')
      if (widget && widget.parentNode) {
        widget.parentNode.removeChild(widget)
      }
      // 路由跳转到登录页后强制刷新一次，确保状态完全重置
      this.$router.push('/login').then(() => {
        window.location.reload()
      })
    }
  },

  watch: {
    '$route'(to) {
      this.checkAuth()
      this.isHomePage = to.path === '/'
    }
  }
}
</script>

<style>
/* 全局样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Oxygen',
    'Ubuntu', 'Cantarell', 'Fira Sans', 'Droid Sans', 'Helvetica Neue',
    sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  /* 更适合作为任务管理平台的中性浅色背景 */
  background: linear-gradient(135deg, #f9fafb 0%, #e5e7eb 100%);
  min-height: 100vh;
}

#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 导航栏样式 */
.navbar {
  /* 深蓝色导航栏，更商务、更稳重 */
  background: linear-gradient(135deg, #0f172a 0%, #1f2937 100%);
  color: #fff;
  padding: 1rem 0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  position: sticky;
  top: 0;
  z-index: 100;
  }

.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  font-size: 1.5rem;
  font-weight: bold;
  }

.nav-links {
  display: flex;
  gap: 2rem;
  align-items: center;
}

.nav-link {
  color: #fff;
  text-decoration: none;
  font-weight: 500;
  padding: 0.5rem 1rem;
  border-radius: 5px;
  transition: background-color 0.3s;
}

.nav-link:hover,
.nav-link.router-link-active {
  background-color: rgba(255, 255, 255, 0.1);
  }

.logout-btn {
  background: linear-gradient(135deg, #ef4444 0%, #b91c1c 100%);
  color: #fff;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 25px;
  cursor: pointer;
  font-weight: 600;
  box-shadow: 0 2px 10px rgba(245, 87, 108, 0.3);
    transition: all 0.3s ease;
  }

.logout-btn:hover {
  background: linear-gradient(135deg, #b91c1c 0%, #ef4444 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(245, 87, 108, 0.5);
}

/* 主内容区域 */
.main-content {
  flex: 1;
  max-width: 1200px;
  margin: 2rem auto;
  padding: 0 20px;
  width: 100%;
}

/* 表单样式 */
.form-container {
  max-width: 400px;
  margin: 2rem auto;
  padding: 2rem;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(10px);
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #333;
}

.form-group input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #2563eb;
}

.submit-btn {
  width: 100%;
  padding: 0.75rem;
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  color: #fff;
  border: none;
  border-radius: 50px;
  font-size: 1rem;
  cursor: pointer;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(37, 99, 235, 0.55);
}

.error-message {
  color: #e74c3c;
  margin-bottom: 1rem;
  padding: 0.5rem;
  background: rgba(231, 76, 60, 0.1);
  border-radius: 5px;
  border-left: 3px solid #e74c3c;
}

/* 任务和目标列表样式 */
.task-list, .goal-list {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  padding: 2rem;
  backdrop-filter: blur(10px);
}

.task-item, .goal-item {
  padding: 1rem;
  border-bottom: 1px solid #eee;
}

.task-item:last-child, .goal-item:last-child {
  border-bottom: none;
}

.task-header, .goal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.task-title, .goal-title {
  font-size: 1.2rem;
  font-weight: bold;
  margin: 0;
}

.task-actions, .goal-actions {
  display: flex;
  gap: 0.5rem;
}

.edit-btn, .delete-btn, .complete-btn {
  padding: 0.25rem 0.5rem;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 0.9rem;
}

.edit-btn {
  background: #3498db;
  color: #fff;
}

.delete-btn {
  background: #e74c3c;
  color: #fff;
}

.complete-btn {
  background: #2ecc71;
  color: #fff;
}

.completed {
  text-decoration: line-through;
  color: #999;
}

.add-btn {
  background: linear-gradient(135deg, #2563eb 0%, #0ea5e9 100%);
  color: #fff;
  border: none;
  padding: 1rem 2rem;
  border-radius: 50px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(79, 172, 254, 0.4);
  transition: all 0.3s ease;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 2rem;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(37, 99, 235, 0.5);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nav-container {
    flex-direction: column;
    gap: 1rem;
  }

  .nav-links {
    flex-wrap: wrap;
    justify-content: center;
}

  .main-content {
    margin: 1rem auto;
    padding: 0 15px;
}

  .form-container {
    margin: 1rem auto;
    padding: 1.5rem;
}

  .task-list, .goal-list {
    padding: 1rem;
  }
}
</style>