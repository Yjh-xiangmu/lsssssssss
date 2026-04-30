<template>
  <div class="page-container">
    <div class="page-header">
      <h2>管理仪表盘</h2>
    </div>
    <LoadingState :loading="loading" />
    <div v-if="!loading && stats" class="dashboard-grid">
      <div class="stat-card card">
        <div class="stat-icon" style="background: #ECF5FF; color: #409EFF;">👥</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.userCount || 0 }}</span>
          <span class="stat-label">用户数</span>
        </div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: #F0F9EB; color: #67C23A;">📋</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.activityCount || 0 }}</span>
          <span class="stat-label">活动数</span>
        </div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: #FDF6EC; color: #E6A23C;">📊</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalRecords || 0 }}</span>
          <span class="stat-label">服务记录</span>
        </div>
      </div>
    </div>
    <div class="quick-actions card mt-20">
      <h3 class="mb-16">快捷操作</h3>
      <div class="action-buttons">
        <router-link to="/admin/users"><el-button>用户管理</el-button></router-link>
        <router-link to="/admin/activities"><el-button>活动管理</el-button></router-link>
        <router-link to="/admin/products"><el-button>商品管理</el-button></router-link>
        <router-link to="/admin/statistics"><el-button>数据统计</el-button></router-link>
      </div>
    </div>
    <div class="card mt-20">
      <h3 class="mb-16">数据导出</h3>
      <div class="export-buttons">
        <el-button @click="handleExport('volunteers')">导出志愿者数据</el-button>
        <el-button @click="handleExport('activities')">导出活动数据</el-button>
        <el-button @click="handleExport('serviceRecords')">导出服务记录</el-button>
        <el-button @click="handleExport('exchangeRecords')">导出兑换记录</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getGlobalStats } from '@/api/admin'
import LoadingState from '@/components/LoadingState.vue'
import { exportVolunteers, exportActivities, exportServiceRecords, exportExchangeRecords } from '@/api/admin'
import { ElMessage } from 'element-plus'

const loading = ref(true)
const stats = ref(null)

async function loadData() {
  loading.value = true
  try {
    const res = await getGlobalStats()
    stats.value = res.data
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleExport(type) {
  const exportFn = {
    volunteers: exportVolunteers,
    activities: exportActivities,
    serviceRecords: exportServiceRecords,
    exchangeRecords: exportExchangeRecords
  }[type]

  const nameMap = {
    volunteers: '志愿者数据',
    activities: '活动数据',
    serviceRecords: '服务记录',
    exchangeRecords: '兑换记录'
  }

  try {
    const res = await exportFn()
    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${nameMap[type]}_${new Date().toISOString().slice(0, 10)}.xlsx`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败')
  }
}


onMounted(() => { loadData() })
</script>

<style scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}
@media (max-width: 700px) { .dashboard-grid { grid-template-columns: 1fr; } }
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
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
  flex-wrap: wrap;
}
</style>
