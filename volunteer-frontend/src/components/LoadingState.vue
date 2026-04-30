<template>
  <div class="loading-state" v-if="loading">
    <el-icon class="loading-icon" :size="24"><Loading /></el-icon>
    <span class="loading-text">{{ text }}</span>
  </div>
</template>

<script setup>
import { Loading } from '@element-plus/icons-vue'

defineProps({
  loading: { type: Boolean, default: true },
  text: { type: String, default: '加载中...' }
})
</script>

<style scoped>
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #909399;
}
.loading-icon {
  animation: spin 1s linear infinite;
  color: #409EFF;
  margin-bottom: 8px;
}
@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
.loading-text {
  font-size: 14px;
}
</style>
