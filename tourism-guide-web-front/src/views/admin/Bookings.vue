<template>
  <div>
    <AdminNav />
    <h2>预约订单管理</h2>
    <el-table :data="bookings" style="width:100%;margin-top:20px" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="touristId" label="游客ID" width="80" />
      <el-table-column prop="bookingDate" label="日期" width="120" />
      <el-table-column prop="peopleCount" label="人数" width="80" />
      <el-table-column prop="totalPrice" label="金额" width="100" />
      <el-table-column prop="contactName" label="联系人" width="100" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="['warning','warning','info','danger'][row.status]">
            {{ ['待向导确认','待用户支付','已完成','已取消'][row.status] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80">
        <template #default="{ row }">
          <el-button v-if="row.status === 3" size="small" type="danger" @click="doDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:20px;text-align:center" background layout="prev,pager,next"
      :total="total" :page-size="size" v-model:current-page="page" @current-change="fetch" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import AdminNav from '../../components/AdminNav.vue'
import { getAdminBookings } from '../../api/admin'
import { deleteBooking } from '../../api/booking'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const bookings = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

onMounted(() => fetch())

async function fetch() {
  loading.value = true
  try {
    const res = await getAdminBookings({ page: page.value, size: size.value })
    bookings.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { ElMessage.error('加载预约列表失败') } finally { loading.value = false }
}

async function doDelete(id) {
  try {
    await ElMessageBox.confirm('确认删除此订单？', '提示', { type: 'warning' })
    await deleteBooking(id)
    ElMessage.success('已删除')
    bookings.value = bookings.value.filter(b => b.id !== id)
  } catch (e) {}
}
</script>
