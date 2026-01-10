<template>
  <div class="smart-assistant" ref="assistantRoot">
    <!-- 主要容器：Live2D模型和输入框重叠布局 -->
    <div class="assistant-container" ref="assistantContainer">
      <!-- Live2D 模型区域 -->
      <div class="live2d-area" id="live2d-container">
        <!-- Live2D 模型将在这里渲染 -->
      </div>

      <!-- 对话气泡 - 定位在模型头部鼻子位置 -->
      <div v-if="currentBubble.show" class="speech-bubble" :class="{ long: isLongMessage }" ref="speechBubble">
        <div class="bubble-content">
          <p>{{ currentBubble.message }}</p>
        </div>
        <div class="bubble-arrow"></div>
      </div>

      <!-- 输入区域 - 覆盖在模型下方正中间 -->
      <div class="input-overlay">
        <div class="input-container">
          <input
            v-model="userInput"
            @keyup.enter="sendMessage"
            type="text"
            placeholder="和AI助手对话..."
            class="message-input"
            ref="messageInput"
          >
          <button @click="sendMessage" class="send-button" :disabled="!userInput.trim() || isTyping">
            <i class="fa fa-paper-plane"></i>
          </button>
          <button @click="openRagPanel" class="debug-button" title="RAG调试工具">
            <i class="fa fa-search"></i>
            <span class="debug-label">RAG</span>
          </button>
        </div>
        <div v-if="isTyping" class="typing-indicator">
          <span>AI正在思考...</span>
        </div>
      </div>
    </div>

    <!-- 黑板下拉面板 -->
    <div v-if="blackboard.show" class="blackboard" :class="{ active: blackboard.active }">
      <div class="blackboard-header">
        <span>AI回复</span>
        <button @click="closeBlackboard" class="close-btn">
          <i class="fa fa-times"></i>
        </button>
      </div>
      <div class="blackboard-content">
        <div class="message">{{ blackboard.message }}</div>
      </div>
    </div>

    <!-- RAG调试面板 -->
    <div v-if="ragPanel.show" class="rag-panel" :class="{ active: ragPanel.active }">
      <div class="rag-header">
        <span>RAG调试工具</span>
        <button @click="closeRagPanel" class="close-btn">
          <i class="fa fa-times"></i>
        </button>
      </div>
      <div class="rag-content">
        <div class="rag-tabs">
          <button
            :class="{ active: ragActiveTab === 'retrieve' }"
            @click="ragActiveTab = 'retrieve'"
            class="tab-btn"
          >
            检索测试
          </button>
          <button
            :class="{ active: ragActiveTab === 'generate' }"
            @click="ragActiveTab = 'generate'"
            class="tab-btn"
          >
            生成测试
          </button>
        </div>

        <div class="rag-input-section">
          <div class="input-group">
            <label>查询文本：</label>
            <input
              v-model="ragQuery"
              type="text"
              placeholder="输入要检索的问题..."
              class="rag-input"
            >
          </div>
          <div class="input-group">
            <label>用户ID：</label>
            <input
              v-model="ragUserId"
              type="number"
              placeholder="用户ID"
              class="rag-input small"
            >
          </div>
          <div class="input-group">
            <label>返回数量：</label>
            <input
              v-model="ragTopK"
              type="number"
              placeholder="Top-K"
              class="rag-input small"
              min="1"
              max="20"
            >
          </div>
          <button
            @click="executeRagQuery"
            class="rag-submit-btn"
            :disabled="!ragQuery.trim() || isRagLoading"
          >
            {{ isRagLoading ? '检索中...' : '执行查询' }}
          </button>
        </div>

        <div v-if="ragResult" class="rag-result">
          <h4>查询结果：</h4>
          <div class="result-content">
            <pre>{{ JSON.stringify(ragResult, null, 2) }}</pre>
          </div>
        </div>

        <div v-if="ragError" class="rag-error">
          <p><strong>错误：</strong>{{ ragError }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'SmartAssistant',
  data() {
    return {
      userInput: '',
      isTyping: false,
      currentBubble: {
        show: false,
        message: ''
      },
      blackboard: {
        show: false,
        active: false,
        message: ''
      },
      live2dWidget: null,
      isInitialized: false,
      bubbleTimer: null,
      characterRect: null,
      // RAG调试相关状态
      ragPanel: {
        show: false,
        active: false
      },
      ragActiveTab: 'retrieve',
      ragQuery: '',
      ragUserId: 1,
      ragTopK: 5,
      ragResult: null,
      ragError: null,
      isRagLoading: false
    }
  },
  computed: {
    isLongMessage() {
      return this.currentBubble.message && this.currentBubble.message.length > 100
    }
  },
  mounted() {
    this.initLive2D()
    this.showWelcomeMessage()
    // 监听窗口大小变化，重新计算气泡位置
    window.addEventListener('resize', this.updateBubblePosition)
  },

  beforeUnmount() {
    window.removeEventListener('resize', this.updateBubblePosition)
    if (this.bubbleTimer) {
      clearTimeout(this.bubbleTimer)
    }
  },
  methods: {
    initLive2D() {
      // 加载Live2D widget库
      if (window.L2Dwidget) {
        this.initializeLive2D()
      } else {
        const script = document.createElement('script')
        script.src = 'https://cdn.jsdelivr.net/npm/live2d-widget@3.0.4/lib/L2Dwidget.min.js'
        script.onload = () => {
          this.initializeLive2D()
        }
        document.head.appendChild(script)
      }
    },

    initializeLive2D() {
      try {
        // 初始化Live2D widget
        window.L2Dwidget.init({
          model: {
            jsonPath: 'https://cdn.jsdelivr.net/npm/live2d-widget-model-shizuku@1.0.5/assets/shizuku.model.json',
            // 整体缩小模型尺寸
            scale: 0.8
          },
          display: {
            position: 'left', // 放在左侧
            width: 150,
            height: 210,
            hOffset: 0,
            vOffset: -30 // 向上偏移，为输入框留出空间
          },
          mobile: {
            show: true,
            scale: 0.5
          },
          react: {
            opacityDefault: 0.9,
            opacityOnHover: 1
          },
          // 关闭 Live2D 自带的调试边框和对话框
          dev: {
            border: false
          },
          dialog: {
            enable: false
          }
        })

        this.live2dWidget = window.L2Dwidget
        this.isInitialized = true

        // 监听Live2D点击事件
        this.addLive2DClickListener()

      } catch (error) {
        console.error('Live2D initialization failed:', error)
        // 如果Live2D加载失败，显示占位符
        this.showFallbackAvatar()
      }
    },

    addLive2DClickListener() {
      // 监听Live2D容器的点击事件
      const container = document.getElementById('live2d-container')
      if (container) {
        container.addEventListener('click', () => {
          this.showRandomMessage()
        })
      }
    },

    updateBubblePosition() {
      // 更新气泡位置：与Live2D人物头部鼻子位置对齐，并放在人物右上侧，避免与人物重叠
      this.$nextTick(() => {
        const container = this.$refs.assistantContainer
        if (container && this.currentBubble.show) {
          const rect = container.getBoundingClientRect()
          this.characterRect = rect

          // 经验值：人物头部大约在高度的 30%〜35%，这里取 0.32 作为鼻子高度
          const noseY = rect.top + rect.height * 0.32
          // 缩小模型后，气泡向右偏移可以稍微减小，避免过于远离人物
          const bubbleX = rect.right + 16
          const bubbleY = noseY - 10

          const bubble = this.$refs.speechBubble
          if (bubble) {
            bubble.style.position = 'fixed'
            bubble.style.left = `${bubbleX}px`
            bubble.style.top = `${bubbleY}px`
            // 以气泡左侧中点大致对准鼻子位置
            bubble.style.transform = 'translateY(-50%)'
            bubble.style.zIndex = '100000'
          }
        }
      })
    },

    parseActionMarkers(reply) {
      // 解析动作标记：[ACTION:action_name]content[/ACTION]
      const actionRegex = /^\[ACTION:(\w+)\](.*)\[\/ACTION\]$/
      const match = reply.match(actionRegex)

      if (match) {
        const action = match[1]
        const cleanReply = match[2]
        return { cleanReply, action }
      }

      return { cleanReply: reply, action: 'default' }
    },

    triggerLive2DAction(action) {
      if (!this.live2dWidget || !this.isInitialized) return

      try {
        // 根据动作类型触发不同的Live2D动作
        switch (action) {
          case 'happy':
            this.playMotion('happy')
            break
          case 'think':
            this.playMotion('think')
            break
          case 'surprise':
            this.playMotion('surprise')
            break
          case 'sad':
            this.playMotion('sad')
            break
          case 'greet':
            this.playMotion('greet')
            break
          case 'help':
            this.playMotion('help')
            break
          default:
            this.playMotion('idle')
        }
      } catch (error) {
        console.warn('Live2D action trigger failed:', error)
      }
    },

    playMotion(motionType) {
      // Live2D widget 动作触发
      // 注意：不同版本的Live2D widget API可能不同
      // 这里使用通用方法尝试触发动作

      if (window.L2Dwidget && typeof window.L2Dwidget.playMotion === 'function') {
        // 如果widget支持playMotion方法
        window.L2Dwidget.playMotion(motionType)
      } else if (window.live2d && typeof window.live2d.playMotion === 'function') {
        // 备选API
        window.live2d.playMotion(motionType)
      } else {
        // 如果不支持特定动作，通过点击事件模拟表情变化
        this.simulateEmotion(motionType)
      }
    },

    simulateEmotion(emotion) {
      // 通过改变模型的样式或触发事件来模拟表情
      const container = document.getElementById('live2d-container')

      if (container) {
        // 移除之前的表情类
        container.className = container.className.replace(/emotion-\w+/g, '').trim()

        // 添加新表情类
        container.classList.add(`emotion-${emotion}`)

        // 几秒后移除表情类
        setTimeout(() => {
          container.classList.remove(`emotion-${emotion}`)
        }, 3000)
      }
    },

    showFallbackAvatar() {
      const container = document.getElementById('live2d-container')
      if (container) {
        container.innerHTML = `
          <div class="fallback-avatar">
            <img src="https://picsum.photos/id/237/150/200" alt="AI助手" class="avatar-image">
            <div class="avatar-name">AI助手</div>
          </div>
        `
      }
    },

    showWelcomeMessage() {
      setTimeout(() => {
        this.showBubbleMessage('你好！我是你的AI助手，有什么可以帮你的吗？')
      }, 2000)
    },

    showBubbleMessage(message, duration = 5000) {
      // 检查消息长度
      if (message.length > 150) {
        // 长消息使用黑板
        this.showBlackboard(message)
        return
      }

      this.currentBubble.message = message
      this.currentBubble.show = true

      // 更新气泡位置
      this.updateBubblePosition()

      // 自动隐藏
      if (duration > 0) {
        if (this.bubbleTimer) {
          clearTimeout(this.bubbleTimer)
        }
        this.bubbleTimer = setTimeout(() => {
          this.hideBubble()
        }, duration)
      }
    },

    hideBubble() {
      this.currentBubble.show = false
    },

    showBlackboard(message) {
      this.blackboard.message = message
      this.blackboard.show = true

      // 使用nextTick确保DOM更新后再添加动画
      this.$nextTick(() => {
        setTimeout(() => {
          this.blackboard.active = true
        }, 100)
      })
    },

    closeBlackboard() {
      this.blackboard.active = false
      setTimeout(() => {
        this.blackboard.show = false
      }, 300)
    },

    // RAG调试相关方法
    openRagPanel() {
      this.ragPanel.show = true
      this.ragPanel.active = true
      this.ragResult = null
      this.ragError = null
    },

    closeRagPanel() {
      this.ragPanel.active = false
      setTimeout(() => {
        this.ragPanel.show = false
      }, 300)
    },

    async executeRagQuery() {
      if (!this.ragQuery.trim()) return

      this.isRagLoading = true
      this.ragResult = null
      this.ragError = null

      try {
        const endpoint = this.ragActiveTab === 'retrieve' ? '/api/rag/retrieve' : '/api/rag/generate'
        const response = await axios.post(endpoint, {
          query: this.ragQuery,
          userId: parseInt(this.ragUserId),
          topK: parseInt(this.ragTopK)
        })

        if (response.data.success) {
          this.ragResult = response.data.data
        } else {
          this.ragError = response.data.error || '请求失败'
        }
      } catch (error) {
        this.ragError = error.response?.data?.error || error.message || '网络请求失败'
      } finally {
        this.isRagLoading = false
      }
    },

    showRandomMessage() {
      const messages = [
        '有什么我可以帮助你的吗？',
        '今天过得怎么样？',
        '需要我帮你管理任务吗？',
        '想聊点什么有趣的话题吗？',
        '有什么问题尽管问我！'
      ]
      const randomMsg = messages[Math.floor(Math.random() * messages.length)]
      this.showBubbleMessage(randomMsg)
    },

    async sendMessage() {
      if (!this.userInput.trim()) return

      const message = this.userInput.trim()
      this.userInput = ''
      this.isTyping = true

      // 显示思考状态
      this.showBubbleMessage('正在思考中...', 0)

      try {
        // 调用后端统一聊天接口（由 Java 后端通过 gRPC 转发到 Python Agent）
        const response = await axios.post('/api/chat', {
          message: message
        }, {
          headers: {
            'Content-Type': 'application/json'
          }
        })

        if (response.data && response.data.success) {
          const rawReply = response.data.response
          this.hideBubble() // 隐藏思考状态
          this.isTyping = false

          // 解析动作标记
          const { cleanReply, action } = this.parseActionMarkers(rawReply)

          // 触发Live2D动作
          this.triggerLive2DAction(action)

          // 检查回复长度
          if (cleanReply.length > 150) {
            this.showBlackboard(cleanReply)
          } else {
            this.showBubbleMessage(cleanReply)
          }
        } else {
          this.isTyping = false
          this.showBubbleMessage('抱歉，我暂时无法回应，请稍后再试。')
        }
      } catch (error) {
        console.error('Agent API call failed:', error)
        this.isTyping = false
        this.showBubbleMessage('网络连接出现问题，请检查Agent服务是否启动。')
      }
    }
  }
}
</script>

