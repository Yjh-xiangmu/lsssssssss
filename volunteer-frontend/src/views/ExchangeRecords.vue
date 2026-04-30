<template>
  <div class="page-container">
    <div class="page-header">
      <h2>兑换记录</h2>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && list.length === 0" description="暂无兑换记录" />
    <div v-if="!loading && list.length > 0">
      <el-table :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="productName" label="商品名称" min-width="140" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="totalPoints" label="消耗积分" width="100" />
        <el-table-column prop="receiveStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.receiveStatus === 0 ? 'warning' : 'success'">
              {{ row.receiveStatus === 0 ? '待发货' : '已发货' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="兑换时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getMyExchanges } from '@/api/exchange'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '-' }

async function loadData() {
  loading.value = true
  try {
    const res = await getMyExchanges({
      volunteerId: userStore.userId,
      pageNum: page.value,
      pageSize: pageSize.value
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
</style>
