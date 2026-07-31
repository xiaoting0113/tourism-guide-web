<template>
  <div>
    <AdminNav />
    <h2>商品订单管理</h2>
    <el-table :data="orders" style="width:100%;margin-top:20px" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="productId" label="商品ID" width="80" />
      <el-table-column prop="quantity" label="数量" width="80" />
      <el-table-column prop="totalPrice" label="金额" width="100" />
      <el-table-column prop="receiverName" label="收货人" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="['warning','success','primary','info','danger'][row.status]">
            {{ ['待支付','已支付','已发货','已完成','已取消'][row.status] }}
          </el-tag>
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
import { getAdminOrders } from '../../api/admin'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)

onMounted(() => fetch())

async function fetch() {
  loading.value = true
  try {
    const res = await getAdminOrders({ page: page.value, size: size.value })
    orders.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { ElMessage.error('加载订单列表失败') } finally { loading.value = false }
}
</script>
