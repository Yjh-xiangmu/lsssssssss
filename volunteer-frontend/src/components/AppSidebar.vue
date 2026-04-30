<template>
  <div class="app-sidebar">
    <div class="sidebar-logo">
      <router-link to="/" class="logo-link">
        <span class="logo-icon">❤</span>
        <span class="logo-text">社区志愿者管理系统</span>
      </router-link>
    </div>

    <nav class="sidebar-nav">
      <template v-if="!isOrganizer">
        <router-link to="/" class="nav-item">
          <span class="nav-icon-text">🏠</span>
          <span>首页</span>
        </router-link>
        <router-link to="/articles" class="nav-item">
          <span class="nav-icon-text">📰</span>
          <span>资讯</span>
        </router-link>
        <router-link v-if="isLoggedIn" to="/products" class="nav-item">
          <span class="nav-icon-text">🎁</span>
          <span>积分商城</span>
        </router-link>
      </template>

      <template v-if="isLoggedIn && isVolunteer">
        <router-link to="/my-activities" class="nav-item">
          <span class="nav-icon-text">📋</span>
          <span>我的活动</span>
        </router-link>
        <router-link to="/badges" class="nav-item">
          <span class="nav-icon-text">🏅</span>
          <span>勋章</span>
        </router-link>
        <router-link to="/certificates" class="nav-item">
          <span class="nav-icon-text">📜</span>
          <span>我的证书</span>
        </router-link>
        <router-link to="/service-records" class="nav-item">
          <span class="nav-icon-text">📝</span>
          <span>服务记录</span>
        </router-link>
        <router-link to="/exchange-records" class="nav-item">
          <span class="nav-icon-text">🔄</span>
          <span>兑换记录</span>
        </router-link>
        <router-link to="/ai-chat" class="nav-item">
          <span class="nav-icon-text">🤖</span>
          <span>AI助手</span>
        </router-link>
      </template>

      <template v-if="isLoggedIn && (isOrganizer || isAdmin)">
        <router-link to="/organizer/dashboard" class="nav-item">
          <span class="nav-icon-text">📊</span>
          <span>组织者工作台</span>
        </router-link>
      </template>

      <template v-if="isLoggedIn && isAdmin">
        <router-link to="/admin/dashboard" class="nav-item">
          <span class="nav-icon-text">⚙️</span>
          <span>管理者工作台</span>
        </router-link>
        <router-link to="/admin/users" class="nav-item">
          <span class="nav-icon-text">👥</span>
          <span>用户管理</span>
        </router-link>
        <router-link to="/admin/activities" class="nav-item">
          <span class="nav-icon-text">📋</span>
          <span>活动管理</span>
        </router-link>
        <router-link to="/admin/products" class="nav-item">
          <span class="nav-icon-text">🎁</span>
          <span>商品管理</span>
        </router-link>
        <router-link to="/admin/articles" class="nav-item">
          <span class="nav-icon-text">📰</span>
          <span>资讯管理</span>
        </router-link>
        <router-link to="/admin/activity-types" class="nav-item">
          <span class="nav-icon-text">📁</span>
          <span>活动类型</span>
        </router-link>
        <router-link to="/admin/exchange-orders" class="nav-item">
          <span class="nav-icon-text">🔄</span>
          <span>兑换订单</span>
        </router-link>
        <router-link to="/admin/statistics" class="nav-item">
          <span class="nav-icon-text">📊</span>
          <span>数据统计</span>
        </router-link>
      </template>
    </nav>

    <div class="sidebar-footer">
      <template v-if="isLoggedIn">
        <router-link to="/notifications" class="nav-item notification-item">
          <el-badge :value="notificationStore.unreadCount" :hidden="notificationStore.unreadCount === 0" :max="99">
            <span class="nav-icon-text">🔔</span>
          </el-badge>
          <span>消息通知</span>
        </router-link>
        <el-dropdown trigger="click" @command="handleCommand" class="user-dropdown">
          <div class="user-info">
            <el-avatar :size="28" :src="sidebarAvatarSrc">
              {{ userInfo?.realName?.charAt(0) || 'U' }}
            </el-avatar>
            <span class="user-name">{{ userInfo?.realName || userInfo?.username }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
      <template v-else>
        <router-link to="/login" class="nav-item">
          <span class="nav-icon-text">🔑</span>
          <span>登录</span>
        </router-link>
        <router-link to="/register" class="nav-item">
          <span class="nav-icon-text">📝</span>
          <span>注册</span>
        </router-link>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useNotificationStore } from '@/stores/notification'

const router = useRouter()
const userStore = useUserStore()
const notificationStore = useNotificationStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)
const isVolunteer = computed(() => userStore.isVolunteer)
const isOrganizer = computed(() => userStore.isOrganizer)
const isAdmin = computed(() => userStore.isAdmin)
const userInfo = computed(() => userStore.userInfo)

const sidebarAvatarSrc = computed(() => {
  if (!userInfo.value?.avatar) return undefined
  const sep = userInfo.value.avatar.includes('?') ? '&' : '?'
  return `${userInfo.value.avatar}${sep}t=${userStore.avatarTs}`
})

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

let pollTimer = null

onMounted(() => {
  if (isLoggedIn.value) {
    notificationStore.fetchUnreadCount()
    pollTimer = setInterval(() => notificationStore.fetchUnreadCount(), 60000)
  }
})

onBeforeUnmount(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.app-sidebar {
  width: 220px;
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
  background: #fff;
  border-right: 1px solid #E4E7ED;
  display: flex;
  flex-direction: column;
  z-index: 100;
  overflow-y: auto;
}
.sidebar-logo {
  padding: 20px 16px;
  border-bottom: 1px solid #E4E7ED;
}
.logo-link {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: #303133;
}
.logo-icon {
  font-size: 24px;
  color: #409EFF;
}
.logo-text {
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}
.sidebar-nav {
  flex: 1;
  padding: 12px 8px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 6px;
  color: #606266;
  text-decoration: none;
  font-size: 14px;
  transition: background 0.2s, color 0.2s;
  cursor: pointer;
}
.nav-item:hover {
  background: #ECF5FF;
  color: #409EFF;
}
.nav-item.router-link-active {
  background: #ECF5FF;
  color: #409EFF;
  font-weight: 500;
}
.nav-icon-text {
  font-size: 18px;
  width: 24px;
  text-align: center;
  flex-shrink: 0;
}
.sidebar-footer {
  padding: 12px 8px;
  border-top: 1px solid #E4E7ED;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.notification-item {
  position: relative;
}
.user-dropdown {
  width: 100%;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
}
.user-info:hover {
  background: #F5F7FA;
}
.user-name {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 120px;
}
</style>
