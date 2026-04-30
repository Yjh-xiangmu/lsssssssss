<template>
  <div class="page-container">
    <div class="page-header">
      <h2>积分商城</h2>
      <div v-if="userStore.isLoggedIn && userStore.isVolunteer" class="points-info">
        可用积分：<span class="text-primary" style="font-weight: 600">{{ userStore.userInfo?.points || 0 }}</span>
      </div>
    </div>
    <div class="filter-bar mb-16">
      <el-input v-model="keyword" placeholder="搜索商品" clearable style="width: 200px" @keyup.enter="loadProducts" />
      <el-button type="primary" @click="loadProducts">搜索</el-button>
    </div>
    <LoadingState :loading="loading" />
    <EmptyState v-if="!loading && products.length === 0" description="暂无商品" />
    <div v-if="!loading && products.length > 0" class="product-grid">
      <div v-for="item in products" :key="item.id" class="product-card card">
        <div class="product-image">
          <img v-if="item.image" :src="item.image" alt="" />
          <div v-else class="image-placeholder">商品</div>
        </div>
        <div class="product-info">
          <h3>{{ item.name }}</h3>
          <div class="product-meta">
            <span class="product-price">{{ item.price }}积分</span>
            <span class="text-secondary">库存：{{ item.stock }}</span>
          </div>
          <el-button
            type="primary"
            size="small"
            :disabled="!userStore.isLoggedIn || !userStore.isVolunteer || item.stock <= 0"
            @click="openExchangeDialog(item)"
          >
            兑换
          </el-button>
        </div>
      </div>
    </div>
    <Pagination v-if="total > 0" :total="total" v-model:page="page" v-model:limit="pageSize" @change="loadProducts" />

    <!-- Exchange dialog -->
    <el-dialog v-model="exchangeVisible" title="兑换商品" width="440px">
      <el-form ref="exchangeFormRef" :model="exchangeForm" :rules="exchangeRules" label-position="top">
        <p class="mb-16">商品：<strong>{{ selectedProduct?.name }}</strong></p>
        <p class="mb-16">单价：<span class="text-primary">{{ selectedProduct?.price }}积分</span></p>
        <el-form-item label="兑换数量" prop="quantity">
          <el-input-number v-model="exchangeForm.quantity" :min="1" :max="selectedProduct?.stock || 1" />
        </el-form-item>
        <p class="mb-16">合计：<span class="text-danger">{{ (selectedProduct?.price || 0) * exchangeForm.quantity }}积分</span></p>
        <el-form-item label="收件人姓名" prop="receiverName">
          <el-input v-model="exchangeForm.receiverName" placeholder="请输入收件人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="receiverPhone">
          <el-input v-model="exchangeForm.receiverPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="收货地址" prop="receiverAddress">
          <el-input v-model="exchangeForm.receiverAddress" placeholder="请输入收货地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="exchangeVisible = false">取消</el-button>
        <el-button type="primary" :loading="exchangeLoading" @click="handleExchange">确认兑换</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getProductList, exchangeProduct } from '@/api/product'
import Pagination from '@/components/Pagination.vue'
import LoadingState from '@/components/LoadingState.vue'
import EmptyState from '@/components/EmptyState.vue'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const products = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(12)
const keyword = ref('')

const exchangeVisible = ref(false)
const exchangeLoading = ref(false)
const selectedProduct = ref(null)
const exchangeFormRef = ref(null)
const exchangeForm = ref({ quantity: 1, receiverName: '', receiverPhone: '', receiverAddress: '' })

const exchangeRules = {
  quantity: [{ required: true, message: '请输入数量', trigger: 'change' }],
  receiverName: [{ required: true, message: '请输入收件人', trigger: 'blur' }],
  receiverPhone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  receiverAddress: [{ required: true, message: '请输入地址', trigger: 'blur' }]
}

async function loadProducts() {
  loading.value = true
  try {
    const res = await getProductList({
      pageNum: page.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      status: 1
    })
    products.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

function openExchangeDialog(product) {
  selectedProduct.value = product
  exchangeForm.value = { quantity: 1, receiverName: '', receiverPhone: '', receiverAddress: '' }
  exchangeVisible.value = true
}

async function handleExchange() {
  const valid = await exchangeFormRef.value?.validate().catch(() => false)
  if (!valid) return
  exchangeLoading.value = true
  try {
    await exchangeProduct({
      volunteerId: userStore.userId,
      productId: selectedProduct.value.id,
      quantity: exchangeForm.value.quantity,
      receiverName: exchangeForm.value.receiverName,
      receiverPhone: exchangeForm.value.receiverPhone,
      receiverAddress: exchangeForm.value.receiverAddress
    })
    ElMessage.success('兑换成功')
    exchangeVisible.value = false
    loadProducts()
  } catch {
    // handled
  } finally {
    exchangeLoading.value = false
  }
}

onMounted(() => { loadProducts() })
</script>

<style scoped>
.filter-bar {
  display: flex;
  gap: 8px;
}
.points-info {
  font-size: 14px;
  color: #606266;
}
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
@media (max-width: 1000px) { .product-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 700px) { .product-grid { grid-template-columns: repeat(2, 1fr); } }
.product-card {
  padding: 0;
  overflow: hidden;
}
.product-image {
  height: 120px;
  background: #F5F7FA;
  overflow: hidden;
}
.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.image-placeholder {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #C0C4CC;
}
.product-info {
  padding: 12px;
}
.product-info h3 {
  font-size: 14px;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 13px;
}
.product-price {
  color: #F56C6C;
  font-weight: 600;
}
</style>
