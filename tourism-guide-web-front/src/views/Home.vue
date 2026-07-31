<template>
  <div class="home" v-loading="loading">
    <!-- 搜索栏 -->
    <div class="search-section">
      <h1>探索你的下一站旅行</h1>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索景点" size="large" @keyup.enter="search">
          <template #append>
            <el-button @click="search" :icon="Search">搜索</el-button>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 热门景点 -->
    <el-row :gutter="20" style="margin-top:30px">
      <el-col :span="24">
        <h2 class="section-title">热门景点推荐</h2>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in destinations" :key="item.id" style="margin-bottom:20px">
        <el-card :body-style="{ padding: '0' }" shadow="hover" class="dest-card" @click="$router.push('/destination/' + item.id)">
          <el-image :src="item.imageUrl" fit="cover" style="height:160px;width:100%" class="dest-image">
            <template #error><div class="image-slot">暂无图片</div></template>
          </el-image>
          <div style="padding:14px">
            <h3>{{ item.name }}</h3>
            <div class="theme-tags" v-if="getThemeLabels(item.themeIds).length">
              <el-tag v-for="t in getThemeLabels(item.themeIds)" :key="t" size="small" class="theme-tag">{{ t }}</el-tag>
            </div>
            <p class="desc">{{ item.province }}·{{ item.city }}</p>
            <p class="price">{{ item.priceRange || '价格详询' }}</p>
            <span class="view-count">{{ item.viewCount }} 次浏览</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 热门攻略 -->
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="24">
        <h2 class="section-title">精选攻略</h2>
      </el-col>
      <el-col :span="12" v-for="item in guides" :key="item.id" style="margin-bottom:20px">
        <el-card shadow="hover" @click="$router.push('/guide/' + item.id)" class="guide-card">
          <div class="guide-item">
            <el-image :src="item.coverImage" fit="cover" style="width:160px;height:120px" class="guide-image">
              <template #error><div class="image-slot-small">暂无图片</div></template>
            </el-image>
            <div class="guide-info">
              <h3>{{ item.title }}</h3>
              <p class="guide-desc">{{ item.tags }}</p>
              <div class="guide-meta">
                <span><el-icon><View /></el-icon> {{ item.viewCount }}</span>
                <span><el-icon><Star /></el-icon> {{ item.likeCount }}</span>
                <span><el-icon><ChatDotRound /></el-icon> {{ item.commentCount }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getDestinationList, getRecommend } from '../api/destination'
import { getGuideList } from '../api/guide'
import { Search } from '@element-plus/icons-vue'

const themeLabelMap = { 1: '自然风光', 2: '历史文化', 3: '美食之旅', 4: '探险户外', 5: '休闲度假' }
function getThemeLabels(themeIds) {
  if (!themeIds) return []
  return themeIds.split(',').filter(Boolean).map(id => themeLabelMap[Number(id)]).filter(Boolean)
}
import { ElMessage } from 'element-plus'

const router = useRouter()
const keyword = ref('')
const destinations = ref([])
const guides = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const [destRes, guideRes] = await Promise.all([
      getRecommend(12),
      getGuideList({ size: 6, orderBy: 'LIKE' })
    ])
    destinations.value = destRes.data || []
    guides.value = guideRes.data?.records || []
  } catch (e) {
    ElMessage.error('加载首页数据失败')
  } finally {
    loading.value = false
  }
})

function search() {
  router.push({ path: '/destination', query: { keyword: keyword.value } })
}
</script>

<style scoped>
.search-section {
  text-align: center;
  padding: 50px 0 30px;
  background: #222;
  border-radius: 12px;
  color: #fff;
  margin-bottom: 20px;
}
.search-section h1 { font-size: 32px; margin-bottom: 20px; font-weight: 300; letter-spacing: 2px; }
.search-bar { max-width: 600px; margin: 0 auto; }
.section-title { font-size: 20px; font-weight: bold; margin-bottom: 15px; border-left: 4px solid #222; padding-left: 10px; }
.dest-card { cursor: pointer; height: 100%; }
.dest-card h3 { font-size: 16px; margin-bottom: 5px; }
.theme-tags { display: flex; gap: 4px; margin-bottom: 4px; flex-wrap: wrap; }
.desc { font-size: 13px; color: #555; margin-bottom: 2px; }
.price { font-size: 13px; color: #909399; margin-bottom: 5px; }
.view-count { font-size: 12px; color: #c0c4cc; }
.image-slot { background: #f5f7fa; height: 160px; display: flex; align-items: center; justify-content: center; color: #c0c4cc; }
.image-slot-small { background: #f5f7fa; width: 160px; height: 120px; display: flex; align-items: center; justify-content: center; color: #c0c4cc; }
.dest-image { border-radius: 4px 4px 0 0; }
.guide-card { cursor: pointer; }
.guide-item { display: flex; gap: 15px; }
.guide-image { border-radius: 4px; flex-shrink: 0; }
.guide-info { flex: 1; }
.guide-info h3 { font-size: 16px; margin-bottom: 8px; }
.guide-desc { font-size: 13px; color: #909399; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.guide-meta { display: flex; gap: 15px; font-size: 13px; color: #c0c4cc; margin-top: 8px; }
.guide-meta span { display: flex; align-items: center; gap: 3px; }
</style>
