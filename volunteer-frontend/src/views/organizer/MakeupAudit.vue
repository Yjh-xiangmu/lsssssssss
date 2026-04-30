<template>
  <div class="page-container">
    <div class="page-header">
      <h2>补录审核</h2>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && list.length === 0" description="暂无待审核补录" />
    <div v-if="!loading && list.length > 0" class="makeup-list">
      <div v-for="item in list" :key="item.id" class="makeup-card card">
        <div class="makeup-info">
          <h3>{{ item.volunteerName }} - {{ item.activityName }}</h3>
          <div class="makeup-meta">
            <span class="text-secondary">服务时长：{{ item.serviceHours }}小时</span>
            <span class="text-secondary">申请时间：{{ formatTime(item.createTime) }}</span>
          </div>
          <p class="mt-8">原因：{{ item.reason || '-' }}</p>
        </div>
        <div class="makeup-actions">
          <el-button type="success" size="small" @click="handleAudit(item, 1)">通过</el-button>
          <el-button type="danger" size="small" @click="handleAudit(item, 2)">拒绝</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getPendingMakeupList, auditServiceRecord } from '@/api/serviceRecord'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(true)
const list = ref([])

function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '-' }

async function loadData() {
  loading.value = true
  try {
    const res = await getPendingMakeupList(userStore.userId)
    list.value = res.data || []
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleAudit(item, status) {
  const text = status === 1 ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定${text}该补录申请吗？`, '提示')
    await auditServiceRecord({ id: item.id, status })
    ElMessage.success(`已${text}`)
    loadData()
  } catch { /* cancelled */ }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.makeup-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.makeup-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.makeup-info {
  flex: 1;
}
.makeup-info h3 {
  font-size: 15px;
  margin-bottom: 6px;
}
.makeup-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
}
.makeup-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}
</style>
