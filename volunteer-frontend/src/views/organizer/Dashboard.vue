<template>
  <div class="page-container">
    <div class="page-header">
      <h2>组织者工作台</h2>
    </div>
    <LoadingState :loading="loading" />
    <div v-if="!loading && dashboard" class="dashboard-content">
      <div class="dashboard-grid">
        <div class="stat-card card">
          <div class="stat-icon" style="background: #ECF5FF; color: #409EFF;">📋</div>
          <div class="stat-info">
            <span class="stat-value">{{ animatedValues.pendingEnrollments }}</span>
            <span class="stat-label">待审核报名</span>
          </div>
        </div>
        <div class="stat-card card">
          <div class="stat-icon" style="background: #FDF6EC; color: #E6A23C;">📝</div>
          <div class="stat-info">
            <span class="stat-value">{{ animatedValues.pendingMakeups }}</span>
            <span class="stat-label">待审核补录</span>
          </div>
        </div>
        <div class="stat-card card">
          <div class="stat-icon" style="background: #F0F9EB; color: #67C23A;">📅</div>
          <div class="stat-info">
            <span class="stat-value">{{ animatedValues.todayActivities }}</span>
            <span class="stat-label">今日活动</span>
          </div>
        </div>
        <div class="stat-card card">
          <div class="stat-icon" style="background: #F4F4F5; color: #909399;">📊</div>
          <div class="stat-info">
            <span class="stat-value">{{ animatedValues.monthActivities }}</span>
            <span class="stat-label">本月活动</span>
          </div>
        </div>
      </div>

      <div class="quick-actions card mt-20">
        <h3 class="mb-16">快捷操作</h3>
        <div class="action-buttons">
          <router-link to="/organizer/activity/create">
            <el-button type="primary">创建活动</el-button>
          </router-link>
          <router-link to="/organizer/activities">
            <el-button>活动管理</el-button>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getOrganizerDashboard } from '@/api/organizer'
import LoadingState from '@/components/LoadingState.vue'

const userStore = useUserStore()
const loading = ref(true)
const dashboard = ref(null)

// Animated counter values
const animatedValues = reactive({
  pendingEnrollments: 0,
  pendingMakeups: 0,
  todayActivities: 0,
  monthActivities: 0
})

// Animate number from 0 to target
function animateValue(key, target, duration = 800) {
  const start = 0
  const startTime = performance.now()
  function update(currentTime) {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    const eased = 1 - Math.pow(1 - progress, 3)
    animatedValues[key] = Math.round(start + (target - start) * eased)
    if (progress < 1) requestAnimationFrame(update)
  }
  requestAnimationFrame(update)
}

async function loadData() {
  loading.value = true
  try {
    const res = await getOrganizerDashboard(userStore.userId)
    dashboard.value = res.data
    animateValue('pendingEnrollments', res.data?.pendingEnrollments || 0)
    animateValue('pendingMakeups', res.data?.pendingMakeups || 0)
    animateValue('todayActivities', res.data?.todayActivities || 0)
    animateValue('monthActivities', res.data?.monthActivities || 0)
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
@media (max-width: 900px) { .dashboard-grid { grid-template-columns: repeat(2, 1fr); } }
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  transition: transform 0.2s, box-shadow 0.2s;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}
.stat-info {
  display: flex;
  flex-direction: column;
}
.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}
.stat-label {
  font-size: 13px;
  color: #909399;
}
.action-buttons {
  display: flex;
  gap: 12px;
}
.export-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
