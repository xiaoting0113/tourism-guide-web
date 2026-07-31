<template>
  <div class="detail" v-loading="detailLoading">
    <div class="back-row">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
    </div>
    <el-empty v-if="!dest && !detailLoading" description="景点不存在或已下架" />
    <template v-if="dest">
    <div style="text-align:center;padding:12px">
      <img :src="dest.imageUrl" style="max-width:100%;max-height:460px;width:auto;height:auto;display:block;margin:0 auto;border-radius:4px"
        @error="$event.target.style.display='none'" />
      <div v-if="!dest.imageUrl" class="image-slot">暂无图片</div>
    </div>
    <h1>{{ dest.name }}</h1>
    <div class="meta">
      <el-tag v-for="t in getThemeLabels(dest.themeIds)" :key="t" size="small" class="theme-tag">{{ t }}</el-tag>
      <span>{{ dest.address }}</span>
      <span>{{ dest.openTime || '开放时间详询' }}</span>
      <span>{{ dest.priceRange || '价格详询' }}</span>
      <span>{{ dest.viewCount }} 次浏览</span>
    </div>

    <el-divider />
    <div class="desc" v-html="dest.description || '暂无详细介绍'"></div>

    <el-divider v-if="dest.longitude && dest.latitude">地图位置</el-divider>
    <iframe v-if="dest.longitude && dest.latitude && isChina"
      :src="`/amap.html?lng=${dest.longitude}&lat=${dest.latitude}&name=${encodeURIComponent(dest.name)}`"
      style="width:100%;height:360px;border:none;border-radius:8px;margin-bottom:16px" />
    <iframe v-else-if="dest.longitude && dest.latitude"
      :src="`/map.html?lng=${dest.longitude}&lat=${dest.latitude}&name=${encodeURIComponent(dest.name)}`"
      style="width:100%;height:360px;border:none;border-radius:8px;margin-bottom:16px" />

    <el-card v-if="dest.ticketInfo || dest.transportation || dest.tips" class="info-card">
      <el-descriptions :column="1" border>
        <el-descriptions-item v-if="dest.ticketInfo" label="门票信息">{{ dest.ticketInfo }}</el-descriptions-item>
        <el-descriptions-item v-if="dest.transportation" label="交通方式">{{ dest.transportation }}</el-descriptions-item>
        <el-descriptions-item v-if="dest.tips" label="游玩贴士">{{ dest.tips }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-divider v-if="foods.length">当地美食</el-divider>
    <el-row :gutter="20" v-if="foods.length">
      <el-col :span="8" v-for="f in foods" :key="f.id" style="margin-bottom:16px">
        <el-card shadow="hover">
          <el-image v-if="f.imageUrl" :src="f.imageUrl" fit="cover" style="height:140px;width:100%">
            <template #error><div class="img-place-sm">暂无图片</div></template>
          </el-image>
          <div style="padding:8px 0">
            <h4>{{ f.name }}</h4>
            <p class="info-desc" v-if="f.description">{{ f.description }}</p>
            <div class="info-row">
              <span v-if="f.priceRange" class="info-price">¥{{ f.priceRange }}</span>
              <span v-if="f.address" class="info-addr">{{ f.address }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-divider v-if="accommodations.length">住宿推荐</el-divider>
    <el-row :gutter="20" v-if="accommodations.length">
      <el-col :span="8" v-for="a in accommodations" :key="a.id" style="margin-bottom:16px">
        <el-card shadow="hover">
          <el-image v-if="a.imageUrl" :src="a.imageUrl" fit="cover" style="height:140px;width:100%">
            <template #error><div class="img-place-sm">暂无图片</div></template>
          </el-image>
          <div style="padding:8px 0">
            <h4>{{ a.name }}</h4>
            <p class="info-desc" v-if="a.description">{{ a.description }}</p>
            <div class="info-row">
              <span v-if="a.priceRange" class="info-price">¥{{ a.priceRange }}</span>
              <span v-if="a.address" class="info-addr">{{ a.address }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-divider>游客评价</el-divider>
    <div v-if="userStore.token" class="review-form">
      <div class="review-form-row">
        <span class="review-label">评分：</span>
        <el-rate v-model="reviewForm.rating" />
      </div>
      <el-input v-model="reviewForm.content" type="textarea" :rows="3" placeholder="写下你的评价..." />
      <el-button type="primary" size="small" :loading="reviewSubmitting" style="margin-top:10px" @click="submitReview">发表评价</el-button>
    </div>
    <div v-if="reviews.length">
      <div v-for="r in reviews" :key="r.id" class="review-item">
        <div class="review-header">
          <span class="rating">评分: {{ r.rating }}/5</span>
          <span class="time">{{ r.createTime }}</span>
        </div>
        <p>{{ r.content }}</p>
      </div>
    </div>
    <el-empty v-else description="暂无评价" />
    </template>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getDestinationDetail } from '../api/destination'
import { getReviews, addReview } from '../api/review'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
const route = useRoute()
const userStore = useUserStore()
const dest = ref(null)
const isChina = ref(false)
const foods = ref([])
const accommodations = ref([])
const reviews = ref([])
const reviewSubmitting = ref(false)
const reviewForm = reactive({ rating: 5, content: '' })
const detailLoading = ref(true)

const themeLabelMap = { 1: '自然风光', 2: '历史文化', 3: '美食之旅', 4: '探险户外', 5: '休闲度假' }
function getThemeLabels(themeIds) {
  if (!themeIds) return []
  return themeIds.split(',').filter(Boolean).map(id => themeLabelMap[Number(id)]).filter(Boolean)
}

onMounted(async () => {
  const id = route.params.id
  try {
    const [dRes, rRes] = await Promise.all([
      getDestinationDetail(id),
      getReviews({ targetType: 'DESTINATION', targetId: id })
    ])
    dest.value = dRes.data?.destination
    const p = dest.value?.province || ''
    const cnProvinces = ['中国','北京','上海','天津','重庆','河北','山西','辽宁','吉林','黑龙江','江苏','浙江','安徽','福建','江西','山东','河南','湖北','湖南','广东','广西','海南','四川','贵州','云南','西藏','陕西','甘肃','青海','宁夏','新疆','内蒙古','香港','澳门','台湾']
    isChina.value = cnProvinces.includes(p)
    foods.value = dRes.data?.foods || []
    accommodations.value = dRes.data?.accommodations || []
    reviews.value = rRes.data?.records || []
  } catch (e) {
    ElMessage.error('加载景点详情失败')
  } finally {
    detailLoading.value = false
  }
})

async function submitReview() {
  if (!reviewForm.content.trim()) {
    return ElMessage.warning('请输入评价内容')
  }
  reviewSubmitting.value = true
  try {
    await addReview({
      targetType: 'DESTINATION',
      targetId: route.params.id,
      rating: reviewForm.rating,
      content: reviewForm.content
    })
    ElMessage.success('评价成功')
    reviewForm.content = ''
    reviewForm.rating = 5
    const res = await getReviews({ targetType: 'DESTINATION', targetId: route.params.id })
    reviews.value = res.data?.records || []
  } catch (e) {} finally {
    reviewSubmitting.value = false
  }
}
</script>

<style scoped>
.back-row { margin-bottom: 8px; }
.detail h1 { font-size: 28px; margin: 20px 0 10px; }
.meta { display: flex; gap: 15px; flex-wrap: wrap; font-size: 14px; color: #909399; }
.desc { line-height: 1.8; font-size: 15px; }

.review-item { border-bottom: 1px solid #ebeef5; padding: 10px 0; }
.review-header { display: flex; justify-content: space-between; font-size: 13px; color: #909399; margin-bottom: 5px; }
.rating { color: #222; font-weight: bold; }
.review-form { margin-bottom: 20px; padding: 16px; background: #fafafa; border-radius: 8px; }
.review-form-row { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.review-label { font-size: 14px; color: #606266; }
.info-card { margin-top: 20px; }
.info-desc { font-size: 13px; color: #909399; margin-bottom: 5px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.info-row { display: flex; justify-content: space-between; align-items: center; }
.info-price { color: #222; font-weight: bold; font-size: 14px; }
.info-addr { font-size: 12px; color: #c0c4cc; }
.img-place-sm { background:#f5f7fa; height:140px; display:flex; align-items:center; justify-content:center; color:#c0c4cc; font-size:12px; }
.image-slot { background: #f5f7fa; height: 250px; display: flex; align-items: center; justify-content: center; color: #c0c4cc; }
</style>
