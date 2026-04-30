<template>
  <el-config-provider :locale="zhCn">
    <!-- Full-screen layout for login/register/forgot-password -->
    <template v-if="isFullPage">
      <router-view v-slot="{ Component }">
        <transition name="fade-slide" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </template>

    <!-- Sidebar layout for all other pages -->
    <template v-else>
      <AppSidebar />
      <div class="layout-main">
        <main class="main-content">
          <router-view v-slot="{ Component }">
            <transition name="fade-slide" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </main>
        <AppFooter />
      </div>
    </template>

    <!-- Floating AI chat button -->
    <router-link
      v-if="showAiButton"
      to="/ai-chat"
      class="ai-fab"
      title="AI 助手"
    >
      <span class="ai-fab-icon">🤖</span>
    </router-link>
  </el-config-provider>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import AppSidebar from '@/components/AppSidebar.vue'
import AppFooter from '@/components/AppFooter.vue'

const route = useRoute()

const fullPageRoutes = ['Login', 'Register', 'ForgotPassword']
const isFullPage = computed(() => fullPageRoutes.includes(route.name))

const showAiButton = computed(() => {
  return !fullPageRoutes.includes(route.name)
})
</script>

<style scoped>
.layout-main {
  margin-left: 220px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #F5F7FA;
}
.main-content {
  flex: 1;
}
.ai-fab {
  position: fixed;
  right: 28px;
  bottom: 28px;
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: #409EFF;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  z-index: 99;
  text-decoration: none;
}
.ai-fab:hover {
  transform: scale(1.08);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.5);
}
.ai-fab-icon {
  font-size: 24px;
}
</style>
