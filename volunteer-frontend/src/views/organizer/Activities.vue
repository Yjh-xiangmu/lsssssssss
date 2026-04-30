<template>
  <div class="page-container">
    <div class="page-header">
      <h2>活动管理</h2>
      <router-link to="/organizer/activity/create">
        <el-button type="primary">创建活动</el-button>
      </router-link>
    </div>
    <div class="filter-bar mb-16">
      <el-input v-model="keyword" placeholder="搜索活动名称" clearable style="width: 200px" @keyup.enter="loadData" />
      <el-select v-model="statusFilter" placeholder="活动状态" clearable style="width: 120px" @change="loadData">
        <el-option label="草稿" :value="0" />
        <el-option label="招募中" :value="1" />
        <el-option label="进行中" :value="2" />
        <el-option label="已结束" :value="3" />
        <el-option label="已取消" :value="4" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && list.length === 0" description="暂无活动" />
    <div v-if="!loading && list.length > 0">
      <el-table :data="list" stripe>
        <el-table-column prop="title" label="活动名称" min-width="160" />
        <el-table-column prop="activityType" label="类型" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enrolledCount" label="报名人数" width="100">
          <template #default="{ row }">{{ row.enrolledCount || 0 }}/{{ row.recruitCount }}</template>
        </el-table-column>
        <el-table-column label="活动时间" width="170">
          <template #default="{ row }">{{ formatTime(row.activityStartTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="router.push(`/activity/${row.id}`)">查看</el-button>
            <el-button size="small" @click="router.push(`/organizer/activity/edit/${row.id}`)" :disabled="row.status === 3 || row.status === 4">编辑</el-button>
            <el-button size="small" type="success" @click="handlePublish(row)" v-if="row.status === 0">发布</el-button>
            <el-button size="small" type="danger" @click="handleCancel(row)" v-if="row.status === 1 || row.status === 2">取消</el-button>
            <el-button size="small" type="primary" @click="router.push(`/organizer/enrollments/${row.id}`)" v-if="row.status >= 1">报名管理</el-button>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getOrganizerActivities, publishActivity, cancelActivity } from '@/api/activity'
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
const keyword = ref('')
const statusFilter = ref(null)

const statusMap = { 0: '草稿', 1: '招募中', 2: '进行中', 3: '已结束', 4: '已取消' }
const statusTagMap = { 0: 'info', 1: 'success', 2: 'warning', 3: 'info', 4: 'danger' }
function statusText(s) { return statusMap[s] || '未知' }
function statusTagType(s) { return statusTagMap[s] || 'info' }
function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '-' }

async function loadData() {
  loading.value = true
  try {
    const res = await getOrganizerActivities(userStore.userId, {
      keyword: keyword.value || undefined,
      status: statusFilter.value ?? undefined,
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

async function handlePublish(row) {
  try {
    await ElMessageBox.confirm('确定发布该活动吗？发布后志愿者将可见。', '提示')
    const res = await publishActivity(row.id)
    ElMessage.success(res.data || '发布成功')
    loadData()
  } catch { /* cancelled or error */ }
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确定取消该活动吗？将通知所有已报名志愿者。', '提示', { type: 'warning' })
    const res = await cancelActivity(row.id)
    ElMessage.success(res.data || '已取消')
    loadData()
  } catch { /* cancelled or error */ }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.filter-bar {
  display: flex;
  gap: 8px;
}
</style>
