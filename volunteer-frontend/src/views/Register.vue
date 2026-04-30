<template>
  <div class="register-page">
    <div class="register-card">
      <h2 class="page-title">注册账号</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户类型" prop="userType">
          <el-radio-group v-model="form.userType">
            <el-radio :value="1">志愿者</el-radio>
            <el-radio :value="2">组织者</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="居住社区">
          <el-input v-model="form.community" placeholder="请输入居住社区（选填）" />
        </el-form-item>
        <el-form-item label="擅长技能">
          <el-input v-model="form.skills" placeholder="如：急救,翻译（选填，逗号分隔）" />
        </el-form-item>
        <el-form-item label="头像">
          <el-upload
            :auto-upload="false"
            :limit="1"
            accept="image/*"
            :on-change="handleAvatarChange"
            :on-remove="handleAvatarRemove"
          >
            <el-button size="small">选择头像</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="handleRegister">注册</el-button>
        </el-form-item>
      </el-form>
      <div class="form-footer">
        已有账号？<router-link to="/login">去登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const avatarFile = ref(null)

const form = ref({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  idCard: '',
  community: '',
  skills: '',
  userType: 1
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }]
}

function handleAvatarChange(file) {
  avatarFile.value = file.raw
}

function handleAvatarRemove() {
  avatarFile.value = null
}

async function handleRegister() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const formData = new FormData()
    // 将表单数据封装为 JSON Blob，命名为 'request'
    formData.append('request', new Blob([JSON.stringify(form.value)], { type: 'application/json' }))
    // 如果有头像文件，添加到 FormData
    if (avatarFile.value) {
      formData.append('avatar', avatarFile.value)
    }
    const res = await register(formData)
    ElMessage.success('注册成功')
    // Auto-login after registration
    if (res.data?.token) {
      userStore.setLogin(res.data)
      router.push('/')
    } else {
      router.push('/login')
    }
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100%;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  background: #F5F7FA;
  padding: 40px 20px;
}
.register-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 40px;
  width: 100%;
  max-width: 520px;
}
.page-title {
  text-align: center;
  font-size: 22px;
  color: #303133;
  margin-bottom: 24px;
}
.form-footer {
  text-align: center;
  font-size: 13px;
  color: #909399;
}
</style>
