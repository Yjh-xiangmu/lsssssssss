<template>
  <div class="page-container">
    <div class="page-header">
      <h2>活动类型管理</h2>
      <el-button type="primary" @click="openAddDialog">新增类型</el-button>
    </div>
    <LoadingState :loading="loading" />
    <div v-if="!loading">
      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="typeName" label="类型名称" min-width="200" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑类型' : '新增类型'" width="400px">
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="类型名称" prop="typeName">
          <el-input v-model="dialogForm.typeName" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dialogForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="dialogForm.status" :active-value="1" :inactive-value="0" />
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
import { getAllActivityTypes } from '@/api/activity'
import { addActivityType, updateActivityType, deleteActivityType } from '@/api/admin'
import LoadingState from '@/components/LoadingState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const dialogForm = ref({ typeName: '', sort: 0, status: 1 })
const dialogRules = {
  typeName: [{ required: true, message: '请输入类型名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getAllActivityTypes()
    list.value = res.data || []
  } catch { /* handled */ } finally { loading.value = false }
}

function openAddDialog() {
  isEdit.value = false
  dialogForm.value = { typeName: '', sort: 0, status: 1 }
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogForm.value = { id: row.id, typeName: row.typeName, sort: row.sort, status: row.status }
  dialogVisible.value = true
}

async function handleDialogSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return
  dialogLoading.value = true
  try {
    if (isEdit.value) {
      await updateActivityType(dialogForm.value)
      ElMessage.success('修改成功')
    } else {
      await addActivityType(dialogForm.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch { /* handled */ } finally { dialogLoading.value = false }
}

async function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updateActivityType({ id: row.id, status: newStatus })
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    loadData()
  } catch { /* handled */ }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该类型吗？', '警告', { type: 'warning' })
    await deleteActivityType(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch { /* cancelled */ }
}

onMounted(() => { loadData() })
</script>

<style scoped>
</style>
