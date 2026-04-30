<template>
  <div class="page-container">
    <div class="page-header">
      <h2>资讯列表</h2>
    </div>
    <div class="filter-bar mb-16">
      <el-input v-model="keyword" placeholder="搜索资讯标题" clearable style="width: 240px" @keyup.enter="loadData" />
      <el-button type="primary" @click="loadData">搜索</el-button>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && list.length === 0" />
    <div v-if="!loading && list.length > 0" class="article-list">
      <div v-for="item in list" :key="item.id" class="article-item card" @click="router.push(`/article/${item.id}`)">
        <div class="article-cover" v-if="item.coverImage">
          <img :src="item.coverImage" alt="" />
        </div>
        <div class="article-info">
          <h3>{{ item.title }}</h3>
          <div class="article-meta">
            <span class="text-secondary">{{ formatTime(item.createTime) }}</span>
            <span class="text-secondary">{{ item.views || 0 }}次浏览</span>
          </div>
        </div>
      </div>
    </div>
    <Pagination v-if="total > 0" :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getArticleList } from '@/api/article'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')

function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '' }

async function loadData() {
  loading.value = true
  try {
    const res = await getArticleList({
      pageNum: page.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.filter-bar {
  display: flex;
  gap: 8px;
}
.article-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.article-item {
  cursor: pointer;
  display: flex;
  gap: 16px;
  transition: background 0.2s;
  padding: 16px;
}
.article-item:hover {
  background: #F5F7FA;
}
.article-cover {
  width: 160px;
  height: 100px;
  flex-shrink: 0;
  border-radius: 4px;
  overflow: hidden;
  background: #F5F7FA;
}
.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.article-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.article-info h3 {
  font-size: 16px;
  font-weight: 500;
  line-height: 1.5;
}
.article-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
}
</style>
