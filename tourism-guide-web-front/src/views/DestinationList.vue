<template>
  <div class="destination-list">
    <h2 class="page-title">景点搜索</h2>
    <el-card class="filter-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="景点名称/描述" clearable />
        </el-form-item>
        <el-form-item label="主题">
          <el-select v-model="query.themeId" placeholder="全部" clearable style="width:120px">
            <el-option label="自然风光" :value="1" />
            <el-option label="历史文化" :value="2" />
            <el-option label="美食之旅" :value="3" />
            <el-option label="探险户外" :value="4" />
            <el-option label="休闲度假" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="出行季节">
          <el-select v-model="query.seasonId" placeholder="全部" clearable style="width:120px">
            <el-option label="春季" :value="1" />
            <el-option label="夏季" :value="2" />
            <el-option label="秋季" :value="3" />
            <el-option label="冬季" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" style="margin-top:16px" v-loading="loading">
      <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in list" :key="item.id" style="margin-bottom:20px">
        <el-card shadow="hover" :body-style="{ padding: '0' }" class="dest-card" @click="$router.push('/destination/' + item.id)">
          <el-image :src="item.imageUrl" fit="cover" style="height:160px;width:100%">
            <template #error><div class="image-slot">暂无图片</div></template>
          </el-image>
          <div style="padding:14px">
            <h3 style="margin-bottom:5px">{{ item.name }}</h3>
            <div class="theme-tags" v-if="getThemeLabels(item.themeIds).length > 0">
              <el-tag v-for="t in getThemeLabels(item.themeIds)" :key="t" size="small" class="theme-tag">{{ t }}</el-tag>
            </div>
            <p class="desc">{{ item.province }}·{{ item.city }}</p>
            <p class="price">{{ item.priceRange || '价格详询' }}</p>
            <p class="desc2">{{ item.description ? item.description.substring(0, 40) + '...' : '' }}</p>
            <span class="view">{{ item.viewCount }} 次浏览</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="query.size"
        v-model:current-page="query.page" @current-change="search" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getDestinationList } from '../api/destination'
import { ElMessage } from 'element-plus'
const route = useRoute()
const router = useRouter()
const query = reactive({ page: 1, size: 12, keyword: '', seasonId: null, themeId: null })
const list = ref([])
const total = ref(0)
const loading = ref(false)

const themeLabelMap = { 1: '自然风光', 2: '历史文化', 3: '美食之旅', 4: '探险户外', 5: '休闲度假' }

function getThemeLabels(themeIds) {
  if (!themeIds) return []
  return themeIds.split(',').filter(Boolean).map(id => themeLabelMap[Number(id)]).filter(Boolean)
}

onMounted(async () => {
  if (route.query.keyword) query.keyword = route.query.keyword
  if (route.query.page) query.page = parseInt(route.query.page) || 1
  search()
})

async function search() {
  loading.value = true
  try {
    router.replace({ query: { ...route.query, page: query.page } })
    const res = await getDestinationList({ ...query })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    ElMessage.error('搜索失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

function reset() {
  query.keyword = ''; query.seasonId = null; query.themeId = null
  query.page = 1
  search()
}
</script>

<style scoped>
.page-title { font-size: 22px; margin-bottom: 20px; }
.filter-card { margin-bottom: 10px; }
.dest-card { cursor: pointer; height: 100%; }
.dest-card h3 { font-size: 16px; margin-bottom: 6px; }
.theme-tags { display: flex; gap: 4px; margin-bottom: 4px; flex-wrap: wrap; }
.desc { font-size: 13px; color: #555; margin-bottom: 2px; }
.price { font-size: 13px; color: #909399; margin-bottom: 5px; }
.desc2 { font-size: 12px; color: #c0c4cc; margin: 5px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.view { font-size: 12px; color: #c0c4cc; }
.image-slot { background: #f5f7fa; height: 160px; display: flex; align-items: center; justify-content: center; color: #c0c4cc; }
.pagination-wrapper { text-align: center; margin-top: 20px; }
</style>
