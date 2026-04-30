<template>
  <div class="page-container">
    <div class="page-header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="openAddDialog">新增用户</el-button>
    </div>
    <div class="filter-bar mb-16">
      <el-input v-model="keyword" placeholder="搜索用户名/姓名/手机号" clearable style="width: 240px" @keyup.enter="loadData" />
      <el-select v-model="typeFilter" placeholder="用户类型" clearable style="width: 120px" @change="loadData">
        <el-option label="志愿者" :value="1" />
        <el-option label="组织者" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>
    <LoadingState :loading="loading" />
    <div v-if="!loading">
      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="userType" label="类型" width="90">
          <template #default="{ row }">{{ userTypeText(row.userType) }}</template>
        </el-table-column>
        <el-table-column prop="totalHours" label="服务时长" width="100">
          <template #default="{ row }">{{ row.totalHours || 0 }}h</template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="80" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : row.status === 2 ? 'warning' : 'danger'">
              {{ userStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'danger' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '封禁' : '解封' }}
            </el-button>
            <el-button size="small" type="warning" @click="handleAudit(row)" v-if="row.status === 2">审核</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
    </div>

    <!-- Add/Edit dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="500px">
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="dialogForm.username" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="dialogForm.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="dialogForm.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="dialogForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="dialogForm.email" />
        </el-form-item>
        <el-form-item label="用户类型" prop="userType">
          <el-select v-model="dialogForm.userType">
            <el-option label="志愿者" :value="1" />
            <el-option label="组织者" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="dialogLoading" @click="handleDialogSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getUserList, addUser, updateUser, deleteUser, updateUserStatus, auditUser } from '@/api/admin'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const typeFilter = ref(null)

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const dialogForm = ref({ username: '', password: '', realName: '', phone: '', email: '', userType: 1 })
const dialogRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }]
}

function userTypeText(t) { return { 1: '志愿者', 2: '组织者', 3: '管理员' }[t] || '未知' }
function userStatusText(s) { return { 0: '禁用', 1: '正常', 2: '待审核' }[s] || '未知' }

async function loadData() {
  loading.value = true
  try {
    const res = await getUserList({
      pageNum: page.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      type: typeFilter.value ?? undefined
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch { /* handled */ } finally { loading.value = false }
}

function openAddDialog() {
  isEdit.value = false
  dialogForm.value = { username: '', password: '', realName: '', phone: '', email: '', userType: 1 }
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogForm.value = { id: row.id, username: row.username, realName: row.realName, phone: row.phone, email: row.email, userType: row.userType }
  dialogVisible.value = true
}

async function handleDialogSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return
  dialogLoading.value = true
  try {
    if (isEdit.value) {
      await updateUser(dialogForm.value)
      ElMessage.success('修改成功')
    } else {
      await addUser(dialogForm.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch { /* handled */ } finally { dialogLoading.value = false }
}

async function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  const text = newStatus === 1 ? '解封' : '封禁'
  try {
    await ElMessageBox.confirm(`确定${text}用户「${row.realName || row.username}」吗？`, '提示')
    await updateUserStatus({ id: row.id, status: newStatus })
    ElMessage.success(`已${text}`)
    loadData()
  } catch { /* cancelled */ }
}

async function handleAudit(row) {
  try {
    await ElMessageBox.confirm('确定通过该组织者的注册审核吗？', '审核', {
      distinguishCancelAndClose: true,
      confirmButtonText: '通过',
      cancelButtonText: '拒绝'
    })
    await auditUser({ id: row.id, status: 1 })
    ElMessage.success('已通过')
    loadData()
  } catch (action) {
    if (action === 'cancel') {
      await auditUser({ id: row.id, status: 0 })
      ElMessage.success('已拒绝')
      loadData()
    }
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该用户吗？此操作不可恢复。', '警告', { type: 'warning' })
    await deleteUser(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch { /* cancelled */ }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.filter-bar {
  display: flex;
  gap: 8px;
}
</style>
