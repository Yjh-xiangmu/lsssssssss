<template>
  <div class="page-container">
    <div class="page-header">
      <h2>我的证书</h2>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && list.length === 0" description="暂无证书" />
    <div v-if="!loading && list.length > 0" class="cert-list">
      <div v-for="cert in list" :key="cert.id" class="cert-card card">
        <div class="cert-icon">📜</div>
        <div class="cert-info">
          <h3>{{ cert.activityTitle || '服务证书' }}</h3>
          <div class="cert-meta">
            <span class="text-secondary">证书编号：{{ cert.certNo }}</span>
            <span class="text-secondary">服务时长：{{ cert.serviceHours }}小时</span>
            <span class="text-secondary">颁发日期：{{ formatDate(cert.issueDate) }}</span>
          </div>
        </div>
        <div class="cert-actions">
          <el-button type="primary" size="small" @click="handleDownload(cert)">下载PDF</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getMyCertificates, downloadCertificate } from '@/api/certificate'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(true)
const list = ref([])

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD') : '-' }

async function loadData() {
  loading.value = true
  try {
    const res = await getMyCertificates(userStore.userId)
    list.value = res.data || []
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleDownload(cert) {
  try {
    const res = await downloadCertificate(cert.id)
    const blob = new Blob([res.data], { type: 'application/pdf' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${cert.volunteerName || '证书'}_${cert.certNo}.pdf`
    a.click()
    URL.revokeObjectURL(url)
  } catch {
    ElMessage.error('下载失败')
  }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.cert-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.cert-card {
  display: flex;
  align-items: center;
  gap: 16px;
}
.cert-icon {
  font-size: 36px;
}
.cert-info {
  flex: 1;
}
.cert-info h3 {
  font-size: 15px;
  margin-bottom: 6px;
}
.cert-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
}
.cert-actions {
  flex-shrink: 0;
}
</style>
