<template>
  <div class="page-container">
    <LoadingState :loading="loading" />
    <div v-if="!loading && activity" class="detail-content">
      <el-page-header @back="router.back()" :title="'返回'">
        <template #content>
          <span class="detail-title">{{ activity.title }}</span>
          <el-tag size="small" :type="statusTagType(activity.status)" class="ml-8">{{ statusText(activity.status) }}</el-tag>
        </template>
      </el-page-header>

      <div class="detail-body">
        <div class="detail-main card">
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">活动类型</span>
              <span>{{ activity.activityType || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">服务区域</span>
              <span>{{ activity.area || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">招募人数</span>
              <span>{{ activity.enrolledCount || 0 }} / {{ activity.recruitCount }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">预计时长</span>
              <span>{{ activity.estimatedHours }}小时</span>
            </div>
            <div class="info-item">
              <span class="info-label">奖励积分</span>
              <span class="text-primary">{{ activity.rewardPoints }}积分</span>
            </div>
            <div class="info-item">
              <span class="info-label">需要审核</span>
              <span>{{ activity.needAudit === 1 ? '是' : '否' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">报名起止</span>
              <span>{{ formatTime(activity.signupStartTime) }} ~ {{ formatTime(activity.signupEndTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">活动时间</span>
              <span>{{ formatTime(activity.activityStartTime) }} ~ {{ formatTime(activity.activityEndTime) }}</span>
            </div>
          </div>
          <el-divider />
          <div class="activity-content">
            <h3>活动详情</h3>
            <div v-html="activity.content || '暂无详情'" class="content-html"></div>
          </div>
        </div>

        <!-- Action panel for volunteer -->
        <div class="detail-side card" v-if="userStore.isLoggedIn && userStore.isVolunteer">
          <h3>操作</h3>
          <div class="action-info mb-16">
            <p>当前状态：<el-tag size="small" :type="statusTagType(activity.status)">{{ statusText(activity.status) }}</el-tag></p>
            <p class="mt-8">已报名：{{ activity.enrolledCount || 0 }} / {{ activity.recruitCount }}人</p>
          </div>

          <!-- Not enrolled: show enroll button -->
          <template v-if="!enrolled">
            <el-button
              type="primary"
              :loading="actionLoading"
              :disabled="activity.status !== 1 || activity.enrolledCount >= activity.recruitCount"
              style="width: 100%"
              @click="handleEnroll"
            >
              {{ enrollButtonText }}
            </el-button>
          </template>

          <!-- Enrolled: show status + check-in/out -->
          <template v-else>
            <!-- Audit status info -->
            <div class="enrollment-status mb-16">
              <el-alert
                v-if="enrollmentData.auditStatus === 0"
                title="报名审核中，请等待组织者审核"
                type="warning"
                :closable="false"
                show-icon
              />
              <el-alert
                v-else-if="enrollmentData.auditStatus === 2"
                title="报名未通过审核，无法参与此活动"
                type="error"
                :closable="false"
                show-icon
              />
              <el-alert
                v-else-if="enrollmentData.auditStatus === 1"
                :title="checkInHint"
                type="success"
                :closable="false"
                show-icon
              />
            </div>

            <!-- Check-in / Check-out buttons (only if audit approved) -->
            <template v-if="enrollmentData.auditStatus === 1">
              <el-button
                v-if="!enrollmentData.signInTime"
                type="success"
                :loading="actionLoading"
                :disabled="!canCheckIn"
                style="width: 100%"
                @click="handleCheckIn"
              >
                {{ canCheckIn ? '签到' : '未到活动时间' }}
              </el-button>
              <el-button
                v-if="enrollmentData.signInTime && !enrollmentData.signOutTime"
                type="warning"
                :loading="actionLoading"
                style="width: 100%"
                @click="handleCheckOut"
              >
                签退
              </el-button>
              <el-button
                v-if="enrollmentData.signInTime && !enrollmentData.signOutTime"
                type="info"
                size="small"
                style="width: 100%; margin-top: 8px; margin-left: 0"
                disabled
              >
                已签到 {{ formatTime(enrollmentData.signInTime) }}
              </el-button>
              <el-button
                v-if="enrollmentData.signOutTime"
                type="info"
                style="width: 100%"
                disabled
              >
                已签退 · 时长 {{ enrollmentData.actualHours || 0 }}h
              </el-button>
            </template>

            <!-- Cancel button -->
            <el-button
              v-if="!enrollmentData.signInTime && activity.status !== 3"
              type="danger"
              :loading="actionLoading"
              style="width: 100%; margin-top: 8px; margin-left: 0"
              text
              @click="handleCancel"
            >
              取消报名
            </el-button>
          </template>
        </div>
        <div class="detail-side card" v-if="!userStore.isLoggedIn">
          <el-button type="primary" style="width: 100%" @click="router.push('/login')">登录后报名</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getActivityById, getMyActivities } from '@/api/activity'
import { enrollActivity, cancelEnrollment, checkEnrolled, checkIn, checkOut } from '@/api/enrollment'
import LoadingState from '@/components/LoadingState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const activity = ref(null)
const enrolled = ref(false)
const enrollmentData = ref({})
const actionLoading = ref(false)

const statusMap = { 0: '草稿', 1: '招募中', 2: '进行中', 3: '已结束', 4: '已取消' }
const statusTagMap = { 0: 'info', 1: 'success', 2: 'warning', 3: 'info', 4: 'danger' }

function statusText(s) { return statusMap[s] || '未知' }
function statusTagType(s) { return statusTagMap[s] || 'info' }
function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '-' }

// Whether the activity is currently in progress (within activity time range)
const isActivityInProgress = computed(() => {
  if (!activity.value) return false
  const now = dayjs()
  const start = activity.value.activityStartTime ? dayjs(activity.value.activityStartTime) : null
  const end = activity.value.activityEndTime ? dayjs(activity.value.activityEndTime) : null
  if (start && now.isBefore(start)) return false
  if (end && now.isAfter(end)) return false
  return start != null
})

// Whether volunteer can check in (approved + activity in progress)
const canCheckIn = computed(() => {
  return enrollmentData.value.auditStatus === 1 && isActivityInProgress.value
})

// Hint text for approved enrollment
const checkInHint = computed(() => {
  if (!activity.value) return '报名已通过'
  const now = dayjs()
  const start = activity.value.activityStartTime ? dayjs(activity.value.activityStartTime) : null
  if (start && now.isBefore(start)) {
    return `报名已通过，活动将于 ${formatTime(activity.value.activityStartTime)} 开始，届时可签到`
  }
  if (isActivityInProgress.value) {
    return '报名已通过，活动进行中，请及时签到'
  }
  return '报名已通过'
})

const enrollButtonText = computed(() => {
  if (!activity.value) return '报名'
  if (activity.value.status !== 1) return '未开放报名'
  if (activity.value.enrolledCount >= activity.value.recruitCount) return '已满员'
  return activity.value.needAudit === 1 ? '申请报名' : '立即报名'
})

async function loadDetail() {
  loading.value = true
  try {
    const res = await getActivityById(route.params.id)
    activity.value = res.data
    if (userStore.isLoggedIn && userStore.isVolunteer) {
      try {
        const checkRes = await checkEnrolled(route.params.id, userStore.userId)
        enrolled.value = checkRes.data === true
        // If enrolled, fetch enrollment details from my-activities API
        if (enrolled.value) {
          const myRes = await getMyActivities({
            volunteerId: userStore.userId,
            pageNum: 1,
            pageSize: 100
          })
          const records = myRes.data?.records || []
          const match = records.find(r => r.activity?.id === Number(route.params.id))
          if (match) {
            enrollmentData.value = {
              auditStatus: match.enrollment?.auditStatus,
              signInTime: match.enrollment?.signInTime,
              signOutTime: match.enrollment?.signOutTime,
              actualHours: match.enrollment?.actualHours,
              id: match.enrollment?.id
            }
          }
        }
      } catch {
        // silently ignore
      }
    }
  } catch {
    ElMessage.error('活动不存在')
    router.back()
  } finally {
    loading.value = false
  }
}

async function handleEnroll() {
  actionLoading.value = true
  try {
    const res = await enrollActivity({ activityId: Number(route.params.id), volunteerId: userStore.userId })
    ElMessage.success(res.data || '报名成功')
    enrolled.value = true
    loadDetail()
  } catch {
    // handled by interceptor
  } finally {
    actionLoading.value = false
  }
}

async function handleCancel() {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', { type: 'warning' })
  } catch {
    return
  }
  actionLoading.value = true
  try {
    const res = await cancelEnrollment({ activityId: Number(route.params.id), volunteerId: userStore.userId })
    ElMessage.success(res.data || '已取消报名')
    enrolled.value = false
    enrollmentData.value = {}
    loadDetail()
  } catch {
    // handled by interceptor
  } finally {
    actionLoading.value = false
  }
}

async function handleCheckIn() {
  actionLoading.value = true
  try {
    const res = await checkIn(enrollmentData.value.id)
    ElMessage.success(res.data || '签到成功')
    loadDetail()
  } catch {
    // handled by interceptor
  } finally {
    actionLoading.value = false
  }
}

async function handleCheckOut() {
  actionLoading.value = true
  try {
    const res = await checkOut(enrollmentData.value.id)
    ElMessage.success(res.data || '签退成功')
    loadDetail()
  } catch {
    // handled by interceptor
  } finally {
    actionLoading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.detail-title {
  font-size: 18px;
  font-weight: 600;
}
.detail-body {
  display: flex;
  gap: 20px;
  margin-top: 20px;
}
.detail-main {
  flex: 1;
}
.detail-side {
  width: 280px;
  flex-shrink: 0;
}
.detail-side h3 {
  font-size: 16px;
  margin-bottom: 12px;
}
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px 24px;
}
.info-item {
  font-size: 14px;
}
.info-label {
  color: #909399;
  margin-right: 8px;
}
.activity-content h3 {
  font-size: 16px;
  margin-bottom: 12px;
}
.content-html {
  line-height: 1.8;
  color: #606266;
}
.action-info p {
  font-size: 14px;
  color: #606266;
}
.enrollment-status {
  margin-bottom: 12px;
}
@media (max-width: 768px) {
  .detail-body { flex-direction: column; }
  .detail-side { width: 100%; }
}
</style>
