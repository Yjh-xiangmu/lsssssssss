<template>
  <div class="page-container">
    <div class="page-header">
      <h2>勋章与成长</h2>
    </div>
    <LoadingState :loading="loading" />
    <div v-if="!loading">
      <!-- Progress card -->
      <div class="card mb-16" v-if="progress">
        <h3 class="mb-16">成长等级</h3>
        <div class="progress-section">
          <div class="level-info">
            <span class="level-name">{{ progress.currentLevelName }}</span>
            <span class="level-hours">累计 {{ progress.totalHours }} 小时</span>
          </div>
          <el-progress
            :percentage="Math.round(progress.progress || 0)"
            :stroke-width="12"
            :color="'#409EFF'"
          />
          <div class="level-next" v-if="progress.nextLevelName !== '已满级'">
            距离下一等级「{{ progress.nextLevelName }}」还需 {{ ((progress.nextLevelHours || 0) - (progress.totalHours || 0)).toFixed(1) }} 小时
          </div>
        </div>
        <div class="badge-stats mt-8">
          <span class="text-secondary">已获得 {{ progress.earnedBadgeCount || 0 }} / {{ progress.totalBadgeCount || 0 }} 枚勋章</span>
        </div>
      </div>

      <!-- Badges grid -->
      <div class="card">
        <h3 class="mb-16">勋章墙</h3>
        <EmptyState v-if="badges.length === 0" description="暂无勋章" />
        <div v-else class="badge-grid">
          <div
            v-for="badge in badges"
            :key="badge.id"
            class="badge-item"
            :class="{ earned: badge.earned, locked: !badge.earned }"
          >
            <span class="badge-icon">{{ badge.icon }}</span>
            <span class="badge-name">{{ badge.name }}</span>
            <span class="badge-desc">{{ badge.description }}</span>
            <el-tag v-if="badge.earned" size="small" type="success">已获得</el-tag>
            <el-tag v-else size="small" type="info">未解锁</el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllBadges, getMyProgress } from '@/api/badge'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'

const loading = ref(true)
const badges = ref([])
const progress = ref(null)

async function loadData() {
  loading.value = true
  try {
    const [badgesRes, progressRes] = await Promise.all([
      getAllBadges(),
      getMyProgress()
    ])
    badges.value = badgesRes.data || []
    progress.value = progressRes.data || null
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.progress-section {
  max-width: 500px;
}
.level-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.level-name {
  font-size: 18px;
  font-weight: 600;
  color: #409EFF;
}
.level-hours {
  font-size: 14px;
  color: #909399;
}
.level-next {
  font-size: 13px;
  color: #909399;
  margin-top: 6px;
}
.badge-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 16px;
}
.badge-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 8px;
  border-radius: 8px;
  border: 1px solid #E4E7ED;
  text-align: center;
  transition: border-color 0.2s;
}
.badge-item.earned {
  border-color: #67C23A;
  background: #F0F9EB;
}
.badge-item.locked {
  opacity: 0.6;
}
.badge-icon {
  font-size: 36px;
  margin-bottom: 8px;
}
.badge-name {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
}
.badge-desc {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}
</style>
