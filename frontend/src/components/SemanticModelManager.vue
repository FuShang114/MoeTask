<template>
  <div class="semantic-model-manager">
    <div class="header">
      <h2>语义模型管理</h2>
      <button @click="showCreateDialog = true" class="create-btn">
        <i class="fa fa-plus"></i> 添加模型
      </button>
    </div>

    <div class="model-list">
      <div
        v-for="model in models"
        :key="model.id"
        class="model-card"
        :class="{ inactive: model.status !== 'active' }"
      >
        <div class="model-header">
          <h3>{{ model.name }}</h3>
          <div class="model-actions">
            <button @click="testConnection(model)" class="test-btn" title="测试连接">
              <i class="fa fa-plug"></i>
              <span class="action-label">测试</span>
            </button>
            <button @click="toggleStatus(model)" class="status-btn" :title="model.status === 'active' ? '停用' : '激活'">
              <i :class="model.status === 'active' ? 'fa fa-pause' : 'fa fa-play'"></i>
              <span class="action-label">{{ model.status === 'active' ? '停用' : '启用' }}</span>
            </button>
            <button @click="editModel(model)" class="edit-btn" title="编辑">
              <i class="fa fa-edit"></i>
              <span class="action-label">编辑</span>
            </button>
            <button @click="deleteModel(model)" class="delete-btn" title="删除">
              <i class="fa fa-trash"></i>
              <span class="action-label">删除</span>
            </button>
          </div>
        </div>

        <div class="model-info">
          <div class="info-row">
            <span class="label">类型:</span>
            <span class="value">{{ getModelTypeName(model.modelType) }}</span>
          </div>
          <div class="info-row">
            <span class="label">模型:</span>
            <span class="value">{{ model.modelName }}</span>
          </div>
          <div class="info-row" v-if="model.dimensions">
            <span class="label">维度:</span>
            <span class="value">{{ model.dimensions }}</span>
          </div>
          <div class="info-row">
            <span class="label">状态:</span>
            <span class="value status" :class="model.status">{{ getStatusName(model.status) }}</span>
          </div>
          <div class="info-row" v-if="model.lastUsedAt">
            <span class="label">最后使用:</span>
            <span class="value">{{ formatDate(model.lastUsedAt) }}</span>
          </div>
        </div>

        <div v-if="model.description" class="model-description">
          {{ model.description }}
        </div>
      </div>
    </div>

    <!-- 创建/编辑对话框 -->
    <div v-if="showCreateDialog || showEditDialog" class="modal-overlay" @click="closeDialog">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ showCreateDialog ? '添加语义模型' : '编辑语义模型' }}</h3>
          <button @click="closeDialog" class="close-modal-btn">
            <i class="fa fa-times"></i>
          </button>
        </div>

        <form @submit.prevent="saveModel" class="model-form">
          <div class="form-group">
            <label>模型名称 *</label>
            <input
              v-model="currentModel.name"
              type="text"
              required
              placeholder="为模型取一个易记的名字"
            >
          </div>

          <div class="form-group">
            <label>模型类型 *</label>
            <select v-model="currentModel.modelType" required @change="onModelTypeChange">
              <option value="">请选择模型类型</option>
              <option value="sentence-transformers">Sentence Transformers (本地)</option>
              <option value="openai">OpenAI</option>
              <option value="huggingface">Hugging Face</option>
              <option value="custom">自定义API</option>
            </select>
          </div>

          <div class="form-group">
            <label>具体模型名称 *</label>
            <input
              v-model="currentModel.modelName"
              type="text"
              required
              :placeholder="getModelNamePlaceholder()"
            >
          </div>

          <div v-if="currentModel.modelType === 'openai' || currentModel.modelType === 'custom'" class="form-group">
            <label>API端点URL</label>
            <input
              v-model="currentModel.endpointUrl"
              type="url"
              :placeholder="getEndpointPlaceholder()"
            >
          </div>

          <div v-if="currentModel.modelType === 'openai' || currentModel.modelType === 'huggingface' || currentModel.modelType === 'custom'" class="form-group">
            <label>API密钥</label>
            <input
              v-model="currentModel.apiKey"
              type="password"
              :placeholder="getApiKeyPlaceholder()"
            >
          </div>

          <div class="form-group">
            <label>向量维度</label>
            <input
              v-model.number="currentModel.dimensions"
              type="number"
              placeholder="向量维度（可选）"
              min="1"
            >
          </div>

          <div class="form-group">
            <label>描述</label>
            <textarea
              v-model="currentModel.description"
              placeholder="模型的简要描述"
              rows="3"
            ></textarea>
          </div>

          <div class="form-actions">
            <button type="button" @click="closeDialog" class="cancel-btn">取消</button>
            <button type="submit" class="submit-btn" :disabled="isSaving">
              {{ isSaving ? '保存中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 删除确认对话框 -->
    <div v-if="showDeleteDialog" class="modal-overlay" @click="cancelDelete">
      <div class="modal-content small" @click.stop>
        <div class="modal-header">
          <h3>确认删除</h3>
        </div>
        <div class="delete-confirm">
          <p>确定要删除模型 <strong>{{ modelToDelete?.name }}</strong> 吗？</p>
          <p class="warning">此操作不可撤销。</p>
        </div>
        <div class="form-actions">
          <button @click="cancelDelete" class="cancel-btn">取消</button>
          <button @click="confirmDelete" class="delete-confirm-btn" :disabled="isDeleting">
            {{ isDeleting ? '删除中...' : '确认删除' }}
          </button>
        </div>
      </div>
    </div>
  </div>

  <!-- 轻量级提示气泡 -->
  <div
    v-if="toast.show"
    class="model-toast"
    :class="toast.type"
  >
    {{ toast.message }}
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'SemanticModelManager',
  data() {
    return {
      models: [],
      loading: false,
      showCreateDialog: false,
      showEditDialog: false,
      showDeleteDialog: false,
      isSaving: false,
      isDeleting: false,
      modelToDelete: null,
      currentModel: {
        id: null,
        name: '',
        modelType: '',
        modelName: '',
        endpointUrl: '',
        apiKey: '',
        dimensions: null,
        description: ''
      },
      // 简单的非阻塞提示气泡
      toast: {
        show: false,
        message: '',
        type: 'success' // success | error
      },
      toastTimer: null
    }
  },
  mounted() {
    this.loadModels()
  },
  methods: {
    async loadModels() {
      try {
        this.loading = true
        const response = await axios.get('/api/semantic-models')
        if (response.data) {
          this.models = response.data
        }
      } catch (error) {
        console.error('加载模型列表失败:', error)
        this.showToast('加载模型列表失败', 'error')
      } finally {
        this.loading = false
      }
    },

    getModelTypeName(type) {
      const typeMap = {
        'sentence-transformers': '本地模型',
        'openai': 'OpenAI',
        'huggingface': 'Hugging Face',
        'custom': '自定义API'
      }
      return typeMap[type] || type
    },

    getStatusName(status) {
      const statusMap = {
        'active': '激活',
        'inactive': '未激活',
        'error': '错误'
      }
      return statusMap[status] || status
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleString('zh-CN')
    },

    async testConnection(model) {
      try {
        const response = await axios.post(`/api/semantic-models/${model.id}/test-connection`)
        if (response.data.success) {
          this.showToast('连接测试成功', 'success')
        } else {
          this.showToast('连接测试失败', 'error')
        }
      } catch (error) {
        this.showToast('连接测试失败', 'error')
      }
    },

    async toggleStatus(model) {
      try {
        const response = await axios.patch(`/api/semantic-models/${model.id}/toggle-status`)
        if (response.data) {
          // 更新本地数据
          const index = this.models.findIndex(m => m.id === model.id)
          if (index !== -1) {
            this.models[index] = response.data
          }
          this.showToast(`模型已${response.data.status === 'active' ? '激活' : '停用'}`, 'success')
        }
      } catch (error) {
        this.showToast('状态切换失败', 'error')
      }
    },

    editModel(model) {
      this.currentModel = { ...model }
      this.showEditDialog = true
    },

    deleteModel(model) {
      this.modelToDelete = model
      this.showDeleteDialog = true
    },

    async confirmDelete() {
      if (!this.modelToDelete) return

      try {
        this.isDeleting = true
        await axios.delete(`/api/semantic-models/${this.modelToDelete.id}`)
        this.models = this.models.filter(m => m.id !== this.modelToDelete.id)
        this.showToast('模型删除成功', 'success')
        this.closeDeleteDialog()
      } catch (error) {
        this.showToast('删除失败', 'error')
      } finally {
        this.isDeleting = false
      }
    },

    cancelDelete() {
      this.modelToDelete = null
      this.showDeleteDialog = false
    },

    closeDeleteDialog() {
      this.showDeleteDialog = false
      this.modelToDelete = null
    },

    closeDialog() {
      this.showCreateDialog = false
      this.showEditDialog = false
      this.resetForm()
    },

    resetForm() {
      this.currentModel = {
        id: null,
        name: '',
        modelType: '',
        modelName: '',
        endpointUrl: '',
        apiKey: '',
        dimensions: null,
        description: ''
      }
    },

    onModelTypeChange() {
      // 根据模型类型重置相关字段
      if (this.currentModel.modelType === 'sentence-transformers') {
        this.currentModel.endpointUrl = ''
        this.currentModel.apiKey = ''
      }
    },

    getModelNamePlaceholder() {
      switch (this.currentModel.modelType) {
        case 'sentence-transformers':
          return '例如: all-MiniLM-L6-v2'
        case 'openai':
          return '例如: text-embedding-ada-002'
        case 'huggingface':
          return 'Hugging Face模型ID'
        default:
          return '模型名称'
      }
    },

    getEndpointPlaceholder() {
      switch (this.currentModel.modelType) {
        case 'openai':
          return 'https://api.openai.com/v1/embeddings'
        case 'custom':
          return 'API端点URL'
        default:
          return ''
      }
    },

    getApiKeyPlaceholder() {
      switch (this.currentModel.modelType) {
        case 'openai':
          return 'sk-...'
        case 'huggingface':
          return 'hf_...'
        default:
          return 'API密钥'
      }
    },

    async saveModel() {
      try {
        this.isSaving = true
        let response

        if (this.showCreateDialog) {
          response = await axios.post('/api/semantic-models', this.currentModel)
        } else {
          response = await axios.put(`/api/semantic-models/${this.currentModel.id}`, this.currentModel)
        }

        if (response.data) {
          if (this.showCreateDialog) {
            this.models.push(response.data)
          } else {
            const index = this.models.findIndex(m => m.id === response.data.id)
            if (index !== -1) {
              this.models[index] = response.data
            }
          }
          // 不直接关闭弹窗，只给出非阻塞提示
          this.showToast('保存成功', 'success')
        }
      } catch (error) {
        const message = error.response?.data?.message || '保存失败'
        this.showToast(message, 'error')
      } finally {
        this.isSaving = false
      }
    },

    showToast(message, type = 'success') {
      this.toast.message = message
      this.toast.type = type
      this.toast.show = true

      if (this.toastTimer) {
        clearTimeout(this.toastTimer)
      }
      this.toastTimer = setTimeout(() => {
        this.toast.show = false
        this.toastTimer = null
      }, 3000)
    }
  }
}
</script>

<style scoped>
.semantic-model-manager {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.header h2 {
  margin: 0;
  color: #1f2937;
}

.create-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}

.create-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.model-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.model-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.2s;
  border: 2px solid #e5e7eb;
}

