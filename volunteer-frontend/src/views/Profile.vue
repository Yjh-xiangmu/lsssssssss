<template>
  <div class="page-container">
    <div class="page-header">
      <h2>个人中心</h2>
    </div>
    <LoadingState :loading="loading" />
    <div v-if="!loading && user" class="profile-content">
      <!-- User info card -->
      <div class="profile-card card">
        <div class="profile-avatar">
          <el-avatar :size="72" :src="avatarUrl">
            {{ user.realName?.charAt(0) || 'U' }}
          </el-avatar>
          <el-upload :auto-upload="false" :show-file-list="false" accept="image/*" :on-change="handleAvatarChange">
            <el-button size="small" class="mt-8">更换头像</el-button>
          </el-upload>
        </div>
        <div class="profile-info">
          <h3>{{ user.realName || user.username }}</h3>
          <div class="info-row">
            <span class="text-secondary">用户类型：{{ userTypeText(user.userType) }}</span>
            <span class="text-secondary">星级：{{ user.starLevel || 1 }}星</span>
          </div>
          <div class="stats-row">
            <div class="stat-item">
              <span class="stat-value">{{ user.totalHours || 0 }}</span>
              <span class="stat-label">服务时长(h)</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ user.points || 0 }}</span>
              <span class="stat-label">可用积分</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ user.totalPoints || 0 }}</span>
              <span class="stat-label">累计积分</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Edit form -->
      <div class="card mt-16">
        <h3 class="mb-16">修改个人信息</h3>
        <el-form ref="formRef" :model="form" label-width="100px" style="max-width: 500px">
          <el-form-item label="真实姓名">
            <el-input v-model="form.realName" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="form.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" />
          </el-form-item>
          <el-form-item label="地址">
            <el-input v-model="form.address" />
          </el-form-item>
          <el-form-item label="擅长技能">
            <el-input v-model="form.skills" placeholder="如：急救,翻译" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saveLoading" @click="handleSave">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- Change password -->
      <div class="card mt-16">
        <h3 class="mb-16">修改密码</h3>
        <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwdForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="pwdLoading" @click="handleChangePwd">修改密码</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getUserById, updateUserInfo, changePassword, uploadAvatar } from '@/api/user'
import LoadingState from '@/components/LoadingState.vue'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const loading = ref(true)
const saveLoading = ref(false)
const pwdLoading = ref(false)
const user = ref(null)
const formRef = ref(null)
const pwdFormRef = ref(null)

const form = ref({ realName: '', phone: '', email: '', address: '', skills: '' })
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else { callback() }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

function userTypeText(t) {
  const map = { 1: '志愿者', 2: '组织者', 3: '管理员' }
  return map[t] || '未知'
}

// Use store-level avatarTs to bust cache only when avatar actually changes
const avatarUrl = computed(() => {
  if (!user.value?.avatar) return undefined
  const sep = user.value.avatar.includes('?') ? '&' : '?'
  return `${user.value.avatar}${sep}t=${userStore.avatarTs}`
})

async function loadUser() {
  loading.value = true
  try {
    const res = await getUserById(userStore.userId)
    user.value = res.data
    // Sync avatar to global store so header displays correctly
    if (res.data.avatar) {
      userStore.updateUserInfo({ avatar: res.data.avatar })
    }
    form.value = {
      realName: res.data.realName || '',
      phone: res.data.phone || '',
      email: res.data.email || '',
      address: res.data.address || '',
      skills: res.data.skills || ''
    }
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  saveLoading.value = true
  try {
    await updateUserInfo({ userId: userStore.userId, ...form.value })
    ElMessage.success('修改成功')
    userStore.updateUserInfo(form.value)
    loadUser()
  } catch {
    // handled
  } finally {
    saveLoading.value = false
  }
}

async function handleChangePwd() {
  const valid = await pwdFormRef.value?.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  try {
    await changePassword({
      userId: userStore.userId,
      oldPassword: pwdForm.value.oldPassword,
      newPassword: pwdForm.value.newPassword
    })
    ElMessage.success('密码修改成功')
    pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch {
    // handled
  } finally {
    pwdLoading.value = false
  }
}

async function handleAvatarChange(file) {
  try {
    const res = await uploadAvatar(userStore.userId, file.raw)
    ElMessage.success('头像更新成功')
    userStore.updateUserInfo({ avatar: res.data })
    loadUser()
  } catch {
    // handled
  }
}

onMounted(() => { loadUser() })
</script>

<style scoped>
.profile-card {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}
.profile-avatar {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.profile-info {
  flex: 1;
}
.profile-info h3 {
  font-size: 20px;
  margin-bottom: 8px;
}
.info-row {
  display: flex;
  gap: 16px;
  font-size: 14px;
  margin-bottom: 16px;
}
.stats-row {
  display: flex;
  gap: 32px;
}
.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.stat-value {
  font-size: 22px;
  font-weight: 600;
  color: #409EFF;
}
.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}
</style>
