<template>
  <div class="page-container">
    <div class="page-header">
      <h2>AI 助手</h2>
    </div>
    <div class="chat-container card">
      <div class="chat-messages" ref="messagesRef">
        <div class="chat-welcome">
          <p>你好！我是小爱，社区志愿者管理系统的智能管家。有什么可以帮你的吗？</p>
        </div>
        <div v-for="(msg, idx) in messages" :key="idx" class="chat-msg" :class="msg.role">
          <div class="msg-avatar">{{ msg.role === 'user' ? '我' : '小爱' }}</div>
          <div class="msg-content">
            <div v-if="msg.role === 'assistant'" v-html="msg.content"></div>
            <div v-else>{{ msg.content }}</div>
          </div>
        </div>
        <div v-if="chatLoading" class="chat-msg assistant">
          <div class="msg-avatar">小爱</div>
          <div class="msg-content"><el-icon class="typing"><Loading /></el-icon> 思考中...</div>
        </div>
      </div>
      <div class="chat-input">
        <el-input
          v-model="inputText"
          placeholder="输入消息..."
          @keyup.enter="handleSend"
          :disabled="chatLoading"
        />
        <el-button type="primary" :loading="chatLoading" @click="handleSend">发送</el-button>
        <el-button @click="handleReport" :loading="reportLoading" v-if="userStore.isVolunteer">生成年度报告</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { useUserStore } from '@/stores/user'
import { chat, generateReport } from '@/api/ai'
import { Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const messagesRef = ref(null)
const messages = ref([])
const inputText = ref('')
const chatLoading = ref(false)
const reportLoading = ref(false)

function scrollToBottom() {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

async function handleSend() {
  const text = inputText.value.trim()
  if (!text || chatLoading.value) return
  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  chatLoading.value = true
  scrollToBottom()
  try {
    const res = await chat({
      message: text,
      volunteerId: userStore.isVolunteer ? userStore.userId : null
    })
    messages.value.push({ role: 'assistant', content: res.data || '抱歉，我暂时无法回答。' })
  } catch {
    messages.value.push({ role: 'assistant', content: '网络异常，请稍后重试。' })
  } finally {
    chatLoading.value = false
    scrollToBottom()
  }
}

async function handleReport() {
  reportLoading.value = true
  try {
    const res = await generateReport({ volunteerId: userStore.userId })
    messages.value.push({
      role: 'assistant',
      content: res.data || '报告生成失败'
    })
    scrollToBottom()
  } catch {
    ElMessage.error('报告生成失败')
  } finally {
    reportLoading.value = false
  }
}
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 200px);
  min-height: 500px;
}
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}
.chat-welcome {
  text-align: center;
  color: #909399;
  font-size: 14px;
  padding: 20px 0;
}
.chat-msg {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}
.chat-msg.user {
  flex-direction: row-reverse;
}
.msg-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #409EFF;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  flex-shrink: 0;
}
.chat-msg.user .msg-avatar {
  background: #67C23A;
}
.msg-content {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.6;
  background: #F5F7FA;
}
.chat-msg.user .msg-content {
  background: #409EFF;
  color: #fff;
}
.typing {
  animation: spin 1s linear infinite;
}
@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
.chat-input {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  border-top: 1px solid #E4E7ED;
}
.chat-input .el-input {
  flex: 1;
}
</style>
