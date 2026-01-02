<template>
  <div class="article-editor">
    <div v-if="!article" class="no-article-selected">
      <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M10 10H54C56.2091 10 58 11.7909 58 14V50C58 52.2091 56.2091 54 54 54H10C7.79086 54 6 52.2091 6 50V14C6 11.7909 7.79086 10 10 10Z" stroke="var(--text-muted)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        <path d="M20 22H44M20 30H44M20 38H32" stroke="var(--text-muted)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
      </svg>
      <h3>请选择一篇文章开始编辑</h3>
      <p>在左侧选择或创建一篇文章来开始编辑内容</p>
    </div>
    <div v-else class="editor-content">
      <input
        v-model="localTitle"
        type="text"
        placeholder="请输入文章标题"
        class="title-input"
        @input="updateWordCount"
      />
      <div class="toolbar">
        <button
          class="tool-btn"
          @mousedown.prevent="formatText('bold')"
          title="加粗"
        >
          <svg width="18" height="18" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12.5 4H8.5C6.567 4 5 5.567 5 7.5C5 9.433 6.567 11 8.5 11V11.5C7.119 11.5 6 12.619 6 14V14.5H10C11.654 14.5 13 13.154 13 11.5V7.5C13 5.846 11.654 4.5 10 4.5V4H12.5Z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M4 10H2V4H4V10Z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        <button
          class="tool-btn"
          @mousedown.prevent="formatText('italic')"
          title="斜体"
        >
          <svg width="18" height="18" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M9.5 4L6.5 14H8.5L9.14 12H13.14L13.78 14H15.78L12.78 4H10.78L11.42 6H7.42L9.5 4Z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        <button
          class="tool-btn"
          @mousedown.prevent="formatText('underline')"
          title="下划线"
        >
          <svg width="18" height="18" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M5 7H13M3 14H15M4 6V12C4 13.1046 4.89543 14 6 14H12C13.1046 14 14 13.1046 14 12V6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        <div class="divider">|</div>
        <button
          class="tool-btn"
          @mousedown.prevent="formatText('insertUnorderedList')"
          title="无序列表"
        >
          <svg width="18" height="18" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="4.5" cy="5.5" r="1.5" stroke="currentColor" stroke-width="1.5"/>
            <path d="M7 5.5H14" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            <circle cx="4.5" cy="9.5" r="1.5" stroke="currentColor" stroke-width="1.5"/>
            <path d="M7 9.5H14" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            <circle cx="4.5" cy="13.5" r="1.5" stroke="currentColor" stroke-width="1.5"/>
            <path d="M7 13.5H14" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
        </button>
        <button
          class="tool-btn"
          @mousedown.prevent="formatText('insertOrderedList')"
          title="有序列表"
        >
          <svg width="18" height="18" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="3.5" cy="5.5" r="1.5" stroke="currentColor" stroke-width="1.5"/>
            <path d="M7 5.5H14" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            <path d="M4.5 9.5H2V11H4.5C5.98823 11 7 9.98823 7 8.5C7 7.01177 5.98823 6 4.5 6H2V7.5H4.5C5.05228 7.5 5.5 7.94772 5.5 8.5C5.5 9.05228 5.05228 9.5 4.5 9.5Z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M4.5 13.5H2V15H4.5C5.98823 15 7 13.9882 7 12.5C7 11.0118 5.98823 10 4.5 10H2V11.5H4.5C5.05228 11.5 5.5 11.9477 5.5 12.5C5.5 13.0523 5.05228 13.5 4.5 13.5Z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
      </div>
      <div
        ref="contentEditable"
        contenteditable="true"
        class="content-editor"
        @input="handleContentInput"
        @keydown="handleKeyDown"
      ></div>
      <div class="editor-footer">
        <div class="word-count">
          字数: {{ wordCount }}
        </div>
        <button class="save-btn" @click="saveArticle">保存</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, nextTick } from 'vue'
import axios from 'axios'

