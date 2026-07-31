<template>
  <div class="pay-result">
    <el-result :icon="resultIcon" :title="resultTitle" :sub-title="resultSubtitle">
      <template #extra>
        <el-button v-if="isBooking" type="primary" @click="$router.push('/booking')">查看预约</el-button>
        <el-button v-if="isOrder" type="primary" @click="$router.push('/order')">查看订单</el-button>
        <el-button @click="$router.push('/')">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const status = ref('loading')

const outTradeNo = computed(() => route.query.out_trade_no || '')

const isBooking = computed(() => outTradeNo.value.startsWith('BOOKING_'))
const isOrder = computed(() => outTradeNo.value.startsWith('ORDER_'))

const resultIcon = computed(() => {
  if (status.value === 'success') return 'success'
  if (status.value === 'error') return 'error'
  return 'info'
})
const resultTitle = computed(() => {
  if (status.value === 'success') return '支付成功'
  if (status.value === 'error') return '支付失败'
  return '支付结果'
})
const resultSubtitle = computed(() => {
  if (status.value === 'success') return '您的支付已成功处理'
  if (status.value === 'error') return '支付未完成，请重试'
  return '支付处理中，请稍后查看订单状态确认'
})

onMounted(() => {
  if (route.query.trade_status === 'TRADE_SUCCESS') {
    status.value = 'success'
  } else if (route.query.trade_status) {
    status.value = 'error'
  }
})
</script>

<style scoped>
.pay-result { display: flex; justify-content: center; align-items: center; min-height: 50vh; }
</style>
