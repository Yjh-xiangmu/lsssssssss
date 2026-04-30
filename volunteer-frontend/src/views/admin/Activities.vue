<template>
  <div class="page-container">
    <div class="page-header">
      <h2>活动管理</h2>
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
    <div v-if="!loading">
      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="活动名称" min-width="160" />
        <el-table-column prop="activityType" label="类型" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enrolledCount" label="报名" width="80">
          <template #default="{ row }">{{ row.enrolledCount || 0 }}/{{ row.recruitCount }}</template>
        </el-table-column>
        <el-table-column label="活动时间" width="170">
          <template #default="{ row }">{{ formatTime(row.activityStartTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="router.push(`/activity/${row.id}`)">查看</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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
import { getActivityList, deleteActivity } from '@/api/activity'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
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
    const res = await getActivityList({
      pageNum: page.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      status: statusFilter.value ?? undefined
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch { /* handled */ } finally { loading.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该活动吗？', '警告', { type: 'warning' })
    await deleteActivity(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch { /* cancelled */ }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.filter-bar { display: flex; gap: 8px; }
</style>
