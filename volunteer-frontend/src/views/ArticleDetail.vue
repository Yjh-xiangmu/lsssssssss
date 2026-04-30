<template>
  <div class="page-container">
    <LoadingState :loading="loading" />
    <div v-if="!loading && article" class="detail-content">
      <el-page-header @back="router.back()" :title="'返回'">
        <template #content>
          <span class="detail-title">{{ article.title }}</span>
        </template>
      </el-page-header>
      <div class="article-body card mt-20">
        <div class="article-meta mb-16">
          <span class="text-secondary">{{ formatTime(article.createTime) }}</span>
          <span class="text-secondary">{{ article.views || 0 }}次浏览</span>
        </div>
        <el-divider />
        <div v-html="article.content || '暂无内容'" class="content-html"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getArticleById } from '@/api/article'
import LoadingState from '@/components/LoadingState.vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const article = ref(null)

function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '' }

async function loadDetail() {
  loading.value = true
  try {
    const res = await getArticleById(route.params.id)
    article.value = res.data
  } catch {
    ElMessage.error('资讯不存在')
    router.back()
  } finally {
    loading.value = false
  }
}

onMounted(() => { loadDetail() })
</script>

<style scoped>
.detail-title {
  font-size: 18px;
  font-weight: 600;
}
.article-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
}
.content-html {
  line-height: 1.8;
  color: #606266;
}
</style>