<style scoped>
.smart-assistant {
  position: fixed;
  left: 20px;
  bottom: 20px;
  z-index: 100000; /* 整个助手始终压在Live2D默认canvas之上 */
}

/* 提高自身层级，压住 Live2D 默认容器 */
:deep(#live2d-widget) {
  z-index: 1 !important;        /* 始终在助手容器下面 */
  border: none !important;
  outline: none !important;
}

:deep(#live2dcanvas),
:deep(canvas[id^="live2d"]) {
  pointer-events: none;         /* 避免拦截输入框点击 */
  border: none !important;
  outline: none !important;
}

/* 主要容器 - 包含模型和输入框 */
.assistant-container {
  position: relative;
  width: 170px;
  height: 340px; /* 包含人物和桌面区域 */
  border: none;
  outline: none;
}

/* Live2D 区域 */
.live2d-area {
  width: 150px;
  height: 210px;
  position: absolute;
  top: 0;
  left: 0;
  z-index: 1;
  border: none;
  outline: none;
}

/* 输入框覆盖层 - 覆盖在模型下方正中间 */
.input-overlay {
  position: absolute;
  bottom: 0;           /* 与容器底部对齐，贴着桌面 */
  left: 50%;           /* 严格以人物容器中心对齐 */
  transform: translateX(-50%);
  z-index: 2;          /* 高于Live2D模型 */
  width: 190px;        /* 略宽，刚好盖住双手 */
}

.fallback-avatar {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.avatar-image {
  width: 120px;
  height: 160px;
  border-radius: 10px;
  object-fit: cover;
  margin-bottom: 10px;
}

.avatar-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

/* 对话气泡 - 动态定位 */
.speech-bubble {
  position: fixed; /* 使用固定定位，可以精确控制位置 */
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 12px 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  max-width: 280px;
  animation: bubbleAppear 0.3s ease-out;
  z-index: 100000; /* 保证永远在模型之上 */
}

.speech-bubble.long {
  max-width: 350px;
}

.bubble-content p {
  margin: 0;
  color: #333;
  line-height: 1.4;
  font-size: 14px;
}

.bubble-arrow {
  position: absolute;
  top: 50%;
  left: -8px;
  transform: translateY(-50%);
  width: 0;
  height: 0;
  border-top: 8px solid transparent;
  border-bottom: 8px solid transparent;
  border-right: 8px solid rgba(255, 255, 255, 0.95);
}

@keyframes bubbleAppear {
  from {
    opacity: 0;
    transform: translateX(10px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateX(0) scale(1);
  }
}

/* 输入框覆盖层 */
.input-overlay {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  z-index: 2;
  display: flex;
  justify-content: center;
}

.input-container {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 25px;
  padding: 8px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  position: relative;
  width: 160px; /* 适应覆盖布局 */
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 调试/关闭等 FontAwesome 图标统一为深色，避免在浅色背景上看不见 */
.input-container .debug-button i,
.rag-panel .rag-header .close-btn i {
  color: #111827;
}

.debug-button {
  background: #f9fafb;
  border-radius: 999px;
  border: 1px solid #e5e7eb;
  padding: 4px 8px;
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  font-size: 11px;
  color: #111827;
}

.debug-button:hover {
  background: #e5e7eb;
}

.debug-label {
  font-weight: 500;
}

.message-input {
  flex: 1;
  border: none;
  outline: none;
  padding: 8px 12px;
  font-size: 14px;
  background: transparent;
  color: #333;
}

.message-input::placeholder {
  color: #999;
}

.send-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 50%;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 12px;
}

.send-button:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.send-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 打字指示器 */
.typing-indicator {
  position: absolute;
  top: -35px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 4px 12px;
  border-radius: 15px;
  font-size: 12px;
  animation: fadeIn 0.3s ease;
  white-space: nowrap;
  z-index: 1001;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(5px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

/* 黑板组件 */
.blackboard {
  position: fixed;
  top: -100%;
  left: 50%;
  transform: translateX(-50%);
  width: 90%;
  max-width: 600px;
  background: linear-gradient(135deg, #2d3748 0%, #1a202c 100%);
  border-radius: 15px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
  z-index: 2000;
  transition: top 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
  border: 2px solid rgba(255, 255, 255, 0.1);
}

.blackboard.active {
  top: 20px;
}

.blackboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.05);
  border-radius: 15px 15px 0 0;
}

.blackboard-header span {
  color: #fff;
  font-weight: 600;
  font-size: 16px;
}

.close-btn {
  background: none;
  border: none;
  color: #fff;
  font-size: 18px;
  cursor: pointer;
  padding: 5px;
  border-radius: 50%;
  transition: background-color 0.2s;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

.blackboard-content {
  padding: 20px;
  max-height: 400px;
  overflow-y: auto;
}

.message {
  color: #fff;
  line-height: 1.6;
  font-size: 15px;
  white-space: pre-wrap;
}

/* Live2D 表情动画 */
.live2d-area.emotion-happy {
  animation: happyBounce 0.6s ease-in-out;
}

.live2d-area.emotion-think {
  animation: thinkPulse 2s ease-in-out infinite;
}

.live2d-area.emotion-surprise {
  animation: surpriseShake 0.5s ease-in-out;
}

.live2d-area.emotion-sad {
  animation: sadDroop 1s ease-in-out;
}

.live2d-area.emotion-greet {
  animation: greetWave 1s ease-in-out;
}

.live2d-area.emotion-help {
  animation: helpGlow 1.5s ease-in-out;
}

@keyframes happyBounce {
  0%, 20%, 50%, 80%, 100% { transform: translateY(0); }
  40% { transform: translateY(-10px); }
  60% { transform: translateY(-5px); }
}

@keyframes thinkPulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.8; transform: scale(0.98); }
}

@keyframes surpriseShake {
  0%, 100% { transform: translateX(0); }
  10%, 30%, 50%, 70%, 90% { transform: translateX(-2px); }
  20%, 40%, 60%, 80% { transform: translateX(2px); }
}

@keyframes sadDroop {
  0% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(2px) rotate(-1deg); }
  100% { transform: translateY(0) rotate(0deg); }
}

@keyframes greetWave {
  0%, 100% { transform: rotate(0deg); }
  25% { transform: rotate(-5deg); }
  75% { transform: rotate(5deg); }
}

@keyframes helpGlow {
  0%, 100% { box-shadow: 0 0 10px rgba(99, 102, 241, 0.3); }
  50% { box-shadow: 0 0 20px rgba(99, 102, 241, 0.6); }
}

/* RAG调试面板样式 */
.rag-panel {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 90%;
  max-width: 800px;
  height: 80%;
  max-height: 600px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.3);
  z-index: 10000;
  opacity: 0;
  visibility: hidden;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
}

.rag-panel.active {
  opacity: 1;
  visibility: visible;
}

.rag-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e5e7eb;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 12px 12px 0 0;
}

