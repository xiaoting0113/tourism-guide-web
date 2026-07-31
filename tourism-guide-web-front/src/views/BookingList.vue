<template>
  <div>
    <h2>我的预约</h2>
    <el-table :data="bookings" style="width:100%" v-loading="loading">
      <el-table-column prop="id" label="编号" width="80" />
      <el-table-column prop="bookingDate" label="预约日期" width="120" />
      <el-table-column prop="peopleCount" label="人数" width="60" />
      <el-table-column prop="totalPrice" label="金额" width="100">
        <template #default="{ row }">&yen;{{ row.totalPrice }}</template>
      </el-table-column>
      <el-table-column prop="contactName" label="联系人" width="80" />
      <el-table-column prop="contactPhone" label="联系电话" width="120" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.text }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" size="small" type="success" @click="doPay(row.id)">支付</el-button>
          <el-button v-if="row.status === 0" size="small" type="danger" @click="doCancel(row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!bookings.length" description="暂无预约" />
    <el-pagination v-if="total > size" style="margin-top:20px;text-align:center" background layout="prev,pager,next"
      :total="total" :page-size="size" v-model:current-page="page" @current-change="fetch" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyBookings, cancelBooking } from '../api/booking'
import { payBooking } from '../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const bookings = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref(1)
const size = ref(10)
const statusMap = {
  0: { text: '待确认', type: 'warning' },
  1: { text: '已确认', type: 'success' },
  2: { text: '已完成', type: 'info' },
  3: { text: '已取消', type: 'danger' }
}

onMounted(() => fetch())

async function fetch() {
  loading.value = true
  try {
    const r = await getMyBookings({ page: page.value, size: size.value })
    bookings.value = r.data?.records || []
    total.value = r.data?.total || 0
  } catch (e) {
    ElMessage.error('加载预约列表失败')
  } finally { loading.value = false }
}

async function doCancel(id) {
  try {
    await ElMessageBox.confirm('确认取消预约？', '提示', { type: 'warning' })
    await cancelBooking(id)
    ElMessage.success('已取消')
    bookings.value = bookings.value.map(b => b.id === id ? { ...b, status: 3 } : b)
  } catch (e) {}
}

async function doPay(bookingId) {
  try {
    const res = await payBooking(bookingId)
    if (res.data?.payForm) {
      const win = window.open('about:blank', 'pay', 'width=480,height=520')
      if (win) {
        win.document.write(res.data.payForm)
        win.document.close()
        const checkClosed = setInterval(() => {
          if (win.closed) {
            clearInterval(checkClosed)
            bookings.value = bookings.value.map(b => b.id === bookingId ? { ...b, status: 2 } : b)
            ElMessage.success('支付成功')
          }
        }, 500)
      }
    }
  } catch (e) {
    ElMessage.error('支付失败，请重试')
  }
}
</script>
