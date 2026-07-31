<template>
  <div v-loading="loading">
    <div class="page-header">
      <h2>攻略社区</h2>
      <el-button type="primary" @click="$router.push('/guide/edit')" v-if="userStore.token">发布攻略</el-button>
    </div>
    <el-card class="filter-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="搜索攻略" clearable />
        </el-form-item>
        <el-form-item label="排序">
          <el-select v-model="query.orderBy" style="width:120px">
            <el-option label="最新" value="NEW" />
            <el-option label="最热" value="VIEW" />
            <el-option label="最多赞" value="LIKE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div v-for="item in list" :key="item.id" class="guide-item" @click="$router.push('/guide/' + item.id)">
      <el-card shadow="hover">
        <div class="guide-content">
          <el-image :src="item.coverImage" fit="cover" style="width:200px;height:140px;border-radius:4px;flex-shrink:0">
            <template #error><div class="img-place">暂无封面</div></template>
          </el-image>
          <div class="guide-text">
            <h3>{{ item.title }}</h3>
            <p class="tags">{{ item.tags }}</p>
            <div class="stats">
              <span v-if="item.authorName" class="author">{{ item.authorName }}</span>
              <span>浏览 {{ item.viewCount }}</span>
              <span>点赞 {{ item.likeCount }}</span>
              <span>收藏 {{ item.collectCount }}</span>
              <span>评论 {{ item.commentCount }}</span>
              <span>{{ (item.createTime || '').replace('T', ' ') }}</span>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="query.size"
        v-model:current-page="query.page" @current-change="search" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getGuideList } from '../api/guide'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const query = reactive({ page: 1, size: 10, keyword: '', orderBy: 'NEW' })
const list = ref([])
const total = ref(0)
const loading = ref(false)

onMounted(() => {
  if (route.query.page) query.page = parseInt(route.query.page) || 1
  search()
})

async function search() {
  loading.value = true
  try {
    router.replace({ query: { ...route.query, page: query.page } })
    const res = await getGuideList({ ...query })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    ElMessage.error('搜索失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { font-size: 22px; }
.filter-card { margin-bottom: 20px; }
.guide-item { cursor: pointer; margin-bottom: 15px; }
.guide-content { display: flex; gap: 20px; }
.guide-text { flex: 1; }
.guide-text h3 { font-size: 18px; margin-bottom: 8px; }
.tags { font-size: 13px; color: #555; margin-bottom: 10px; }
.stats { display: flex; gap: 15px; font-size: 13px; color: #909399; }
.author { color: #222; font-weight: 500; }
.img-place { width:200px; height:140px; background:#f5f7fa; display:flex; align-items:center; justify-content:center; color:#c0c4cc; }
.pagination-wrapper { text-align: center; margin-top: 20px; }
</style>
