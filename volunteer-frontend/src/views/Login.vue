<template>
  <div class="login-page">
    <div class="login-card">
      <h2 class="login-title">社区志愿者管理系统</h2>
      <p class="login-subtitle">志愿者管理系统</p>
      <el-tabs v-model="loginType" class="login-tabs">
        <el-tab-pane label="账号登录" name="account">
          <el-form ref="accountFormRef" :model="accountForm" :rules="accountRules" label-position="top">
            <el-form-item label="用户类型" prop="userType">
              <el-radio-group v-model="accountForm.userType">
                <el-radio :value="1">志愿者</el-radio>
                <el-radio :value="2">组织者</el-radio>
                <el-radio :value="3">管理员</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="用户名" prop="username">
              <el-input v-model="accountForm.username" placeholder="请输入用户名" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="accountForm.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
            <el-form-item label="图形验证码" prop="captchaCode">
              <div class="captcha-row">
                <el-input v-model="accountForm.captchaCode" placeholder="请输入验证码" />
                <img :src="captchaSrc" class="captcha-img" @click="refreshCaptcha" title="点击刷新" />
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" style="width: 100%" @click="handleAccountLogin">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="邮箱登录" name="email">
          <el-form ref="emailFormRef" :model="emailForm" :rules="emailRules" label-position="top">
            <el-form-item label="用户类型" prop="userType">
              <el-radio-group v-model="emailForm.userType">
                <el-radio :value="1">志愿者</el-radio>
                <el-radio :value="2">组织者</el-radio>
                <el-radio :value="3">管理员</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="emailForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="邮箱验证码" prop="code">
              <div class="captcha-row">
                <el-input v-model="emailForm.code" placeholder="请输入验证码" />
                <el-button :disabled="emailCooldown > 0" @click="handleSendCode">
                  {{ emailCooldown > 0 ? `${emailCooldown}s后重试` : '发送验证码' }}
                </el-button>
              </div>
            </el-form-item>
            <el-form-item label="图形验证码" prop="captchaCode">
              <div class="captcha-row">
                <el-input v-model="emailForm.captchaCode" placeholder="请输入验证码" />
                <img :src="captchaSrc" class="captcha-img" @click="refreshCaptcha" title="点击刷新" />
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" style="width: 100%" @click="handleEmailLogin">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
      <div class="login-footer">
        <router-link to="/forgot-password">忘记密码？</router-link>
        <router-link to="/register">注册账号</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { login, loginByEmail, getCaptchaImage, sendEmailCode } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginType = ref('account')
const loading = ref(false)
const captchaSrc = ref('')
const captchaKey = ref('')
const emailCooldown = ref(0)
let emailTimer = null

const accountFormRef = ref(null)
const emailFormRef = ref(null)

const accountForm = ref({
  username: '',
  password: '',
  userType: 1,
  captchaKey: '',
  captchaCode: ''
})

const emailForm = ref({
  email: '',
  code: '',
  userType: 1,
  captchaKey: '',
  captchaCode: ''
})

const accountRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }],
  captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const emailRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }],
  captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

// Fetch captcha image from backend
async function refreshCaptcha() {
  try {
    const res = await getCaptchaImage()
    captchaSrc.value = URL.createObjectURL(res.data)
    captchaKey.value = res.headers['captcha-key'] || ''
    accountForm.value.captchaKey = captchaKey.value
    emailForm.value.captchaKey = captchaKey.value
  } catch {
    ElMessage.error('获取验证码失败')
  }
}

async function handleAccountLogin() {
  const valid = await accountFormRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await login(accountForm.value)
    userStore.setLogin(res.data)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch {
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

async function handleEmailLogin() {
  const valid = await emailFormRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await loginByEmail(emailForm.value)
    userStore.setLogin(res.data)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch {
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

async function handleSendCode() {
  if (!emailForm.value.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }
  try {
    await sendEmailCode(emailForm.value.email)
    ElMessage.success('验证码已发送')
    emailCooldown.value = 60
    emailTimer = setInterval(() => {
      emailCooldown.value--
      if (emailCooldown.value <= 0) clearInterval(emailTimer)
    }, 1000)
  } catch {
    // error handled by interceptor
  }
}

onMounted(() => {
  refreshCaptcha()
})
</script>

<style scoped>
.login-page {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #F5F7FA;
  padding: 20px;
}
.login-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 40px;
  width: 100%;
  max-width: 440px;
}
.login-title {
  text-align: center;
  font-size: 24px;
  color: #303133;
  margin-bottom: 4px;
}
.login-subtitle {
  text-align: center;
  color: #909399;
  margin-bottom: 24px;
  font-size: 14px;
}
.captcha-row {
  display: flex;
  gap: 8px;
  width: 100%;
}
.captcha-row .el-input {
  flex: 1;
}
.captcha-img {
  height: 32px;
  cursor: pointer;
  border-radius: 4px;
  border: 1px solid #DCDFE6;
}
.login-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
  font-size: 13px;
}
</style>
