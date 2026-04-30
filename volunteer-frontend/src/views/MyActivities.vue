<template>
  <div class="page-container">
    <div class="page-header">
      <h2>我的活动</h2>
      <el-select v-model="auditStatus" placeholder="审核状态" clearable style="width: 140px" @change="loadData">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已拒绝" :value="2" />
      </el-select>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && list.length === 0" description="暂无报名记录" />
    <transition-group v-if="!loading && list.length > 0" name="list" tag="div" class="activity-list">
      <div v-for="item in list" :key="item.enrollment?.id" class="activity-item card card-hover">
        <div class="item-main" @click="goDetail(item.activity?.id)">
          <h3>{{ item.activity?.title || '未知活动' }}</h3>
          <div class="item-meta">
            <el-tag size="small" :type="statusTagType(item.activity?.status)">{{ statusText(item.activity?.status) }}</el-tag>
            <el-tag size="small" :type="auditTagType(item.enrollment?.auditStatus)" class="ml-8">
              {{ auditText(item.enrollment?.auditStatus) }}
            </el-tag>
            <span class="text-secondary ml-8">{{ formatTime(item.activity?.activityStartTime) }}</span>
          </div>
          <div class="item-meta mt-8">
            <span class="text-secondary">{{ item.activity?.area || '-' }}</span>
            <span class="text-secondary">{{ item.activity?.estimatedHours }}小时</span>
            <span class="text-primary">{{ item.activity?.rewardPoints }}积分</span>
          </div>
          <!-- Check-in status info -->
          <div v-if="item.enrollment?.signInTime" class="item-meta mt-8">
            <span class="text-success">已签到 {{ formatTime(item.enrollment.signInTime) }}</span>
            <span v-if="item.enrollment.signOutTime" class="text-secondary ml-8">
              已签退 · 时长 {{ item.enrollment.actualHours || 0 }}h
            </span>
          </div>
        </div>
        <div class="item-actions">
          <!-- Check-in / Check-out for approved volunteers -->
          <el-button
            v-if="item.enrollment?.auditStatus === 1 && !item.enrollment?.signInTime && isInProgress(item.activity)"
            type="success"
            size="small"
            :loading="actionLoadingId === item.enrollment.id"
            @click.stop="handleCheckIn(item)"
          >
            签到
          </el-button>
          <el-button
            v-if="item.enrollment?.signInTime && !item.enrollment?.signOutTime"
            type="warning"
            size="small"
            :loading="actionLoadingId === item.enrollment.id"
            @click.stop="handleCheckOut(item)"
          >
            签退
          </el-button>
          <!-- Not yet check-in hint -->
          <el-tag
            v-if="item.enrollment?.auditStatus === 1 && !item.enrollment?.signInTime && !isInProgress(item.activity)"
            size="small"
            type="info"
          >
            未到签到时间
          </el-tag>
          <!-- Pending audit hint -->
          <el-tag
            v-if="item.enrollment?.auditStatus === 0"
            size="small"
            type="warning"
          >
            待审核
          </el-tag>
          <!-- Rejected hint -->
          <el-tag
            v-if="item.enrollment?.auditStatus === 2"
            size="small"
            type="danger"
          >
            未通过
          </el-tag>
          <el-button
            v-if="item.enrollment?.auditStatus === 1 && canCancel(item)"
            type="danger"
            size="small"
            text
            @click.stop="handleCancel(item)"
          >
            取消报名
          </el-button>
        </div>
      </div>
    </transition-group>
    <Pagination v-if="total > 0" :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getMyActivities } from '@/api/activity'
import { cancelEnrollment, checkIn, checkOut } from '@/api/enrollment'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const auditStatus = ref(null)
const actionLoadingId = ref(null)

const statusMap = { 0: '草稿', 1: '招募中', 2: '进行中', 3: '已结束', 4: '已取消' }
const statusTagMap = { 0: 'info', 1: 'success', 2: 'warning', 3: 'info', 4: 'danger' }
const auditMap = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
const auditTagMap = { 0: 'warning', 1: 'success', 2: 'danger' }

function statusText(s) { return statusMap[s] || '未知' }
function statusTagType(s) { return statusTagMap[s] || 'info' }
function auditText(s) { return auditMap[s] || '未知' }
function auditTagType(s) { return auditTagMap[s] || 'info' }
function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '' }
function canCancel(item) { return !item.enrollment?.signInTime && (item.activity?.status === 1 || item.activity?.status === 2) }

// Check if activity is currently in progress
function isInProgress(activity) {
  if (!activity) return false
  const now = dayjs()
  const start = activity.activityStartTime ? dayjs(activity.activityStartTime) : null
  const end = activity.activityEndTime ? dayjs(activity.activityEndTime) : null
  if (start && now.isBefore(start)) return false
  if (end && now.isAfter(end)) return false
  return start != null
}

function goDetail(id) { if (id) router.push(`/activity/${id}`) }

async function loadData() {
  loading.value = true
  try {
    const res = await getMyActivities({
      volunteerId: userStore.userId,
      auditStatus: auditStatus.value ?? undefined,
      pageNum: page.value,
      pageSize: pageSize.value
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleCancel(item) {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', { type: 'warning' })
  } catch { return }
  try {
    const res = await cancelEnrollment({ activityId: item.activity.id, volunteerId: userStore.userId })
    ElMessage.success(res.data || '已取消报名')
    loadData()
  } catch {
    // handled
  }
}

async function handleCheckIn(item) {
  actionLoadingId.value = item.enrollment.id
  try {
    const res = await checkIn(item.enrollment.id)
    ElMessage.success(res.data || '签到成功')
    loadData()
  } catch {
    // handled by interceptor
  } finally {
    actionLoadingId.value = null
  }
}

async function handleCheckOut(item) {
  actionLoadingId.value = item.enrollment.id
  try {
    const res = await checkOut(item.enrollment.id)
    ElMessage.success(res.data || '签退成功')
    loadData()
  } catch {
    // handled by interceptor
  } finally {
    actionLoadingId.value = null
  }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.activity-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.activity-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  transition: background 0.2s;
}
.activity-item:hover {
  background: #F5F7FA;
}
.item-main {
  flex: 1;
}
.item-main h3 {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 6px;
}
.item-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
}
.item-actions {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 6px;
}
</style>
