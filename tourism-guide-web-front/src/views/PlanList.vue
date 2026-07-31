<template>
  <div v-loading="loading">
    <div class="page-header">
      <h2>行程规划</h2>
      <el-button type="primary" @click="$router.push('/plan/edit')">
        <el-icon><Plus /></el-icon> 创建行程
      </el-button>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="我的行程" name="my">
        <el-empty v-if="!myPlans.length" description="暂无行程，点击右上角创建或智能生成" />
        <el-card v-for="p in myPlans" :key="p.id" class="plan-card" shadow="hover">
          <div class="plan-card-inner">
            <div class="plan-info" @click="$router.push('/plan/detail/' + p.id)">
              <div class="plan-title-row">
                <h4>{{ p.title }}</h4>
                <el-tag :type="p.isPublic ? 'success' : 'info'" size="small" effect="plain">
                  {{ p.isPublic ? '已公开' : '私密' }}
                </el-tag>
              </div>
              <p class="plan-meta">
                <span>{{ p.days }}个行程</span>
                <span v-if="p.preferences"> · {{ prefLabel(p.preferences) }}</span>
                <span v-if="p.startDate"> · {{ p.startDate }} ~ {{ p.endDate }}</span>
              </p>
            </div>
            <div class="plan-actions">
              <el-button size="small" text @click="$router.push('/plan/detail/' + p.id)">详情</el-button>
              <el-button size="small" text type="warning" @click="$router.push('/plan/edit/' + p.id)">编辑</el-button>
              <el-button size="small" text @click="doToggleShare(p)" :loading="shareLoadingId === p.id">
                {{ p.isPublic ? '取消公开' : '公开' }}
              </el-button>
              <el-button size="small" text type="danger" @click="doDelete(p.id)">删除</el-button>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="公开行程" name="shared">
        <el-empty v-if="!sharedPlans.length" description="暂无公开行程" />
        <el-card v-for="p in sharedPlans" :key="p.id" class="plan-card" shadow="hover"
          @click="$router.push('/plan/detail/' + p.id)">
          <div class="plan-info">
            <div class="plan-title-row">
              <h4>{{ p.title }}</h4>
              <el-tag size="small" effect="plain" type="success">公开</el-tag>
            </div>
            <p class="plan-meta">
              <span>{{ p.days }}个行程</span>
              <span v-if="p.preferences"> · {{ prefLabel(p.preferences) }}</span>
            </p>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getMyPlans, getSharedPlans, deletePlan, toggleShare } from '../api/plan'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const activeTab = ref(route.query.tab === 'shared' ? 'shared' : 'my')
watch(activeTab, (val) => {
  router.replace({ query: val === 'my' ? {} : { tab: val } })
}, { immediate: true })
watch(() => route.query.tab, (val) => { activeTab.value = val === 'shared' ? 'shared' : 'my' })
const myPlans = ref([])
const sharedPlans = ref([])
const loading = ref(false)
const shareLoadingId = ref(null)

const prefLabels = { NATURE: '自然风光', HISTORY: '人文历史', FOOD: '美食之旅', ADVENTURE: '户外探险', RELAX: '休闲度假' }
function prefLabel(p) { return prefLabels[p] || p }

onMounted(async () => {
  loading.value = true
  try {
    const [myRes, sharedRes] = await Promise.all([getMyPlans(), getSharedPlans()])
    myPlans.value = myRes.data || []
    sharedPlans.value = sharedRes.data || []
  } catch (e) {
    ElMessage.error('加载行程失败')
  } finally {
    loading.value = false
  }
})

async function doToggleShare(plan) {
  shareLoadingId.value = plan.id
  try {
    await toggleShare(plan.id)
    plan.isPublic = plan.isPublic ? 0 : 1
    ElMessage.success(plan.isPublic ? '已公开公开' : '已取消公开')
    if (!plan.isPublic) {
      sharedPlans.value = sharedPlans.value.filter(p => p.id !== plan.id)
    }
  } catch (e) {
    ElMessage.error('操作失败')
  } finally {
    shareLoadingId.value = null
  }
}

async function doDelete(id) {
  try {
    await ElMessageBox.confirm('确定删除此行程？删除后不可恢复。', '确认删除', { type: 'warning' })
    await deletePlan(id)
    ElMessage.success('删除成功')
    myPlans.value = myPlans.value.filter(p => p.id !== id)
    sharedPlans.value = sharedPlans.value.filter(p => p.id !== id)
  } catch (e) {}
}
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { margin: 0; font-size: 20px; }
.plan-card { margin-bottom: 14px; cursor: default; }
.plan-card-inner { display: flex; justify-content: space-between; align-items: center; gap: 16px; }
.plan-info { flex: 1; cursor: pointer; min-width: 0; }
.plan-title-row { display: flex; align-items: center; gap: 10px; }
.plan-title-row h4 { font-size: 16px; margin: 0; }
.plan-meta { font-size: 13px; color: #909399; margin-top: 4px; }
.plan-actions { display: flex; gap: 2px; flex-shrink: 0; }
</style>
