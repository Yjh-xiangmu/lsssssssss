<template>
  <div class="page-container">
    <div class="page-header">
      <h2>资讯管理</h2>
      <el-button type="primary" @click="openAddDialog">发布资讯</el-button>
    </div>
    <LoadingState :loading="loading" />
    <div v-if="!loading">
      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="articleType" label="类型" width="90" />
        <el-table-column prop="isTop" label="置顶" width="70">
          <template #default="{ row }">{{ row.isTop === 1 ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column prop="views" label="浏览量" width="80" />
        <el-table-column prop="createTime" label="发布时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑资讯' : '发布资讯'" width="600px">
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="dialogForm.title" />
        </el-form-item>
        <el-form-item label="类型" prop="articleType">
          <el-input-number v-model="dialogForm.articleType" :min="0" />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="dialogForm.isTop" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="dialogForm.content" type="textarea" :rows="8" />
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
import { getArticleList, addArticle, updateArticle, deleteArticle } from '@/api/article'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const dialogVisible = ref(false)
const dialogLoading = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const dialogForm = ref({ title: '', articleType: 0, isTop: 0, content: '' })
const dialogRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '-' }

async function loadData() {
  loading.value = true
  try {
    const res = await getArticleList({ pageNum: page.value, pageSize: pageSize.value })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch { /* handled */ } finally { loading.value = false }
}

function openAddDialog() {
  isEdit.value = false
  dialogForm.value = { title: '', articleType: 0, isTop: 0, content: '' }
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogForm.value = { id: row.id, title: row.title, articleType: row.articleType, isTop: row.isTop, content: row.content }
  dialogVisible.value = true
}

async function handleDialogSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (!valid) return
  dialogLoading.value = true
  try {
    if (isEdit.value) {
      await updateArticle(dialogForm.value)
      ElMessage.success('修改成功')
    } else {
      await addArticle(dialogForm.value)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadData()
  } catch { /* handled */ } finally { dialogLoading.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该资讯吗？', '警告', { type: 'warning' })
    await deleteArticle(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch { /* cancelled */ }
}

onMounted(() => { loadData() })
</script>

<style scoped>
</style>
