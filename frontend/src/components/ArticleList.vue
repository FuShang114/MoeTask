<template>
  <div class="article-list">
    <div class="list-header">
      <h3 class="list-title">文章列表</h3>
      <button class="add-btn" @click="addNewArticle">
        <svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M8 3V13M3 8H13" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        新增
      </button>
    </div>
    <div v-if="articles.length === 0" class="empty-articles">
      <svg width="48" height="48" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M10 10H38C39.1046 10 40 10.8954 40 12V36C40 37.1046 39.1046 38 38 38H10C8.89543 38 8 37.1046 8 36V12C8 10.8954 8.89543 10 10 10Z" stroke="var(--text-muted)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        <path d="M16 16H32M16 22H32M16 28H24" stroke="var(--text-muted)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
      </svg>
      <p>该任务下暂无文章，点击新增开始编辑</p>
    </div>
    <ul class="articles">
      <li
        v-for="article in articles"
        :key="article.id"
        :class="['article-item', { active: selectedArticle?.id === article.id }]"
        @click="selectArticle(article)"
      >
        <div class="article-info">
          <div class="article-title">{{ article.title || '未命名文章' }}</div>
          <div class="article-meta">
            <span class="article-date">{{ formatDate(article.createdAt) }}</span>
            <span class="article-word-count">{{ getWordCount(article.content) }} 字</span>
          </div>
        </div>
        <button class="delete-btn" @click.stop="deleteArticle(article.id)">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M4 4H12M12 4V12C12 12.5523 11.5523 13 11 13H5C4.44772 13 4 12.5523 4 12V4M12 4L11 13M4 4L5 13M7 7V10M9 7V10" stroke="currentColor" stroke-width="1.33333" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import axios from 'axios'

const props = defineProps({
  taskId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['selectArticle'])

const articles = ref([])
const selectedArticle = ref(null)

const loadArticles = async () => {
  if (!props.taskId) {
    articles.value = []
    selectedArticle.value = null
    return
  }
  try {
    const response = await axios.get(`/api/articles/task/${props.taskId}`)
    articles.value = response.data || []
  } catch (error) {
    console.error('加载文章列表失败:', error)
    articles.value = []
  }
}

const selectArticle = (article) => {
  selectedArticle.value = article
  emit('selectArticle', article)
}

const addNewArticle = async () => {
  if (!props.taskId) return
  try {
    const newArticle = {
      title: '新建文章',
      content: '',
      taskId: props.taskId
    }
    const response = await axios.post('/api/articles', newArticle)
    articles.value.push(response.data)
    selectArticle(response.data)
  } catch (error) {
    console.error('创建新文章失败:', error)
  }
}

const deleteArticle = async (articleId) => {
  if (!confirm('确定要删除这篇文章吗？')) return
  try {
    await axios.delete(`/api/articles/${articleId}`)
    articles.value = articles.value.filter(a => a.id !== articleId)
    if (selectedArticle.value?.id === articleId) {
      selectedArticle.value = null
      emit('selectArticle', null)
    }
  } catch (error) {
    console.error('删除文章失败:', error)
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

const getWordCount = (content) => {
  if (!content) return 0
  const text = content.replace(/\u003c[^\u003e]*\u003e/g, '')
  return text.length
}

watch(() => props.taskId, () => {
  loadArticles()
  selectedArticle.value = null
  emit('selectArticle', null)
}, { immediate: true })

onMounted(() => {
  loadArticles()
})
</script>

<style scoped>
.article-list {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 1rem;
  box-sizing: border-box;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.list-title {
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-primary);
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 0.375rem;
  padding: 0.5rem 0.875rem;
  background: var(--primary-gradient);
  color: white;
  border: none;
  border-radius: 0.5rem;
  font-size: 0.8125rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.add-btn:hover {
  transform: translateY(-2px);
}

.empty-articles {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: var(--text-muted);
}

.empty-articles p {
  margin-top: 0.875rem;
  font-size: 0.875rem;
}

.articles {
  list-style: none;
  padding: 0;
  margin: 0;
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 0.375rem;
}

.article-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.875rem;
  border: 1px solid var(--border-color);
  border-radius: 0.5rem;
  background: var(--card-background);
  cursor: pointer;
  transition: all 0.3s ease;
}

.article-item:hover {
  background: var(--hover-background);
  border-color: var(--primary-color);
}

.article-item.active {
  background: var(--primary-color-light);
  border-color: var(--primary-color);
}

.article-info {
  flex: 1;
}

.article-title {
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 0.375rem;
}

.article-meta {
  display: flex;
  gap: 1rem;
  font-size: 0.75rem;
  color: var(--text-muted);
}

.article-date {
  font-size: 0.75rem;
}

.article-word-count {
  font-size: 0.75rem;
}

.delete-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 1.75rem;
  height: 1.75rem;
  border: none;
  background: transparent;
  color: var(--text-muted);
  cursor: pointer;
  border-radius: 0.375rem;
  transition: all 0.3s ease;
}

.delete-btn:hover {
  background: var(--error-color-light);
  color: var(--error-color);
}
</style>