.model-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.model-card.inactive {
  opacity: 0.7;
  border-color: #f3f4f6;
}

.model-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.model-header h3 {
  margin: 0;
  color: #1f2937;
  font-size: 18px;
}

.model-actions {
  display: flex;
  gap: 6px;
}

.model-actions button {
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  padding: 4px 8px;
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  font-size: 12px;
  color: #374151;
}

.test-btn {
  color: #059669;
}

.test-btn:hover {
  background-color: #ecfdf5;
}

.status-btn {
  color: #7c3aed;
}

.status-btn:hover {
  background-color: #f3e8ff;
}

.edit-btn {
  color: #0891b2;
}

.edit-btn:hover {
  background-color: #ecfeff;
}

.delete-btn {
  color: #dc2626;
}

.delete-btn:hover {
  background-color: #fef2f2;
}

.action-label {
  font-size: 12px;
  line-height: 1;
}

.model-info {
  margin-bottom: 15px;
}

.info-row {
  display: flex;
  margin-bottom: 8px;
  font-size: 14px;
}

.label {
  font-weight: 500;
  color: #6b7280;
  min-width: 60px;
}

.value {
  color: #374151;
  margin-left: 8px;
}

.value.status.active {
  color: #059669;
  font-weight: 500;
}

.value.status.inactive {
  color: #6b7280;
}

