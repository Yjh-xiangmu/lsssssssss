<template>
  <div class="page-container">
    <div class="page-header">
      <h2>服务记录</h2>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && list.length === 0" description="暂无服务记录" />
    <div v-if="!loading && list.length > 0">
      <el-table :data="list" stripe>
        <el-table-column prop="activityName" label="活动名称" min-width="160" />
        <el-table-column prop="serviceDate" label="服务日期" width="120">
          <template #default="{ row }">{{ formatDate(row.serviceDate) }}</template>
        </el-table-column>
        <el-table-column prop="serviceHours" label="服务时长(h)" width="110" />
        <el-table-column prop="pointsEarned" label="获得积分" width="100" />
        <el-table-column prop="recordType" label="类型" width="90">
          <template #default="{ row }">{{ row.recordType === 1 ? '系统发放' : '补录' }}</template>
        </el-table-column>
        <el-table-column prop="auditStatus" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="auditTagType(row.auditStatus)">{{ auditText(row.auditStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" />
      </el-table>
      <Pagination :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getServiceRecordList } from '@/api/serviceRecord'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const auditMap = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
const auditTagMap = { 0: 'warning', 1: 'success', 2: 'danger' }
function auditText(s) { return auditMap[s] || '未知' }
function auditTagType(s) { return auditTagMap[s] || 'info' }
function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD') : '-' }

async function loadData() {
  loading.value = true
  try {
    const res = await getServiceRecordList({
      volunteerId: userStore.userId,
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

onMounted(() => { loadData() })
</script>

<style scoped>
</style>
