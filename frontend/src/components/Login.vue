<template>
  <div class="form-container">
    <h2>Login</h2>
    <div v-if="error" class="error-message">{{ error }}</div>
    <form @submit.prevent="login">
      <div class="form-group">
        <label for="username">Username or Email</label>
        <input type="text" id="username" v-model="user.username" required>
      </div>
      <div class="form-group">
        <label for="password">Password</label>
        <input type="password" id="password" v-model="user.password" required>
      </div>
      <button type="submit" class="submit-btn">Login</button>
      <div class="register-link">
        Don't have an account? <router-link to="/register">Register here</router-link>
      </div>
    </form>
  </div>
</template>

<script>
export default {
  name: 'Login',
  data() {
    return {
      user: {
        username: '',
        password: ''
      },
      error: ''
    }
  },
  methods: {
    async login() {
      try {
        this.error = ''
        const response = await fetch('/api/login', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(this.user)
        })

        if (!response.ok) {
          // 后端返回的是纯文本错误信息
          const errorText = await response.text()
          this.error = errorText || '登录失败'
          return
        }

        const user = await response.json()
        localStorage.setItem('user', JSON.stringify(user))
        this.$router.push('/')
      } catch (err) {
        console.error('Login error:', err)
        this.error = '网络错误，请检查后端服务是否启动'
      }
    }
  }
}
</script>

<style scoped>
.register-link {
  margin-top: 1rem;
  text-align: center;
}

.register-link a {
  color: #3498db;
  text-decoration: none;
}

.register-link a:hover {
  text-decoration: underline;
}
</style>
