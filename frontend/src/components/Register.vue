<template>
  <div class="form-container">
    <h2>Register</h2>
    <div v-if="error" class="error-message">{{ error }}</div>
    <form @submit.prevent="register">
      <div class="form-group">
        <label for="username">Username</label>
        <input type="text" id="username" v-model="user.username" required>
      </div>
      <div class="form-group">
        <label for="email">Email</label>
        <input type="email" id="email" v-model="user.email" required>
      </div>
      <div class="form-group">
        <label for="password">Password</label>
        <input type="password" id="password" v-model="user.password" required>
      </div>
      <button type="submit" class="submit-btn">Register</button>
      <div class="login-link">
        Already have an account? <router-link to="/login">Login here</router-link>
      </div>
    </form>
  </div>
</template>

<script>
export default {
  name: 'Register',
  data() {
    return {
      user: {
        username: '',
        email: '',
        password: ''
      },
      error: ''
    }
  },
  methods: {
    async register() {
      try {
        this.error = ''
        const response = await fetch('/api/register', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(this.user)
        })

        if (!response.ok) {
          // 后端返回的是纯文本错误信息
          const errorText = await response.text()
          this.error = errorText || '注册失败'
          return
        }

        alert('注册成功，请登录')
        this.$router.push('/login')
      } catch (err) {
        console.error('Register error:', err)
        this.error = '网络错误，请检查后端服务是否启动'
      }
    }
  }
}
</script>

<style scoped>
.login-link {
  margin-top: 1rem;
  text-align: center;
}

.login-link a {
  color: #3498db;
  text-decoration: none;
}

.login-link a:hover {
  text-decoration: underline;
}
</style>
