<template>
  <div class="document-editor">
    <div class="editor-header">
      <h1>Document Editor</h1>
      <div class="header-actions">
        <button class="action-btn" @click="saveDocument" :disabled="saving">
          {{ saving ? 'Saving...' : 'Save' }}
        </button>
        <button class="action-btn export-btn" @click="exportDocument">
          Export
        </button>
      </div>
    </div>
    
    <div class="editor-container">
      <div class="editor-toolbar">
        <div class="toolbar-group">
          <button class="toolbar-btn" @click="formatText('bold')" title="Bold (Ctrl+B)">
            <strong>B</strong>
          </button>
          <button class="toolbar-btn" @click="formatText('italic')" title="Italic (Ctrl+I)">
            <em>I</em>
          </button>
          <button class="toolbar-btn" @click="formatText('underline')" title="Underline (Ctrl+U)">
            <u>U</u>
          </button>
        </div>
        
        <div class="toolbar-group">
          <button class="toolbar-btn" @click="formatText('h1')" title="Heading 1">H1</button>
          <button class="toolbar-btn" @click="formatText('h2')" title="Heading 2">H2</button>
          <button class="toolbar-btn" @click="formatText('h3')" title="Heading 3">H3</button>
        </div>
        
        <div class="toolbar-group">
          <button class="toolbar-btn" @click="formatText('insertUnorderedList')" title="Bullet List">• List</button>
          <button class="toolbar-btn" @click="formatText('insertOrderedList')" title="Numbered List">1. List</button>
        </div>
        
        <div class="toolbar-group">
          <button class="toolbar-btn" @click="formatText('createLink')" title="Insert Link">🔗</button>
        </div>
      </div>
      
      <div class="editor-content">
        <input 
          type="text" 
          v-model="documentTitle" 
          class="document-title" 
          placeholder="Enter document title..."
        />
        <div 
          ref="editor" 
          contenteditable="true" 
          class="document-body" 
          @input="onContentChange"
          placeholder="Start typing your content..."
        ></div>
      </div>
      
      <div class="editor-footer">
        <span class="word-count">Words: {{ wordCount }}</span>
        <span v-if="lastSaved" class="save-status">Last saved: {{ lastSaved }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'

const documentTitle = ref('Untitled Document')
const editor = ref(null)
const saving = ref(false)
const lastSaved = ref(null)
const wordCount = computed(() => {
  if (!editor.value) return 0
  const text = editor.value.innerText || ''
  return text.trim().split(/\s+/).filter(word => word.length > 0).length
})

const formatText = (command) => {
  if (command === 'createLink') {
    const url = prompt('Enter link URL:', 'https://')
    if (url) {
      document.execCommand(command, false, url)
    }
  } else {
    document.execCommand(command)
  }
}

const onContentChange = () => {
  // Optional: Add auto-save logic
}

const saveDocument = async () => {
  saving.value = true
  try {
    // Save document logic here
    await new Promise(resolve => setTimeout(resolve, 1000))
    lastSaved.value = new Date().toLocaleTimeString()
  } catch (error) {
    console.error('Failed to save document:', error)
  } finally {
    saving.value = false
  }
}

const exportDocument = () => {
  const content = editor.value.innerHTML
  const blob = new Blob([`${documentTitle.value}\n\n${content}`], { type: 'text/html' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${documentTitle.value}.html`
  a.click()
  URL.revokeObjectURL(url)
}

const setupKeyboardShortcuts = () => {
  document.addEventListener('keydown', (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key === 'b') {
      e.preventDefault()
      formatText('bold')
    }
    if ((e.ctrlKey || e.metaKey) && e.key === 'i') {
      e.preventDefault()
      formatText('italic')
    }
    if ((e.ctrlKey || e.metaKey) && e.key === 's') {
      e.preventDefault()
      saveDocument()
    }
  })
}

onMounted(() => {
  setupKeyboardShortcuts()
})
</script>

<style scoped>
.document-editor {
  background: var(--card-background);
  border-radius: 20px;
  box-shadow: 0 10px 40px var(--shadow-color);
  padding: 2rem;
  backdrop-filter: blur(10px);
  border: 1px solid var(--border-color);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--border-color);
}

.editor-header h1 {
  color: var(--text-color);
  font-size: 1.8rem;
  font-weight: 600;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 1rem;
}

.action-btn {
  background: var(--button-gradient);
  color: #fff;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 25px;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s ease;
  font-weight: 500;
  font-family: inherit;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.export-btn {
  background: var(--add-button-gradient);
  box-shadow: 0 4px 15px rgba(79, 172, 254, 0.4);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.3);
}

.export-btn:hover {
  background: var(--add-button-gradient-hover);
}

.editor-container {
  margin-bottom: 2rem;
}

.editor-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  padding: 1rem;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 15px;
  margin-bottom: 1rem;
}

.toolbar-group {
  display: flex;
  gap: 0.5rem;
}

.toolbar-btn {
  background: rgba(255, 255, 255, 0.9);
  color: var(--text-color);
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s ease;
  font-family: inherit;
}

.toolbar-btn:hover {
  background: rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}

.editor-content {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 15px;
  padding: 2rem;
  min-height: 500px;
}

.document-title {
  width: 100%;
  font-size: 2rem;
  font-weight: bold;
  border: none;
  outline: none;
  margin-bottom: 1.5rem;
  background: transparent;
  color: var(--text-color);
  font-family: inherit;
}

.document-body {
  min-height: 400px;
  color: var(--text-color);
  line-height: 1.6;
  font-size: 1rem;
}

.document-body:focus {
  outline: none;
}

.editor-footer {
  display: flex;
  justify-content: space-between;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.word-count {
  color: #999;
  font-size: 0.9rem;
}

.save-status {
  color: #2ecc71;
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .document-editor {
    padding: 1rem;
  }
  
  .editor-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
  
  .editor-toolbar {
    justify-content: center;
  }
}
</style>