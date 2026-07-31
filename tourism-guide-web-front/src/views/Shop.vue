<template>
  <div>
    <h2>旅游商城</h2>
    <el-row :gutter="20" style="margin-top:20px" v-loading="loading">
      <el-col :span="6" v-for="item in products" :key="item.id" style="margin-bottom:20px">
        <el-card shadow="hover" :body-style="{ padding: '0' }">
          <el-image :src="item.imageUrl" fit="cover" style="height:180px;width:100%">
            <template #error><div class="img-place">暂无图片</div></template>
          </el-image>
          <div style="padding:14px">
            <h4>{{ item.name }}</h4>
            <p class="desc">{{ item.description ? item.description.substring(0, 30) + '...' : '' }}</p>
            <div class="price-row">
              <span class="price">¥{{ item.price }}</span>
              <span class="stock">库存: {{ item.stock }}</span>
            </div>
            <el-button v-if="userStore.token" type="primary" size="small" style="width:100%;margin-top:8px" @click="showBuy(item)">立即购买</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-pagination v-if="total > size" style="margin-top:20px;text-align:center" background layout="prev,pager,next"
      :total="total" :page-size="size" v-model:current-page="page" @current-change="fetch" />

    <el-dialog v-model="buyVisible" title="确认订单" width="420px">
      <el-form :model="buyForm" :rules="buyRules" ref="buyFormRef" label-width="80px">
        <el-form-item label="商品">{{ selectedProduct?.name }}</el-form-item>
        <el-form-item label="单价">¥{{ selectedProduct?.price }}</el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="buyForm.quantity" :min="1" :max="selectedProduct?.stock || 1" />
        </el-form-item>
        <el-form-item label="总价">¥{{ (selectedProduct?.price || 0) * buyForm.quantity }}</el-form-item>
        <el-form-item label="收货人" prop="receiverName"><el-input v-model="buyForm.receiverName" placeholder="姓名" /></el-form-item>
        <el-form-item label="电话" prop="receiverPhone"><el-input v-model="buyForm.receiverPhone" placeholder="手机号" /></el-form-item>
        <el-form-item label="地址" prop="receiverAddress"><el-input v-model="buyForm.receiverAddress" placeholder="收货地址" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="buyVisible = false">取消</el-button>
        <el-button type="primary" :loading="orderLoading" @click="doBuy">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getProducts, createOrder, payOrder } from '../api/order'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const products = ref([])
const buyVisible = ref(false)
const selectedProduct = ref(null)
const orderLoading = ref(false)
const loading = ref(false)
const total = ref(0)
const page = ref(1)
const size = ref(12)
const buyFormRef = ref(null)
const buyForm = ref({ quantity: 1, receiverName: '', receiverPhone: '', receiverAddress: '' })
const buyRules = {
  receiverName: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  receiverPhone: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  receiverAddress: [{ required: true, message: '请输入收货地址', trigger: 'blur' }]
}

onMounted(() => fetch())

async function fetch() {
  loading.value = true
  try {
    const r = await getProducts({ page: page.value, size: size.value })
    products.value = r.data || []
    total.value = r.total || 0
  } catch (e) {
    ElMessage.error('加载商品失败')
  } finally { loading.value = false }
}

function showBuy(item) {
  selectedProduct.value = item
  buyForm.value = { quantity: 1, receiverName: '', receiverPhone: '', receiverAddress: '' }
  buyVisible.value = true
}

async function doBuy() {
  const valid = await buyFormRef.value.validate().catch(() => false)
  if (!valid) return
  orderLoading.value = true
  try {
    const res = await createOrder({ productId: selectedProduct.value.id, ...buyForm.value })
    const orderId = res.data?.id
    const quantity = buyForm.value.quantity
    ElMessage.success('下单成功，正在跳转支付...')
    buyVisible.value = false
    const payRes = await payOrder(orderId)
    if (payRes.data?.payForm) {
      const win = window.open('about:blank', 'pay', 'width=480,height=520')
      if (win) {
        win.document.write(payRes.data.payForm)
        win.document.close()
        const checkClosed = setInterval(() => {
          if (win.closed) {
            clearInterval(checkClosed)
            const p = products.value.find(p => p.id === selectedProduct.value.id)
            if (p) p.stock = Math.max(0, p.stock - quantity)
            ElMessage.success('支付成功（模拟）')
          }
        }, 500)
      }
    }
  } catch (e) {
    ElMessage.error('下单失败，请重试')
  } finally {
    orderLoading.value = false
  }
}
</script>

<style scoped>
h2 { font-size: 22px; }
h4 { font-size: 16px; margin-bottom: 5px; }
.desc { font-size: 13px; color: #909399; margin-bottom: 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.price-row { display: flex; justify-content: space-between; align-items: center; }
.price { color: #222; font-size: 18px; font-weight: bold; }
.stock { font-size: 12px; color: #c0c4cc; }
.img-place { background:#f5f7fa; height:180px; display:flex; align-items:center; justify-content:center; color:#c0c4cc; }
</style>
