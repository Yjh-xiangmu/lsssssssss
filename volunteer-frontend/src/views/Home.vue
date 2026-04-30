<template>
  <div class="home-page">
    <div class="page-container">
      <!-- Hero section -->
      <div class="hero-section card">
        <h1>社区志愿者管理系统</h1>
        <p>用爱心温暖社区，用行动传递力量</p>
      </div>

      <!-- Activity section -->
      <div class="section">
        <div class="section-header">
          <h2>志愿活动</h2>
          <div class="filter-bar">
            <el-input
              v-model="keyword"
              placeholder="搜索活动名称/区域"
              clearable
              style="width: 200px"
              @clear="loadActivities"
              @keyup.enter="loadActivities"
            />
            <el-select v-model="activityType" placeholder="活动类型" clearable style="width: 140px" @change="loadActivities">
              <el-option v-for="t in typeList" :key="t.id" :label="t.typeName" :value="t.typeName" />
            </el-select>
            <el-select v-model="statusFilter" placeholder="活动状态" clearable style="width: 120px" @change="loadActivities">
              <el-option label="全部" :value="null" />
              <el-option label="招募中" :value="1" />
              <el-option label="进行中" :value="2" />
              <el-option label="已结束" :value="3" />
            </el-select>
            <el-button type="primary" @click="loadActivities">搜索</el-button>
          </div>
        </div>

        <LoadingState :loading="activityLoading" />
        <EmptyState v-if="!activityLoading && activities.length === 0" description="暂无活动" />
        <transition-group v-if="!activityLoading && activities.length > 0" name="list" tag="div" class="activity-grid">
          <div v-for="(item, index) in activities" :key="item.id" class="activity-card card card-hover" @click="goDetail(item.id)" :style="{ transitionDelay: `${index * 50}ms` }">
            <div class="activity-info">
              <h3 class="activity-title">{{ item.title }}</h3>
              <div class="activity-meta">
                <el-tag size="small" :type="statusTagType(item.status)">{{ statusText(item.status) }}</el-tag>
                <span class="meta-item">{{ item.activityType }}</span>
              </div>
              <div class="activity-meta">
                <span class="meta-item">{{ item.area || '待定' }}</span>
                <span class="meta-item">{{ item.enrolledCount || 0 }}/{{ item.recruitCount }}人</span>
              </div>
              <div class="activity-meta">
                <span class="meta-item text-secondary">{{ formatTime(item.activityStartTime) }}</span>
                <span class="meta-item text-primary">{{ item.rewardPoints }}积分</span>
              </div>
            </div>
          </div>
        </transition-group>
        <Pagination
          v-if="activityTotal > 0"
          :total="activityTotal"
          v-model:page="activityPage"
          v-model:limit="activityPageSize"
          @change="loadActivities"
        />
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getActivityList, getActivityTypeList } from '@/api/activity'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import dayjs from 'dayjs'

const router = useRouter()

const keyword = ref('')
const activityType = ref('')
const statusFilter = ref(null)
const typeList = ref([])
const activities = ref([])
const activityLoading = ref(false)
const activityPage = ref(1)
const activityPageSize = ref(9)
const activityTotal = ref(0)

const statusMap = { 0: '草稿', 1: '招募中', 2: '进行中', 3: '已结束', 4: '已取消' }
const statusTagMap = { 0: 'info', 1: 'success', 2: 'warning', 3: 'info', 4: 'danger' }

function statusText(s) { return statusMap[s] || '未知' }
function statusTagType(s) { return statusTagMap[s] || 'info' }
function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '' }

function goDetail(id) {
  router.push(`/activity/${id}`)
}

async function loadActivities() {
  activityLoading.value = true
  try {
    const res = await getActivityList({
      pageNum: activityPage.value,
      pageSize: activityPageSize.value,
      keyword: keyword.value || undefined,
      activityType: activityType.value || undefined,
      status: statusFilter.value ?? undefined
    })
    activities.value = res.data?.records || []
    activityTotal.value = res.data?.total || 0
  } catch {
    // handled by interceptor
  } finally {
    activityLoading.value = false
  }
}

async function loadTypeList() {
  try {
    const res = await getActivityTypeList()
    typeList.value = res.data || []
  } catch {
    // silently ignore
  }
}

onMounted(() => {
  loadTypeList()
  loadActivities()
})
</script>

<style scoped>
.hero-section {
  text-align: center;
  padding: 40px 20px;
  background: linear-gradient(135deg, #409EFF 0%, #66B1FF 100%);
  color: #fff;
  border-radius: 8px;
  margin-bottom: 24px;
}
.hero-section h1 {
  font-size: 28px;
  margin-bottom: 8px;
}
.hero-section p {
  font-size: 15px;
  opacity: 0.9;
}
.section {
  margin-bottom: 32px;
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.section-header h2 {
  font-size: 18px;
  color: #303133;
}
.filter-bar {
  display: flex;
  gap: 8px;
  align-items: center;
}
.activity-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}
@media (max-width: 900px) {
  .activity-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 600px) {
  .activity-grid { grid-template-columns: 1fr; }
  .filter-bar { flex-wrap: wrap; }
}
.activity-card {
  cursor: pointer;
  transition: box-shadow 0.2s;
}
.activity-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
.activity-info {
  padding: 0;
}
.activity-title {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.activity-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
  font-size: 13px;
}
.meta-item {
  color: #606266;
}
</style>
