<template>
  <div>
    <AdminNav />
    <h2>运营数据面板</h2>
    <el-row :gutter="20" style="margin-top:20px" v-loading="loading">
      <el-col :span="6" v-for="card in cards" :key="card.label">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-value">{{ data[card.key] || 0 }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import AdminNav from '../../components/AdminNav.vue'
import { getDashboard } from '../../api/admin'
import { ElMessage } from 'element-plus'

const data = reactive({})
const loading = ref(false)
const cards = [
  { key: 'userCount', label: '用户总数' },
  { key: 'destinationCount', label: '景点数量' },
  { key: 'guideCount', label: '攻略数量' },
  { key: 'bookingCount', label: '预约总数' },
  { key: 'orderCount', label: '订单总数' },
  { key: 'productCount', label: '商品数量' },
  { key: 'pendingAuditUser', label: '待审核用户' },
  { key: 'pendingAuditGuide', label: '待审核攻略' },
]

onMounted(async () => {
  loading.value = true
  try { const res = await getDashboard(); Object.assign(data, res.data) } catch (e) {
    ElMessage.error('加载数据面板失败')
  } finally { loading.value = false }
})
</script>

<style scoped>
h2 { font-size: 22px; }
.stat-card { text-align: center; padding: 10px; }
.stat-value { font-size: 32px; font-weight: bold; color: #222; }
.stat-label { font-size: 14px; color: #909399; margin-top: 5px; }
</style>
