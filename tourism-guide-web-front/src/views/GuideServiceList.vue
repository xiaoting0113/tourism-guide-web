<template>
  <div>
    <div class="page-header">
      <h2>向导预约</h2>
    </div>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="向导列表" name="list">
        <div v-loading="loading">
          <el-empty v-if="!loading && !guides.length" description="暂无向导" />
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="g in guides" :key="g.userId" style="margin-bottom:20px">
              <el-card shadow="hover" class="guide-card" @click="$router.push('/booking/' + g.userId)">
                <div class="card-top">
                  <el-avatar :size="56" :src="g.guideAvatar">{{ (g.guideName || '向')[0] }}</el-avatar>
                  <div class="card-name">{{ g.guideName }}</div>
                </div>
                <div class="card-body">
                  <p v-if="g.areas">服务景点：{{ g.areas }}</p>
                  <p v-if="g.languages">擅长语言：{{ fmtLangs(g.languages) }}</p>
                  <p class="card-price" v-if="g.minPrice">&yen;{{ g.minPrice }}/人 · {{ g.serviceCount }}条线路</p>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>
      <el-tab-pane label="我的预约" name="booking">
        <div v-if="userStore.token">
          <el-table :data="bookings" v-loading="bkLoading">
            <el-table-column prop="id" label="编号" width="70" />
            <el-table-column prop="bookingDate" label="预约日期" width="120" />
            <el-table-column prop="peopleCount" label="人数" width="60" />
            <el-table-column prop="totalPrice" label="金额" width="100">
              <template #default="{ row }">&yen;{{ row.totalPrice }}</template>
            </el-table-column>
            <el-table-column prop="contactName" label="联系人" width="80" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="touristStatus[row.status]?.type">{{ touristStatus[row.status]?.text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 1" size="small" type="success" @click="doPay(row.id)">支付</el-button>
                <el-button v-if="row.status === 0" size="small" type="danger" @click="doCancel(row.id)">取消</el-button>
                <el-button v-if="row.status === 2" size="small" type="warning" @click="showReview(row)">评价</el-button>
                <el-button v-if="row.status === 3" size="small" type="danger" @click="doDelete(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!bookings.length" description="暂无预约" />
          <el-pagination v-if="bkTotal > bkSize" style="margin-top:20px;text-align:center" background layout="prev,pager,next"
            :total="bkTotal" :page-size="bkSize" v-model:current-page="bkPage" @current-change="fetchBookings" />
        </div>
        <el-empty v-else description="请先登录" />
      </el-tab-pane>
      <el-tab-pane v-if="userStore.roleType === 'GUIDE'" label="预约管理" name="guideOrders">
        <el-table :data="guideOrders" v-loading="goLoading">
          <el-table-column prop="id" label="编号" width="70" />
          <el-table-column prop="bookingDate" label="预约日期" width="120" />
          <el-table-column prop="peopleCount" label="人数" width="60" />
          <el-table-column prop="totalPrice" label="金额" width="100">
            <template #default="{ row }">&yen;{{ row.totalPrice }}</template>
          </el-table-column>
          <el-table-column prop="contactName" label="联系人" width="80" />
          <el-table-column prop="contactPhone" label="联系电话" width="120" />
          <el-table-column prop="remark" label="备注" min-width="120" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="guideStatus[row.status]?.type">{{ guideStatus[row.status]?.text }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" size="small" type="success" @click="doConfirm(row.id)">确认</el-button>
              <el-button v-if="row.status === 0 || row.status === 1" size="small" type="danger" @click="doCancelGuide(row.id)">取消</el-button>
              <el-button v-if="row.status === 3" size="small" type="danger" @click="doDelete(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!guideOrders.length" description="暂无订单" />
        <el-pagination v-if="goTotal > goSize" style="margin-top:20px;text-align:center" background layout="prev,pager,next"
          :total="goTotal" :page-size="goSize" v-model:current-page="goPage" @current-change="fetchGuideOrders" />
      </el-tab-pane>
    </el-tabs>

    <!-- 评价弹窗 -->
    <el-dialog v-model="reviewVisible" title="评价向导服务" width="400px" :close-on-click-modal="false">
      <div class="review-svc-title" v-if="reviewBooking">订单 #{{ reviewBooking.id }}</div>
      <div style="margin:10px 0">评分：<el-rate v-model="reviewRating" /></div>
      <el-input v-model="reviewContent" type="textarea" :rows="3" placeholder="写下你的评价..." />
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewSaving" @click="doReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getGuides, getMyBookings, cancelBooking, getGuideBookings, confirmBooking, completePay, deleteBooking } from '../api/booking'
import { useUserStore } from '../stores/user'
import { addReview } from '../api/review'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const langMap = { 'English': '英语', '日本語': '日语', 'Français': '法语', '中文': '中文' }
function fmtLangs(s) {
  if (!s) return ''
  return s.split(/[,，、]\s*/).map(w => langMap[w.trim()] || w.trim()).filter(Boolean).join('、')
}

const validTabs = ['list', 'booking', 'guideOrders']
const activeTab = ref(validTabs.includes(route.query.tab) ? route.query.tab : 'list')

function onTabChange(val) {
  if (val !== 'list') router.replace({ query: { tab: val } })
  else router.replace({ query: {} })
  if (val === 'booking') fetchBookings()
  if (val === 'guideOrders') fetchGuideOrders()
}

watch(activeTab, onTabChange)
watch(() => route.query.tab, (val) => {
  activeTab.value = validTabs.includes(val) ? val : 'list'
})

onMounted(() => {
  // 确保初始 tab 的数据加载
  if (activeTab.value === 'booking') fetchBookings()
  if (activeTab.value === 'guideOrders') fetchGuideOrders()
})
const guides = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const res = await getGuides()
    guides.value = res.data || []
  } catch (e) {
    ElMessage.error('加载失败')
  } finally { loading.value = false }
})