.rag-header .close-btn {
  background: none;
  border: none;
  color: white;
  font-size: 18px;
  cursor: pointer;
  padding: 5px;
  border-radius: 50%;
  transition: background-color 0.2s;
}

.rag-header .close-btn:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.rag-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.rag-tabs {
  display: flex;
  margin-bottom: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.tab-btn {
  padding: 10px 20px;
  border: none;
  background: none;
  cursor: pointer;
  font-weight: 500;
  color: #6b7280;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}

.tab-btn.active {
  color: #667eea;
  border-bottom-color: #667eea;
}

.rag-input-section {
  margin-bottom: 20px;
}

.input-group {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.input-group label {
  min-width: 80px;
  font-weight: 500;
  color: #374151;
  margin-right: 10px;
}

.rag-input {
  flex: 1;
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s;
}

.rag-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.rag-input.small {
  max-width: 100px;
}

.rag-submit-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 6px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.rag-submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.rag-submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.rag-result, .rag-error {
  margin-top: 20px;
  padding: 15px;
  border-radius: 6px;
}

.rag-result {
  background-color: #f0f9ff;
  border: 1px solid #bae6fd;
}

.rag-result h4 {
  margin: 0 0 10px 0;
  color: #0369a1;
}

.result-content pre {
  background: white;
  padding: 10px;
  border-radius: 4px;
  overflow-x: auto;
  font-size: 12px;
  color: #374151;
}

.rag-error {
  background-color: #fef2f2;
  border: 1px solid #fecaca;
  color: #dc2626;
}

.debug-button {
  margin-left: 8px;
  padding: 8px 12px;
  background: #f3f4f6;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.2s;
}

.debug-button:hover {
  background: #e5e7eb;
  color: #374151;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .smart-assistant {
    left: 10px;
    bottom: 10px;
  }

  .live2d-area {
    width: 150px;
    height: 210px;
  }

  .assistant-container {
    width: 150px;
    height: 320px;
  }

  .speech-bubble {
    max-width: 250px;
  }

  .speech-bubble.long {
    max-width: 300px;
  }

  .blackboard {
    width: 95%;
  }
}
</style>