const props = defineProps({
  article: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update-article'])

const contentEditable = ref(null)
const localTitle = ref('')
const wordCount = ref(0)

const saveSelection = () => {
  const selection = window.getSelection()
  if (selection.rangeCount === 0) return null
  const range = selection.getRangeAt(0)
  return range
}

const restoreSelection = (range) => {
  if (!range) return
  const selection = window.getSelection()
  selection.removeAllRanges()
  selection.addRange(range)
}

const formatText = (command) => {
  if (!contentEditable.value) return
  contentEditable.value.focus()
  document.execCommand(command, false, null)
  updateWordCount()
}

const handleContentInput = () => {
  updateWordCount()
  autoSave()
}

const handleKeyDown = (event) => {
  if (event.key === 'Enter') {
    event.preventDefault()
    const selection = window.getSelection()
    const range = selection.getRangeAt(0)
    const br = document.createElement('br')
    br.setAttribute('data-cke-expando', 'true')
    range.deleteContents()
    range.insertNode(br)
    range.setStartAfter(br)
    range.setEndAfter(br)
    selection.removeAllRanges()
    selection.addRange(range)
    updateWordCount()
    autoSave()
  }
}

const updateWordCount = () => {
  const titleLength = localTitle.value.length
  let contentLength = 0
  if (contentEditable.value) {
    const contentText = contentEditable.value.innerText || ''
    contentLength = contentText.length
  }
  wordCount.value = titleLength + contentLength
}

const saveArticle = async () => {
  if (!props.article) return
  try {
    const content = contentEditable.value?.innerHTML || ''
    const updatedArticle = {
      id: props.article.id,
      title: localTitle.value,
      content: content
    }
    await axios.put(`/api/articles/${props.article.id}`, updatedArticle)
    emit('update-article', updatedArticle)
  } catch (error) {
    console.error('保存文章失败:', error)
  }
}

const autoSave = () => {
  // 简单的自动保存逻辑
  setTimeout(saveArticle, 2000)
}

watch(() => props.article, (newArticle) => {
  if (newArticle) {
    localTitle.value = newArticle.title || ''
    if (contentEditable.value) {
      contentEditable.value.innerHTML = newArticle.content || ''
    }
    updateWordCount()
  }
}, { immediate: true })

onMounted(async () => {
  await nextTick()
  if (props.article) {
    localTitle.value = props.article.title || ''
    if (contentEditable.value) {
      contentEditable.value.innerHTML = props.article.content || ''
    }
    updateWordCount()
  }
})
</script>

<style scoped>
.article-editor {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 1.5rem;
  box-sizing: border-box;
}

.no-article-selected {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: var(--text-muted);
}

.no-article-selected h3 {
  margin-top: 1rem;
  font-size: 1.125rem;
  font-weight: 500;
  color: var(--text-primary);
}

.no-article-selected p {
  margin-top: 0.5rem;
  font-size: 0.875rem;
}

.editor-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.title-input {
  width: 100%;
  padding: 0.875rem 1rem;
  font-size: 1.25rem;
  font-weight: 600;
  border: 1px solid var(--border-color);
  border-radius: 0.5rem;
  margin-bottom: 1rem;
  color: var(--text-primary);
  background: var(--input-background);
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 0.375rem;
  padding: 0.5rem;
  border: 1px solid var(--border-color);
  border-radius: 0.5rem;
  margin-bottom: 0.875rem;
  background: var(--card-background);
}

.tool-btn {
  width: 2rem;
  height: 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  background: transparent;
  color: var(--text-primary);
  cursor: pointer;
  border-radius: 0.375rem;
  transition: all 0.3s ease;
}

.tool-btn:hover {
  background: var(--hover-background);
  color: var(--primary-color);
}

.divider {
  color: var(--text-muted);
  font-size: 0.875rem;
}

.content-editor {
  flex: 1;
  padding: 1rem;
  border: 1px solid var(--border-color);
  border-radius: 0.5rem;
  min-height: 300px;
  overflow-y: auto;
  background: var(--input-background);
  color: var(--text-primary);
  line-height: 1.6;
}

.content-editor:focus {
  outline: none;
  border-color: var(--primary-color);
}

.editor-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.875rem;
  padding-top: 0.875rem;
  border-top: 1px solid var(--border-color);
}

.word-count {
  font-size: 0.875rem;
  color: var(--text-muted);
}

.save-btn {
  padding: 0.5rem 1rem;
  background: var(--primary-gradient);
  color: white;
  border: none;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.save-btn:hover {
  transform: translateY(-2px);
}
</style>