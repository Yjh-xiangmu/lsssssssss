<template>
  <div class="page-container">
    <div class="page-header">
      <h2>报名管理</h2>
      <el-button @click="router.back()">返回</el-button>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && list.length === 0" description="暂无报名记录" />
    <div v-if="!loading && list.length > 0">
      <el-table :data="list" stripe>
        <el-table-column prop="volunteerName" label="志愿者" width="100" />
        <el-table-column prop="volunteerPhone" label="电话" width="130" />
        <el-table-column prop="auditStatus" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="auditTagType(row.auditStatus)">{{ auditText(row.auditStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="signInTime" label="签到时间" width="170">
          <template #default="{ row }">{{ row.signInTime ? formatTime(row.signInTime) : '-' }}</template>
        </el-table-column>
        <el-table-column prop="signOutTime" label="签退时间" width="170">
          <template #default="{ row }">{{ row.signOutTime ? formatTime(row.signOutTime) : '-' }}</template>
        </el-table-column>
        <el-table-column prop="actualHours" label="实际时长(h)" width="110">
          <template #default="{ row }">{{ row.actualHours ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="rewardStatus" label="结算状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.rewardStatus === 1 ? 'success' : 'info'">
              {{ row.rewardStatus === 1 ? '已结算' : '未结算' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.auditStatus === 0">
              <el-button size="small" type="success" @click="handleAudit(row, 1)">通过</el-button>
              <el-button size="small" type="danger" @click="handleAudit(row, 2)">拒绝</el-button>
            </template>
            <el-button size="small" @click="handleUpdateHours(row)" v-if="row.signInTime">修改时长</el-button>
            <el-button size="small" type="success" @click="handleConfirmHours(row)" v-if="row.signOutTime && row.rewardStatus !== 1">结算</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Update hours dialog -->
    <el-dialog v-model="hoursDialogVisible" title="修改服务时长" width="360px">
      <el-form label-width="100px">
        <el-form-item label="服务时长(h)">
          <el-input-number v-model="hoursValue" :min="0" :step="0.5" :precision="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="hoursDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="hoursLoading" @click="submitHours">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getActivityEnrollments, auditEnrollment, updateHours, confirmHours } from '@/api/enrollment'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const list = ref([])
const activityId = route.params.activityId

const hoursDialogVisible = ref(false)
const hoursValue = ref(0)
const currentEnrollment = ref(null)
const hoursLoading = ref(false)

const auditMap = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
const auditTagMap = { 0: 'warning', 1: 'success', 2: 'danger' }
function auditText(s) { return auditMap[s] || '未知' }
function auditTagType(s) { return auditTagMap[s] || 'info' }
function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '-' }

async function loadData() {
  loading.value = true
  try {
    const res = await getActivityEnrollments(activityId)
    list.value = res.data || []
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleAudit(row, status) {
  const text = status === 1 ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定${text}该报名吗？`, '提示')
    await auditEnrollment({ id: row.id, status, remark: '' })
    ElMessage.success(`已${text}`)
    loadData()
  } catch { /* cancelled */ }
}

function handleUpdateHours(row) {
  currentEnrollment.value = row
  hoursValue.value = row.actualHours || 0
  hoursDialogVisible.value = true
}

async function submitHours() {
  hoursLoading.value = true
  try {
    await updateHours({ id: currentEnrollment.value.id, hours: hoursValue.value })
    ElMessage.success('时长已修改')
    hoursDialogVisible.value = false
    loadData()
  } catch { /* handled */ } finally {
    hoursLoading.value = false
  }
}

async function handleConfirmHours(row) {
  try {
    await ElMessageBox.confirm('确定结算该志愿者的服务时长和积分吗？', '提示')
    const res = await confirmHours(row.id)
    ElMessage.success(res.data || '结算完成')
    loadData()
  } catch { /* cancelled */ }
}

onMounted(() => { loadData() })
</script>

<style scoped>
</style>
