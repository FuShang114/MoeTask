<template>
  <div class="file-uploader">
    <div class="upload-area" @click="selectFile" @drop="handleDrop" @dragover="handleDragOver" @dragleave="handleDragLeave">
      <input
        ref="fileInput"
        type="file"
        style="display: none;"
        @change="handleFileSelect"
        accept=".txt,.md,.markdown,.csv,.json,.pdf"
      >
      <div v-if="!selectedFile" class="upload-placeholder">
        <svg class="upload-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
          <polyline points="17 8 12 3 7 8"></polyline>
          <line x1="12" y1="3" x2="12" y2="15"></line>
        </svg>
        <p>点击选择文件或拖拽文件到此处</p>
      </div>
      <div v-else class="file-info">
        <div class="file-details">
          <span class="file-name">{{ selectedFile.name }}</span>
          <span class="file-size">({{ formatFileSize(selectedFile.size) }})</span>
          <span v-if="fileHash" class="file-hash">Hash: {{ fileHash }}</span>
        </div>
        <button class="btn-clear" @click="clearSelection">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
        </button>
      </div>
    </div>

    <div v-if="selectedFile" class="upload-controls">
      <button class="btn-upload" @click="startUpload" :disabled="isUploading">
        <svg v-if="!isUploading" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
          <polyline points="17 8 12 3 7 8"></polyline>
          <line x1="12" y1="3" x2="12" y2="15"></line>
        </svg>
        {{ isUploading ? '上传中...' : '开始上传' }}
      </button>
    </div>

    <div v-if="uploadProgress > 0 || isUploading" class="upload-progress">
      <div class="progress-bar-container">
        <div class="progress-bar" :style="{ width: uploadProgress + '%' }"></div>
      </div>
      <span class="progress-text">{{ Math.round(uploadProgress) }}% 完成</span>
    </div>

    <div v-if="uploadMessage" class="upload-message" :class="{ 'message-success': uploadSuccess, 'message-error': !uploadSuccess }">
      {{ uploadMessage }}
    </div>

    <div v-if="filePreview" class="file-preview">
      <div class="file-preview-title">文件预览（前 {{ previewMaxChars }} 字符，{{ formatFileSize(Math.min(selectedFile.size, previewMaxSize)) }}）</div>
      <div class="file-preview-content">
        {{ filePreview }}
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'FileUploader',
  props: {
    // 可选：绑定到某个任务的上传，用于知识库场景
    taskId: {
      type: Number,
      default: null
    }
  },
  data() {
    return {
      selectedFile: null,
      isUploading: false,
      uploadProgress: 0,
      uploadSuccess: false,
      uploadMessage: '',
      chunkSize: 1024 * 1024, // 1MB 分片大小
      fileIdentifier: null,
      totalChunks: 0,
      fileHash: null,
      filePreview: '',
      previewMaxSize: 256 * 1024, // 256KB 以内才预览
      previewMaxChars: 4000 // 预览前 4000 字符，避免内容过长
    }
  },
  methods: {
    selectFile() {
      this.$refs.fileInput.click()
    },
    handleFileSelect(event) {
      const file = event.target.files[0]
      if (file) {
        if (!this.validateFileType(file)) {
          this.uploadMessage = '仅支持上传文本类文件（.txt/.md/.markdown/.csv/.json/.pdf）'
          this.uploadSuccess = false
          this.$refs.fileInput.value = ''
          return
        }
        this.selectedFile = file
        this.generatePreviewIfSmall(file)
        this.calculateFileHash(file)
      }
    },
    handleDrop(event) {
      event.preventDefault()
      event.stopPropagation()
      this.handleDragLeave()
      const file = event.dataTransfer.files[0]
      if (file) {
        if (!this.validateFileType(file)) {
          this.uploadMessage = '仅支持上传文本类文件（.txt/.md/.markdown/.csv/.json/.pdf）'
          this.uploadSuccess = false
          return
        }
        this.selectedFile = file
        this.generatePreviewIfSmall(file)
        this.calculateFileHash(file)
      }
    },
    handleDragOver(event) {
      event.preventDefault()
      event.stopPropagation()
      event.currentTarget.classList.add('dragover')
    },
    handleDragLeave(event) {
      if (event) {
        event.preventDefault()
        event.stopPropagation()
      }
      event.currentTarget.classList.remove('dragover')
    },
    clearSelection() {
      this.selectedFile = null
      this.uploadProgress = 0
      this.uploadMessage = ''
      this.fileIdentifier = null
      this.fileHash = null
      this.filePreview = ''
      this.$refs.fileInput.value = ''
    },
    formatFileSize(bytes) {
      if (bytes === 0) return '0 Bytes'
      const k = 1024
      const sizes = ['Bytes', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    },
    async calculateFileHash(file) {
      try {
        const buffer = await file.arrayBuffer()
        const hashBuffer = await crypto.subtle.digest('SHA-256', buffer)
        const hashArray = Array.from(new Uint8Array(hashBuffer))
        this.fileHash = hashArray.map(b => b.toString(16).padStart(2, '0')).join('')
      } catch (error) {
        console.error('计算文件哈希失败:', error)
        this.uploadMessage = '计算文件哈希失败'
        this.uploadSuccess = false
      }
    },
    validateFileType(file) {
      const name = (file.name || '').toLowerCase()
      const type = (file.type || '').toLowerCase()
      const extAllowed = ['.txt', '.md', '.markdown', '.csv', '.json', '.pdf']
      if (extAllowed.some(ext => name.endsWith(ext))) {
        return true
      }
      if (type.startsWith('text/') || type === 'application/pdf') {
        return true
      }
      return false
    },
    generatePreviewIfSmall(file) {
      // 仅对较小的文本类文件做预览
      if (file.size > this.previewMaxSize) {
        this.filePreview = ''
        return
      }
      const type = (file.type || '').toLowerCase()
      const name = (file.name || '').toLowerCase()
      const isTextLike = type.startsWith('text/') || type === 'application/json' ||
        name.endsWith('.md') || name.endsWith('.markdown') || name.endsWith('.csv') || name.endsWith('.json') || name.endsWith('.txt')
      if (!isTextLike) {
        this.filePreview = ''
        return
      }
      const reader = new FileReader()
      reader.onload = e => {
        const content = (e.target.result || '').toString()
        this.filePreview = content.slice(0, this.previewMaxChars)
      }
      reader.readAsText(file, 'utf-8')
    },
    async checkDuplicate() {
      try {
        const response = await axios.get('http://localhost:8080/api/upload/check-duplicate', {
          params: {
            fileName: this.selectedFile.name,
            fileSize: this.selectedFile.size,
            fileHash: this.fileHash
          }
        })
        return response.data
      } catch (error) {
        if (error.response?.status === 404) {
          // 没有重复文件
          return null
        }
        console.error('检测重复文件失败:', error)
        throw error
      }
    },
    async startUpload() {
      if (!this.selectedFile || this.isUploading || !this.fileHash) return

      this.isUploading = true
      this.uploadProgress = 0
      this.uploadMessage = ''
      this.uploadSuccess = true

      try {
        // 检测是否重复上传
        const duplicateFile = await this.checkDuplicate()
        if (duplicateFile) {
          this.uploadProgress = 100
          this.uploadMessage = '文件已存在，无需重新上传'
          this.isUploading = false
          return
        }

        // 初始化上传
        await this.initUpload()
        // 获取已上传的分片
        const uploadedChunks = await this.getUploadedChunks()
        // 上传所有未上传的分片
        for (let i = 0; i < this.totalChunks; i++) {
          if (!uploadedChunks.includes(i)) {
            await this.uploadChunk(i)
            this.uploadProgress = ((i + 1) / this.totalChunks) * 100
          } else {
            console.log(`分片 ${i} 已上传，跳过`)
          }
        }
        // 完成上传
        await this.completeUpload()
        this.uploadProgress = 100
        this.uploadMessage = '文件上传成功！'
      } catch (error) {
        console.error('上传失败:', error)
        this.uploadSuccess = false
        this.uploadMessage = '上传失败：' + (error.response?.data?.message || error.message)
      } finally {
        this.isUploading = false
      }
    },
    async initUpload() {
      const params = {
          fileName: this.selectedFile.name,
          fileSize: this.selectedFile.size,
          fileType: this.selectedFile.type,
          chunkSize: this.chunkSize,
          fileHash: this.fileHash
        }
      if (this.taskId) {
        params.taskId = this.taskId
      }
      const response = await axios.post('http://localhost:8080/api/upload/init', null, {
        params
      })
      this.fileIdentifier = response.data.fileIdentifier
      this.totalChunks = response.data.totalChunks
    },
    async getUploadedChunks() {
      try {
        const response = await axios.get(`http://localhost:8080/api/upload/chunks/${this.fileIdentifier}`)
        return response.data.uploadedChunks || []
      } catch (error) {
        console.error('获取已上传分片失败:', error)
        return []
      }
    },
    async uploadChunk(chunkIndex) {
      const start = chunkIndex * this.chunkSize
      const end = Math.min(start + this.chunkSize, this.selectedFile.size)
      const chunk = this.selectedFile.slice(start, end)

      const formData = new FormData()
      formData.append('file', chunk)

      await axios.post('http://localhost:8080/api/upload/chunk', formData, {
        params: {
          fileIdentifier: this.fileIdentifier,
          chunkIndex: chunkIndex
        },
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
    },
    async completeUpload() {
      await axios.post('http://localhost:8080/api/upload/complete', null, {
        params: {
          fileIdentifier: this.fileIdentifier
        }
      })
    }
  }
}
</script>

<style scoped>
.file-uploader {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
}

.upload-area {
  border: 2px dashed #d1d5db;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #f9fafb;
}

.upload-area:hover {
  border-color: #3b82f6;
  background-color: #eff6ff;
}

.upload-area.dragover {
  border-color: #3b82f6;
  background-color: #dbeafe;
}

.upload-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  color: #6b7280;
}

.upload-placeholder p {
  margin: 0;
  color: #6b7280;
  font-size: 16px;
}

.file-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.file-details {
  text-align: left;
}

.file-name {
  display: block;
  font-weight: 600;
  color: #1f2937;
}

.file-size {
  display: block;
  font-size: 14px;
  color: #6b7280;
}

.btn-clear {
  background: none;
  border: none;
  cursor: pointer;
  color: #ef4444;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.2s ease;
}

.btn-clear:hover {
  background-color: #fee2e2;
}

.btn-clear svg {
  width: 20px;
  height: 20px;
}

.upload-controls {
  margin-top: 20px;
  text-align: center;
}

.btn-upload {
  background-color: #3b82f6;
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.2s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-upload:disabled {
  background-color: #93c5fd;
  cursor: not-allowed;
}

.btn-upload:hover:not(:disabled) {
  background-color: #2563eb;
}

.btn-upload svg {
  width: 18px;
  height: 18px;
}

.upload-progress {
  margin-top: 20px;
}

.progress-bar-container {
  width: 100%;
  height: 8px;
  background-color: #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background-color: #3b82f6;
  transition: width 0.3s ease;
}

.progress-text {
  display: block;
  text-align: center;
  margin-top: 8px;
  color: #6b7280;
  font-size: 14px;
}

.upload-message {
  margin-top: 20px;
  padding: 12px;
  border-radius: 6px;
  text-align: center;
}

.message-success {
  background-color: #d1fae5;
  color: #065f46;
}

.message-error {
  background-color: #fee2e2;
  color: #991b1b;
}

.file-preview {
  margin-top: 20px;
  padding: 12px;
  border-radius: 6px;
  background-color: #f3f4f6;
  border: 1px solid #e5e7eb;
  max-height: 260px;
  overflow: auto;
  text-align: left;
}

.file-preview-title {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 8px;
}

.file-preview-content {
  white-space: pre-wrap;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, 'Liberation Mono', 'Courier New', monospace;
  font-size: 13px;
  color: #4b5563;
}
</style>