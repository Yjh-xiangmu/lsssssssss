<template>
  <div class="page-container">
    <div class="page-header">
      <h2>消息通知</h2>
      <el-button type="primary" size="small" @click="handleMarkAllRead" :disabled="notificationStore.unreadCount === 0">全部已读</el-button>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && list.length === 0" description="暂无消息" />
    <div v-if="!loading && list.length > 0" class="notification-list">
      <div
        v-for="item in list"
        :key="item.id"
        class="notification-item card"
        :class="{ unread: item.isRead === 0 }"
        @click="handleRead(item)"
      >
        <div class="notif-dot" v-if="item.isRead === 0"></div>
        <div class="notif-content">
          <h4>{{ item.title }}</h4>
          <p class="text-secondary">{{ item.content }}</p>
          <span class="notif-time text-secondary">{{ formatTime(item.createTime) }}</span>
        </div>
      </div>
    </div>
    <Pagination v-if="total > 0" :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNotificationList, markAsRead, markAllAsRead } from '@/api/notification'
import { useNotificationStore } from '@/stores/notification'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const notificationStore = useNotificationStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '' }

async function loadData() {
  loading.value = true
  try {
    const res = await getNotificationList({ pageNum: page.value, pageSize: pageSize.value })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
    notificationStore.fetchUnreadCount()
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleRead(item) {
  if (item.isRead === 0) {
    try {
      await markAsRead(item.id)
      item.isRead = 1
      notificationStore.decrementUnread()
    } catch {
      // handled
    }
  }
}

async function handleMarkAllRead() {
  try {
    await markAllAsRead()
    ElMessage.success('已全部标记为已读')
    loadData()
  } catch {
    // handled
  }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.notification-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  cursor: pointer;
  transition: background 0.2s;
  position: relative;
}
.notification-item:hover {
  background: #F5F7FA;
}
.notification-item.unread {
  background: #ECF5FF;
}
.notif-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #409EFF;
  flex-shrink: 0;
  margin-top: 6px;
}
.notif-content {
  flex: 1;
}
.notif-content h4 {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
}
.notif-content p {
  font-size: 13px;
  line-height: 1.5;
  margin-bottom: 4px;
}
.notif-time {
  font-size: 12px;
}
</style>
