<template>
  <div class="page-container">
    <div class="page-header">
      <h2>商品管理</h2>
      <el-button type="primary" @click="openAddDialog">新增商品</el-button>
    </div>
    <LoadingState :loading="loading" />
    <div v-if="!loading">
      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="商品名称" min-width="140" />
        <el-table-column prop="price" label="积分价格" width="100" />
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="500px">
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="dialogForm.name" />
        </el-form-item>
        <el-form-item label="积分价格" prop="price">
          <el-input-number v-model="dialogForm.price" :min="1" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="dialogForm.stock" :min="0" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="dialogForm.description" type="textarea" :rows="3" />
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
import { getProductList, addProduct, updateProduct, deleteProduct } from '@/api/product'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const dialogForm = ref({ name: '', price: 100, stock: 10, description: '' })
const dialogRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入积分价格', trigger: 'change' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getProductList({ pageNum: page.value, pageSize: pageSize.value })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch { /* handled */ } finally { loading.value = false }
}

function openAddDialog() {
  isEdit.value = false
  dialogForm.value = { name: '', price: 100, stock: 10, description: '' }
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogForm.value = { id: row.id, name: row.name, price: row.price, stock: row.stock, description: row.description || '' }
  dialogVisible.value = true
}

async function handleDialogSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return
  dialogLoading.value = true
  try {
    if (isEdit.value) {
      await updateProduct(dialogForm.value)
      ElMessage.success('修改成功')
    } else {
      await addProduct(dialogForm.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch { /* handled */ } finally { dialogLoading.value = false }
}

async function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updateProduct({ id: row.id, status: newStatus })
    ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
    loadData()
  } catch { /* handled */ }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该商品吗？', '警告', { type: 'warning' })
    await deleteProduct(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch { /* cancelled */ }
}

onMounted(() => { loadData() })
</script>

<style scoped>
</style>
