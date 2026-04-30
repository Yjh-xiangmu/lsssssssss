<template>
  <div class="page-container">
    <div class="page-header">
      <h2>兑换订单</h2>
    </div>
    <div class="filter-bar mb-16">
      <el-select v-model="statusFilter" placeholder="发货状态" clearable style="width: 120px" @change="loadData">
        <el-option label="待发货" :value="0" />
        <el-option label="已发货" :value="1" />
      </el-select>
    </div>
    <LoadingState :loading="loading" />
    <div v-if="!loading">
      <el-table :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="productName" label="商品" min-width="140" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="totalPoints" label="消耗积分" width="100" />
        <el-table-column prop="receiverName" label="收件人" width="100" />
        <el-table-column prop="receiverPhone" label="电话" width="130" />
        <el-table-column prop="receiverAddress" label="地址" min-width="160" />
        <el-table-column prop="receiveStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.receiveStatus === 0 ? 'warning' : 'success'">
              {{ row.receiveStatus === 0 ? '待发货' : '已发货' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleShip(row)" v-if="row.receiveStatus === 0">发货</el-button>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllExchanges, shipOrder } from '@/api/exchange'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const statusFilter = ref(null)

async function loadData() {
  loading.value = true
  try {
    const res = await getAllExchanges({
      pageNum: page.value,
      pageSize: pageSize.value,
      status: statusFilter.value ?? undefined
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch { /* handled */ } finally { loading.value = false }
}

async function handleShip(row) {
  try {
    await ElMessageBox.confirm('确定发货吗？', '提示')
    await shipOrder(row.id)
    ElMessage.success('发货成功')
    loadData()
  } catch { /* cancelled */ }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.filter-bar { display: flex; gap: 8px; }
</style>
