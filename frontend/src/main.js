import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import HomeDashboard from './components/HomeDashboard.vue'
import TaskList from './components/TaskList.vue'
import GoalList from './components/GoalList.vue'
import GoalTopology from './components/GoalTopology.vue'
import DocumentEditor from './components/DocumentEditor.vue'
import KnowledgeManager from './components/KnowledgeManager.vue'
import SemanticModelManager from './components/SemanticModelManager.vue'
import FileUploadPage from './components/FileUploadPage.vue'
import Login from './components/Login.vue'
import Register from './components/Register.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: Login, meta: { requiresAuth: false } },
    { path: '/register', component: Register, meta: { requiresAuth: false } },
    { path: '/', component: HomeDashboard, meta: { requiresAuth: true } },
    { path: '/tasks', component: TaskList, meta: { requiresAuth: true } },
    { path: '/goals', component: GoalList, meta: { requiresAuth: true } },
    { path: '/goals/:goalId/topology', component: GoalTopology, meta: { requiresAuth: true } },
    { path: '/document-editor', component: DocumentEditor, meta: { requiresAuth: true } },
    { path: '/knowledge', component: KnowledgeManager, meta: { requiresAuth: true } },
    { path: '/semantic-models', component: SemanticModelManager, meta: { requiresAuth: true } },
    { path: '/upload', component: FileUploadPage, meta: { requiresAuth: true } },
  ]
})

// Auth guard
router.beforeEach((to, from, next) => {
  const isAuthenticated = !!localStorage.getItem('user')
  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && isAuthenticated) {
    next('/') // 已登录用户访问登录/注册页面时重定向到首页
  } else {
    next()
  }
})

const app = createApp(App)
app.use(router)
app.mount('#app')