.value.status.error {
  color: #dc2626;
}

.model-description {
  font-size: 14px;
  color: #6b7280;
  line-height: 1.5;
}

/* 图标统一为深色，避免在浅色背景上看不见 */
.model-actions button i,
.header .create-btn i {
  color: #111827;
}

/* 右下角轻量提示气泡 */
.model-toast {
  position: fixed;
  right: 20px;
  bottom: 24px;
  padding: 10px 16px;
  border-radius: 6px;
  color: #ffffff;
  font-size: 0.9rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  z-index: 9999;
  background: #111827;
}

.model-toast.success {
  background: #16a34a;
}

.model-toast.error {
  background: #dc2626;
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-content.small {
  max-width: 400px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h3 {
  margin: 0;
  color: #1f2937;
}

.close-modal-btn {
  background: none;
  border: none;
  color: #6b7280;
  font-size: 24px;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
}

.close-modal-btn:hover {
  background-color: #f3f4f6;
}

.model-form {
  padding: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-weight: 500;
  color: #374151;
  margin-bottom: 6px;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 30px;
}

.cancel-btn {
  padding: 10px 20px;
  background: #f3f4f6;
  color: #374151;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}

.cancel-btn:hover {
  background: #e5e7eb;
}

.submit-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.delete-confirm-btn {
  padding: 10px 20px;
  background: #dc2626;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}

.delete-confirm-btn:hover:not(:disabled) {
  background: #b91c1c;
}

.delete-confirm {
  padding: 24px;
  text-align: center;
}

.delete-confirm p {
  margin: 0 0 10px 0;
  color: #374151;
}

.warning {
  color: #dc2626;
  font-weight: 500;
}

@media (max-width: 768px) {
  .semantic-model-manager {
    padding: 15px;
  }

  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .model-list {
    grid-template-columns: 1fr;
  }

  .modal-content {
    width: 95%;
    margin: 20px;
  }

  .model-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .model-actions {
    align-self: flex-end;
  }
}
</style>
