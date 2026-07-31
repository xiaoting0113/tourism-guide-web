<template>
  <div>
    <h2>我的订单</h2>
    <el-table :data="orders" style="width:100%" v-loading="loading">
      <el-table-column prop="id" label="编号" width="80" />
      <el-table-column prop="quantity" label="数量" width="80" />
      <el-table-column prop="totalPrice" label="金额" width="100">
        <template #default="{ row }">¥{{ row.totalPrice }}</template>
      </el-table-column>
      <el-table-column prop="receiverName" label="收货人" width="100" />
      <el-table-column prop="receiverPhone" label="电话" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.text }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" size="small" type="success" @click="doPay(row.id)">支付</el-button>
          <el-button v-if="row.status === 0" size="small" type="danger" @click="doCancel(row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!orders.length" description="暂无订单" />
    <el-pagination v-if="total > size" style="margin-top:20px;text-align:center" background layout="prev,pager,next"
      :total="total" :page-size="size" v-model:current-page="page" @current-change="fetch" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyOrders, cancelOrder, payOrder } from '../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref(1)
const size = ref(10)
const statusMap = {
  0: { text: '待支付', type: 'warning' },
  1: { text: '已支付', type: 'success' },
  2: { text: '已发货', type: 'primary' },
  3: { text: '已完成', type: 'info' },
  4: { text: '已取消', type: 'danger' }
}

onMounted(() => fetch())

async function fetch() {
  loading.value = true
  try {
    const r = await getMyOrders({ page: page.value, size: size.value })
    orders.value = r.data?.records || []
    total.value = r.data?.total || 0
  } catch (e) {
    ElMessage.error('加载订单列表失败')
  } finally { loading.value = false }
}

async function doCancel(id) {
  try {
    await ElMessageBox.confirm('确认取消订单？', '提示', { type: 'warning' })
    await cancelOrder(id)
    ElMessage.success('已取消')
    orders.value = orders.value.map(o => o.id === id ? { ...o, status: 4 } : o)
  } catch (e) {}
}

async function doPay(orderId) {
  try {
    const res = await payOrder(orderId)
    if (res.data?.payForm) {
      const win = window.open('about:blank', 'pay', 'width=480,height=520')
      if (win) {
        win.document.write(res.data.payForm)
        win.document.close()
        const checkClosed = setInterval(() => {
          if (win.closed) {
            clearInterval(checkClosed)
            orders.value = orders.value.map(o => o.id === orderId ? { ...o, status: 1 } : o)
            ElMessage.success('支付成功（模拟）')
          }
        }, 500)
      }
    }
  } catch (e) {
    ElMessage.error('支付失败，请重试')
  }
}
</script>
