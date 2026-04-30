<template>
  <div class="page-container">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑活动' : '创建活动' }}</h2>
    </div>
    <div class="card">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width: 700px">
        <el-form-item label="活动名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动类型" prop="activityType">
          <el-select v-model="form.activityType" placeholder="请选择活动类型">
            <el-option v-for="t in typeList" :key="t.id" :label="t.typeName" :value="t.typeName" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务区域" prop="area">
          <el-input v-model="form.area" placeholder="请输入服务区域" />
        </el-form-item>
        <el-form-item label="招募人数" prop="recruitCount">
          <el-input-number v-model="form.recruitCount" :min="1" />
        </el-form-item>
        <el-form-item label="预计时长(h)" prop="estimatedHours">
          <el-input-number v-model="form.estimatedHours" :min="0.5" :step="0.5" :precision="1" />
        </el-form-item>
        <el-form-item label="奖励积分" prop="rewardPoints">
          <el-input-number v-model="form.rewardPoints" :min="0" />
        </el-form-item>
        <el-form-item label="报名开始时间" prop="signupStartTime">
          <el-date-picker v-model="form.signupStartTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="报名结束时间" prop="signupEndTime">
          <el-date-picker v-model="form.signupEndTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="活动开始时间" prop="activityStartTime">
          <el-date-picker v-model="form.activityStartTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="活动结束时间" prop="activityEndTime">
          <el-date-picker v-model="form.activityEndTime" type="datetime" placeholder="选择时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="需要审核" prop="needAudit">
          <el-radio-group v-model="form.needAudit">
            <el-radio :value="1">是</el-radio>
            <el-radio :value="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="活动详情" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入活动详情" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">{{ isEdit ? '保存修改' : '创建活动' }}</el-button>
          <el-button @click="router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getActivityById, createActivity, updateActivity, getActiveActivityTypes } from '@/api/activity'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const submitLoading = ref(false)
const typeList = ref([])

const isEdit = computed(() => !!route.params.id)

const form = ref({
  title: '',
  activityType: '',
  area: '',
  recruitCount: 10,
  estimatedHours: 3,
  rewardPoints: 100,
  signupStartTime: '',
  signupEndTime: '',
  activityStartTime: '',
  activityEndTime: '',
  needAudit: 0,
  content: ''
})

const rules = {
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  activityType: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  recruitCount: [{ required: true, message: '请输入招募人数', trigger: 'change' }],
  activityStartTime: [{ required: true, message: '请选择活动开始时间', trigger: 'change' }],
  activityEndTime: [{ required: true, message: '请选择活动结束时间', trigger: 'change' }]
}

async function loadTypeList() {
  try {
    const res = await getActiveActivityTypes()
    typeList.value = res.data || []
  } catch { /* ignore */ }
}

async function loadActivity() {
  if (!isEdit.value) return
  try {
    const res = await getActivityById(route.params.id)
    const a = res.data
    form.value = {
      title: a.title,
      activityType: a.activityType,
      area: a.area,
      recruitCount: a.recruitCount,
      estimatedHours: a.estimatedHours,
      rewardPoints: a.rewardPoints,
      signupStartTime: a.signupStartTime,
      signupEndTime: a.signupEndTime,
      activityStartTime: a.activityStartTime,
      activityEndTime: a.activityEndTime,
      needAudit: a.needAudit,
      content: a.content
    }
  } catch {
    ElMessage.error('活动不存在')
    router.back()
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    const payload = { ...form.value, organizerId: userStore.userId }
    if (isEdit.value) {
      payload.id = Number(route.params.id)
      await updateActivity(payload)
      ElMessage.success('修改成功')
    } else {
      payload.status = 0
      await createActivity(payload)
      ElMessage.success('创建成功')
    }
    router.push('/organizer/activities')
  } catch {
    // handled
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadTypeList()
  loadActivity()
})
</script>

<style scoped>
</style>
