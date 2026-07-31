<template>
  <div class="guide-detail" v-loading="loading">
    <div class="back-row">
      <el-button text @click="goBack">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
    </div>
    <template v-if="guide">
    <div class="guide-header">
      <div>
        <h1>{{ guide.title }}</h1>
        <div class="meta">
          <span v-if="author">作者: {{ author.nickname }}</span>
          <span>浏览 {{ guide.viewCount }}</span>
          <span>{{ (guide.createTime || '').replace('T', ' ') }}</span>
        </div>
      </div>
      <el-button v-if="isAuthor" type="primary" @click="$router.push('/guide/edit/' + guide.id)">
        <el-icon><Edit /></el-icon> 编辑
      </el-button>
    </div>
    <el-divider />
    <div class="content" v-html="guide.content || '暂无内容'"></div>

    <div class="actions">
      <el-button :type="isLiked ? 'danger' : 'default'" @click="doLike">
        <el-icon><Star /></el-icon> {{ isLiked ? '已点赞' : '点赞' }} ({{ guide.likeCount }})
      </el-button>
      <el-button :type="isCollected ? 'warning' : 'default'" @click="doCollect">
        <el-icon><FolderOpened /></el-icon> {{ isCollected ? '已收藏' : '收藏' }} ({{ guide.collectCount }})
      </el-button>
    </div>

    <el-divider>评论 ({{ comments.length }})</el-divider>
    <div class="comment-input" v-if="userStore.token">
      <el-input v-model="commentText" placeholder="写下你的评论..." :rows="2" type="textarea" />
      <el-button type="primary" size="small" style="margin-top:10px" @click="doComment">发表评论</el-button>
    </div>
    <div v-for="c in comments" :key="c.id" class="comment-item">
      <div class="comment-user">{{ c.user?.nickname || '匿名用户' }}</div>
      <p>{{ c.content }}</p>
      <span class="comment-time">{{ (c.createTime || '').replace('T', ' ') }}</span>
    </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getGuideDetail, likeGuide, collectGuide, getGuideComments, addGuideComment } from '../api/guide'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

function goBack() {
  if (route.query.from) {
    router.push(route.query.from)
  } else {
    router.back()
  }
}
const guide = ref(null)
const author = ref(null)
const isLiked = ref(false)

const isAuthor = computed(() => {
  if (!guide.value) return false
  const curId = localStorage.getItem('userId')
  return curId && String(guide.value.userId) === String(curId)
})
const isCollected = ref(false)
const comments = ref([])
const commentText = ref('')
const loading = ref(false)

onMounted(async () => {
  const id = route.params.id
  loading.value = true
  try {
    const [detailRes, commentRes] = await Promise.all([
      getGuideDetail(id),
      getGuideComments(id)
    ])
    guide.value = detailRes.data?.guide
    author.value = detailRes.data?.author
    isLiked.value = detailRes.data?.isLiked || false
    isCollected.value = detailRes.data?.isCollected || false
    comments.value = commentRes.data || []
  } catch (e) {
    ElMessage.error('加载攻略失败')
  } finally {
    loading.value = false
  }
})

async function doLike() {
  if (!userStore.token) return ElMessage.warning('请先登录')
  try { await likeGuide(guide.value.id); isLiked.value = !isLiked.value; guide.value.likeCount += isLiked.value ? 1 : -1 } catch (e) {}
}
async function doCollect() {
  if (!userStore.token) return ElMessage.warning('请先登录')
  try { await collectGuide(guide.value.id); isCollected.value = !isCollected.value; guide.value.collectCount += isCollected.value ? 1 : -1 } catch (e) {}
}
async function doComment() {
  if (!commentText.value.trim()) return ElMessage.warning('评论内容不能为空')
  try {
    await addGuideComment(guide.value.id, commentText.value)
    ElMessage.success('评论成功')
    commentText.value = ''
    const res = await getGuideComments(guide.value.id)
    comments.value = res.data || []
  } catch (e) {}
}
</script>

<style scoped>
.back-row { margin-bottom: 12px; }
.guide-header { display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; }
.guide-detail h1 { font-size: 26px; margin: 0 0 10px; }
.meta { display: flex; gap: 15px; font-size: 14px; color: #909399; }
.content { line-height: 1.8; font-size: 15px; margin: 20px 0; }
.actions { display: flex; gap: 10px; margin: 20px 0; }
.comment-item { border-bottom: 1px solid #ebeef5; padding: 12px 0; }
.comment-user { font-weight: bold; font-size: 14px; margin-bottom: 5px; }
.comment-time { font-size: 12px; color: #c0c4cc; }
.comment-input { margin-bottom: 20px; }
</style>