// 我的预约
const bookings = ref([])
const bkLoading = ref(false)
const bkTotal = ref(0)
const bkPage = ref(1)
const bkSize = ref(10)
const touristStatus = {
  0: { text: '待向导确认', type: 'warning' },
  1: { text: '待支付', type: 'warning' },
  2: { text: '已完成', type: 'info' },
  3: { text: '已取消', type: 'danger' }
}
const guideStatus = {
  0: { text: '待确认', type: 'warning' },
  1: { text: '已确认', type: 'success' },
  2: { text: '已完成', type: 'info' },
  3: { text: '已取消', type: 'danger' }
}

async function fetchBookings() {
  bkLoading.value = true
  try {
    const r = await getMyBookings({ page: bkPage.value, size: bkSize.value })
    bookings.value = r.data?.records || []
    bkTotal.value = r.data?.total || 0
  } catch (e) {
    ElMessage.error('加载预约列表失败')
  } finally { bkLoading.value = false }
}

async function doCancel(id) {
  try {
    await ElMessageBox.confirm('确认取消预约？', '提示', { type: 'warning' })
    await cancelBooking(id)
    ElMessage.success('已取消')
    bookings.value = bookings.value.map(b => b.id === id ? { ...b, status: 3 } : b)
  } catch (e) {}
}

// 向导订单管理
const guideOrders = ref([])
const goLoading = ref(false)
const goTotal = ref(0)
const goPage = ref(1)
const goSize = ref(10)
async function fetchGuideOrders() {
  goLoading.value = true
  try {
    const r = await getGuideBookings({ page: goPage.value, size: goSize.value })
    guideOrders.value = r.data?.records || []
    goTotal.value = r.data?.total || 0
  } catch (e) {
    ElMessage.error('加载订单失败')
  } finally { goLoading.value = false }
}

async function doConfirm(id) {
  try {
    await confirmBooking(id)
    ElMessage.success('已确认')
    guideOrders.value = guideOrders.value.map(o => o.id === id ? { ...o, status: 1 } : o)
  } catch (e) {}
}

async function doCancelGuide(id) {
  try {
    await ElMessageBox.confirm('确认取消此订单？', '提示', { type: 'warning' })
    await cancelBooking(id)
    ElMessage.success('已取消')
    guideOrders.value = guideOrders.value.map(o => o.id === id ? { ...o, status: 3 } : o)
  } catch (e) {}
}

async function doPay(bookingId) {
  try {
    await ElMessageBox.confirm('确认支付该笔订单？', '确认支付', { type: 'info' })
    await completePay(bookingId)
    bookings.value = bookings.value.map(b => b.id === bookingId ? { ...b, status: 2 } : b)
    ElMessage.success('支付成功')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('支付失败，请重试')
  }
}

async function doDelete(id) {
  try {
    await ElMessageBox.confirm('确认删除此订单？', '提示', { type: 'warning' })
    await deleteBooking(id)
    ElMessage.success('已删除')
    bookings.value = bookings.value.filter(b => b.id !== id)
    guideOrders.value = guideOrders.value.filter(o => o.id !== id)
  } catch (e) {}
}

// 评价
const reviewVisible = ref(false)
const reviewBooking = ref(null)
const reviewRating = ref(5)
const reviewContent = ref('')
const reviewSaving = ref(false)

function showReview(row) {
  reviewBooking.value = row
  reviewRating.value = 5
  reviewContent.value = ''
  reviewVisible.value = true
}

async function doReview() {
  if (!reviewContent.value.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  reviewSaving.value = true
  try {
    await addReview({
      targetType: 'GUIDE_SERVICE',
      targetId: reviewBooking.value.serviceId,
      rating: reviewRating.value,
      content: reviewContent.value
    })
    ElMessage.success('评价成功')
    reviewVisible.value = false
  } catch (e) {
    ElMessage.error('评价失败')
  } finally { reviewSaving.value = false }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h2 { font-size: 22px; }
.guide-card { cursor: pointer; text-align: center; height: 100%; }
.card-top { padding: 16px 0 10px; }
.card-name { font-size: 16px; font-weight: 600; margin-top: 8px; color: #222; }
.card-body { text-align: left; padding: 0 8px 12px; font-size: 13px; color: #555; line-height: 2; }
.card-price { font-size: 13px; color: #e6a23c; margin-top: 4px; line-height: 1.6; }
</style>
